package nonprofit.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.Test;

import nonprofit.facade.DashboardFacade;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.Registration;
import nonprofit.model.EventState;
import nonprofit.repository.DonationRepository;
import nonprofit.repository.EventRepository;
import nonprofit.payment.StripePaymentAdapter;
import nonprofit.service.DonationService;
import nonprofit.service.EventService;
import nonprofit.service.SupabaseAuthService;
import nonprofit.controller.EventPanelController;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SupabaseIntegrationTest {
    private HttpServer server;

    // DataStore retains one client, so all service tests share the same local endpoint.
    @BeforeAll
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
        SupabaseRestClient client = newClient();
        client.setAccessToken("test-access-token");
        DataStore.configure(client);
    }

    private com.sun.net.httpserver.HttpContext context;

    private void respondWith(com.sun.net.httpserver.HttpHandler handler) {
        context = server.createContext("/", handler);
    }

    @AfterEach
    void clearHandler() {
        if (context != null) server.removeContext(context);
        context = null;
    }

    @AfterAll
    void stopServer() {
        server.stop(0);
    }

    @Test
    void rejectsNonLocalHttpSupabaseUrls() {
        assertThrows(IllegalArgumentException.class,
                () -> new SupabaseRestClient("http://example.org", "test-api-key"));
    }

    @Test
    void rejectsSupabaseServiceRoleKeys() {
        assertThrows(IllegalArgumentException.class,
                () -> new SupabaseRestClient("https://project.supabase.co", "sb_secret_test"));
        assertThrows(IllegalArgumentException.class,
                () -> new SupabaseRestClient("https://project.supabase.co",
                        "header.eyJyb2xlIjoic2VydmljZV9yb2xlIn0.signature"));
    }

    @Test
    void refreshesExpiredAccessTokenAndRetriesTheDataRequest() throws Exception {
        List<String> dataAuthorization = new ArrayList<String>();
        List<String> refreshBodies = new ArrayList<String>();
        respondWith(exchange -> {
            String path = exchange.getRequestURI().getPath();
            if ("/auth/v1/token".equals(path)) {
                String body = readBody(exchange);
                if (body.contains("\"email\"")) {
                    respond(exchange, 200,
                            "{\"access_token\":\"expired-token\",\"refresh_token\":\"refresh-one\"}");
                } else {
                    refreshBodies.add(body);
                    respond(exchange, 200,
                            "{\"access_token\":\"fresh-token\",\"refresh_token\":\"refresh-two\"}");
                }
                return;
            }
            if ("/rest/v1/donors".equals(path)) {
                String authorization = exchange.getRequestHeaders().getFirst("Authorization");
                dataAuthorization.add(authorization);
                if ("Bearer expired-token".equals(authorization)) {
                    respond(exchange, 401, "{\"message\":\"JWT expired\"}");
                } else {
                    respond(exchange, 200, "[]");
                }
                return;
            }
            respond(exchange, 404, "{}");
        });

        SupabaseRestClient client = newClient();
        new SupabaseAuthService(client).signIn("person@example.org", "safe-test-password");
        JsonArray records = client.selectAll("donors");

        assertEquals(0, records.size());
        assertEquals(List.of("Bearer expired-token", "Bearer fresh-token"), dataAuthorization);
        assertEquals(1, refreshBodies.size());
        assertTrue(refreshBodies.get(0).contains("\"refresh_token\":\"refresh-one\""));
    }

    @Test
    void signsUpAndRetainsTheReturnedSessionTokens() throws Exception {
        respondWith(exchange -> {
            assertEquals("test-api-key", exchange.getRequestHeaders().getFirst("apikey"));
            assertTrue(readBody(exchange).contains("\"email\":\"new@example.org\""));
            respond(exchange, 200,
                    "{\"access_token\":\"signup-access\",\"refresh_token\":\"signup-refresh\"}");
        });

        SupabaseRestClient client = newClient();
        SupabaseAuthService.AuthSession session =
                new SupabaseAuthService(client).signUp("new@example.org", "safe-test-password");

        assertEquals("signup-access", session.getAccessToken());
        assertEquals("signup-refresh", session.getRefreshToken());
        assertTrue(client.hasAccessToken());
    }

    @Test
    void onlyAppMetadataCanGrantAdminAccess() throws Exception {
        AtomicReference<String> user = new AtomicReference<>("{\"app_metadata\":{\"role\":\"admin\"}}");
        respondWith(exchange -> respond(exchange, 200,
                "{\"access_token\":\"test-token\",\"user\":" + user.get() + "}"));
        SupabaseAuthService auth = new SupabaseAuthService(newClient());

        assertTrue(auth.signIn("admin@example.org", "test").isAdmin());
        user.set("{\"user_metadata\":{\"role\":\"admin\"}}");
        assertFalse(auth.signIn("staff@example.org", "test").isAdmin());
        user.set("{\"app_metadata\":null}");
        assertFalse(auth.signIn("staff@example.org", "test").isAdmin());
    }

    @Test
    void staffCannotListUsersOrGrantAdminEvenWithUserMetadata() {
        List<String> requests = new ArrayList<>();
        respondWith(exchange -> {
            requests.add(exchange.getRequestURI().getPath());
            respond(exchange, 200, "{\"access_token\":\"token\",\"user\":{\"user_metadata\":{\"role\":\"admin\"}}}");
        });
        SupabaseAuthService auth = new SupabaseAuthService(newClient());
        auth.signIn("staff@example.org", "test");
        assertFalse(auth.currentUser().admin);
        assertThrows(SecurityException.class, auth::listUsers);
        assertThrows(SecurityException.class, () -> auth.setAdmin("other", true));
        assertEquals(List.of("/auth/v1/token"), requests);
    }

    @Test
    void adminManagesOtherAccountsWithTheSignedInSession() {
        List<String> calls = new ArrayList<>();
        respondWith(exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/auth/v1/token")) {
                respond(exchange, 200, "{\"access_token\":\"token\",\"user\":{\"id\":\"self\","
                        + "\"email\":\"admin@example.org\",\"app_metadata\":{\"role\":\"admin\"}}}");
                return;
            }
            calls.add(exchange.getRequestHeaders().getFirst("Authorization") + " " + path + " " + readBody(exchange));
            if (path.endsWith("/missionos_list_users")) {
                respond(exchange, 200, "[{\"id\":\"other\",\"email\":\"staff@example.org\",\"is_admin\":false}]");
            } else {
                respond(exchange, 200, "");
            }
        });
        SupabaseAuthService auth = new SupabaseAuthService(newClient());
        auth.signIn("Admin@example.org", "test");
        assertEquals("admin@example.org", auth.currentUser().email);
        assertThrows(SecurityException.class, () -> auth.setAdmin("self", false));
        SupabaseAuthService.Account other = auth.listUsers().get(0);
        assertEquals("staff@example.org", other.email);
        assertFalse(other.admin);
        auth.setAdmin(other.id, true);
        auth.setAdmin(other.id, false);
        assertEquals(List.of(
                "Bearer token /rest/v1/rpc/missionos_list_users {}",
                "Bearer token /rest/v1/rpc/missionos_set_admin {\"target_id\":\"other\",\"make_admin\":true}",
                "Bearer token /rest/v1/rpc/missionos_set_admin {\"target_id\":\"other\",\"make_admin\":false}"), calls);
        auth.signOut();
        assertThrows(IllegalStateException.class, auth::listUsers);
    }

    @Test
    void repositoryPersistsAndReloadsEntitiesThroughPostgrest() throws Exception {
        AtomicReference<JsonObject> storedRow = new AtomicReference<JsonObject>();
        respondWith(exchange -> {
            String method = exchange.getRequestMethod();
            if ("POST".equals(method)) {
                JsonObject body = JsonParser.parseString(readBody(exchange)).getAsJsonObject();
                JsonObject row = new JsonObject();
                row.addProperty("id", 12);
                row.add("data", body.getAsJsonObject("data"));
                storedRow.set(row);
                respond(exchange, 201, "[" + row + "]");
            } else if ("GET".equals(method)) {
                JsonObject row = storedRow.get();
                respond(exchange, 200, row == null ? "[]" : "[" + row + "]");
            } else if ("PATCH".equals(method)) {
                JsonObject body = JsonParser.parseString(readBody(exchange)).getAsJsonObject();
                JsonObject row = storedRow.get();
                row.add("data", body.getAsJsonObject("data"));
                respond(exchange, 200, "[" + row + "]");
            } else if ("DELETE".equals(method)) {
                JsonObject row = storedRow.getAndSet(null);
                respond(exchange, 200, row == null ? "[]" : "[" + row + "]");
            } else {
                respond(exchange, 405, "{}");
            }
        });

        SupabaseRestClient client = newClient();
        client.setAccessToken("test-access-token");
        SupabaseRepository<Donor> donors =
                new SupabaseRepository<Donor>(client, "donors", Donor.class);
        Donor added = donors.add(new Donor("Rana", "rana@example.org", "555-0101", "sms"));

        assertEquals(12, added.getId());
        assertEquals("sms", donors.getById(12).getNotificationChannel());
        Donor donor = donors.getById(12);
        donor.setPhone("555-0102");
        assertTrue(donors.save(donor));
        assertEquals("555-0102", donors.getById(12).getPhone());
        assertTrue(donors.remove(12));
        assertFalse(donors.remove(12));
    }

    @Test
    void donationRepositoryResolvesTheCurrentDonorByForeignKey() throws Exception {
        respondWith(exchange -> {
            if (exchange.getRequestURI().getPath().endsWith("/donations")) {
                respond(exchange, 200, "[{\"id\":22,\"donor_id\":7,\"data\":"
                        + "{\"entityKind\":\"inKind\",\"amount\":25.0,\"date\":\"2026-11-02\","
                        + "\"decoratorDescription\":\"\",\"item\":\"blankets\"}}]");
            } else if (exchange.getRequestURI().getPath().endsWith("/donors")) {
                respond(exchange, 200, "[{\"id\":7,\"data\":"
                        + "{\"name\":\"Updated Donor\",\"email\":\"updated@example.org\","
                        + "\"phone\":\"555-0100\",\"notificationChannel\":\"sms\"}}]");
            } else {
                respond(exchange, 404, "{}");
            }
        });

        SupabaseRestClient client = newClient();
        client.setAccessToken("test-access-token");
        DonationRepository repository = new DonationRepository(client);
        nonprofit.model.Donation donation = repository.getAll().get(0);

        assertEquals("Updated Donor", donation.getDonor().getName());
        assertEquals("sms", donation.getDonor().getNotificationChannel());
        assertEquals("blankets", ((nonprofit.model.InKindDonation) donation).getItem());
    }

    @Test
    void eventRepositoryHydratesVolunteerAssignmentsFromJoinRows() throws Exception {
        respondWith(exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.endsWith("/events")) {
                respond(exchange, 200, "[{\"id\":5,\"data\":"
                        + "{\"name\":\"Community day\",\"date\":\"2026-11-02\","
                        + "\"location\":\"Town hall\",\"eventType\":\"Workshop\","
                        + "\"status\":\"PLANNED\",\"requiredSkills\":[\"First Aid\"]}}]");
            } else if (path.endsWith("/event_volunteers")) {
                respond(exchange, 200, "[{\"id\":3,\"event_id\":5,\"volunteer_id\":8}]");
            } else if (path.endsWith("/volunteers")) {
                respond(exchange, 200, "[{\"id\":8,\"data\":"
                        + "{\"name\":\"Sam Updated\",\"email\":\"sam@example.org\","
                        + "\"skills\":[\"First Aid\"],\"availability\":[],\"hours\":0.0}}]");
            } else {
                respond(exchange, 404, "{}");
            }
        });

        SupabaseRestClient client = newClient();
        client.setAccessToken("test-access-token");
        EventRepository repository = new EventRepository(client);
        nonprofit.model.Event event = repository.getAll().get(0);

        assertEquals(1, event.getVolunteers().size());
        assertEquals("Sam Updated", event.getVolunteers().get(0).getName());
        assertEquals(8, event.getVolunteers().get(0).getId());
    }

    @Test
    void swingEventControllerPersistsDetailsAndEnforcesLifecycle() throws Exception {
        AtomicReference<JsonObject> storedEvent = new AtomicReference<>();
        List<String> writes = new ArrayList<>();
        respondWith(exchange -> {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            if (!"GET".equals(method)) writes.add(method + " " + path);
            if ("/rest/v1/events".equals(path)) {
                if (!"GET".equals(method)) {
                    JsonObject request = JsonParser.parseString(readBody(exchange)).getAsJsonObject();
                    storedEvent.set(request.getAsJsonObject("data"));
                }
                JsonObject row = new JsonObject();
                row.addProperty("id", 31);
                row.add("data", storedEvent.get());
                respond(exchange, 200, "[" + row + "]");
            } else if ("/rest/v1/event_volunteers".equals(path)) {
                respond(exchange, 200, "[]");
            } else {
                respond(exchange, 404, "{}");
            }
        });

        EventPanelController controller = new EventPanelController(new EventService());

        nonprofit.model.Event event = controller.create("Food drive", "2026-11-08",
                "Community center", "Fundraiser", List.of("Driving", "Cooking"));

        assertEquals(31, event.getId());
        assertEquals("Fundraiser", storedEvent.get().get("eventType").getAsString());
        assertEquals("Driving", storedEvent.get().getAsJsonArray("requiredSkills").get(0).getAsString());
        assertEquals("Cooking", storedEvent.get().getAsJsonArray("requiredSkills").get(1).getAsString());

        writes.clear();
        assertThrows(IllegalStateException.class, () -> controller.register(31, 1));
        assertThrows(IllegalStateException.class, () -> controller.issueTicket(31, 1));
        assertTrue(controller.changeStatus(31, EventState.OPEN));
        assertEquals("OPEN", controller.getById(31).getStatus());
        assertThrows(IllegalStateException.class, () -> controller.changeStatus(31, EventState.COMPLETED));
        assertEquals(List.of("PATCH /rest/v1/events"), writes);
    }

    @Test
    void adminDashboardOrdersDonationsBeforeApplyingTheLimit() {
        respondWith(exchange -> {
            if (exchange.getRequestURI().getPath().endsWith("/donors")) {
                respond(exchange, 200, "[{\"id\":1,\"data\":{\"name\":\"Sam\"}}]");
            } else {
                respond(exchange, 200, "["
                        + "{\"id\":7,\"donor_id\":1,\"data\":{\"date\":\"2026-01-02\"}},"
                        + "{\"id\":6,\"donor_id\":1,\"data\":{\"date\":\"2026-01-02\"}},"
                        + "{\"id\":8,\"donor_id\":1,\"data\":{\"date\":\"2025-12-31\"}}]");
            }
        });
        DashboardFacade dashboard = new DashboardFacade(new DonationService(), null, null, null);
        List<Donation> recent = dashboard.getRecentDonations(2);
        assertEquals(2, recent.size());
        assertEquals(7, recent.get(0).getId());
        assertEquals(6, recent.get(1).getId());
    }

    @Test
    void onlyAdminsCanDeleteEventsAndDonations() {
        List<String> requests = new ArrayList<>();
        respondWith(exchange -> {
            requests.add(exchange.getRequestMethod() + " " + exchange.getRequestURI());
            respond(exchange, 200, "[{}]");
        });
        assertThrows(SecurityException.class, () -> new EventService().delete(31));
        assertThrows(SecurityException.class, () -> new DonationService().deleteDonation(7));
        assertTrue(requests.isEmpty());
        assertTrue(new EventService(true).delete(31));
        assertTrue(new DonationService(new StripePaymentAdapter(), true).deleteDonation(7));
        assertEquals(List.of("DELETE /rest/v1/events?id=eq.31", "DELETE /rest/v1/donations?id=eq.7"), requests);
    }

    @Test
    void undoTargetsTheLatestRowAndKeepsTicketedRegistrations() {
        List<String> deletes = new ArrayList<>();
        AtomicReference<String> tickets = new AtomicReference<>("[]");
        respondWith(exchange -> {
            String path = exchange.getRequestURI().getPath();
            if ("DELETE".equals(exchange.getRequestMethod())) {
                deletes.add(exchange.getRequestURI().toString());
                respond(exchange, 200, "[{}]");
            } else if ("POST".equals(exchange.getRequestMethod())) {
                JsonObject row = JsonParser.parseString(readBody(exchange)).getAsJsonObject();
                row.addProperty("id", 70 + deletes.size());
                respond(exchange, 201, "[" + row + "]");
            } else if (path.endsWith("/events")) {
                respond(exchange, 200, "[{\"id\":31,\"data\":{\"status\":\"OPEN\"}}]");
            } else if (path.endsWith("/volunteers")) {
                respond(exchange, 200, "[{\"id\":8,\"data\":{\"name\":\"Sam\"}}]");
            } else {
                respond(exchange, 200, path.endsWith("/tickets") ? tickets.get() : "[]");
            }
        });

        EventPanelController events = new EventPanelController(new EventService());
        assertTrue(events.assignVolunteer(31, 8));
        assertTrue(events.undoLast());
        assertTrue(events.redoLast());
        assertTrue(events.undoLast());
        Registration registration = events.register(31, 8);
        assertEquals(72, registration.getId());
        registration.setId(99); // Editing the returned model must not redirect an undo.
        assertTrue(events.undoLast());
        assertTrue(events.redoLast());
        String action = events.getLastAction();
        for (boolean checkedIn : List.of(false, true)) {
            tickets.set("[{\"id\":1,\"data\":{\"eventId\":31,\"volunteerId\":8,\"checkedIn\":" + checkedIn + "}}]");
            assertThrows(IllegalStateException.class, events::undoLast);
            assertEquals(action, events.getLastAction());
        }
        tickets.set("[]");
        assertTrue(events.undoLast());
        assertEquals(List.of("/rest/v1/event_volunteers?id=eq.70", "/rest/v1/event_volunteers?id=eq.71",
                "/rest/v1/registrations?id=eq.72", "/rest/v1/registrations?id=eq.73"), deletes);
    }

    private SupabaseRestClient newClient() {
        return new SupabaseRestClient("http://127.0.0.1:" + server.getAddress().getPort(), "test-api-key");
    }

    private String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }
}
