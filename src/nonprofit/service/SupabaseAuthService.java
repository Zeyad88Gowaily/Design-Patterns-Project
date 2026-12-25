package nonprofit.service;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import nonprofit.repository.SupabaseException;
import nonprofit.repository.SupabaseRestClient;

// Account sessions and admin-only role management.
public class SupabaseAuthService {
    private final SupabaseRestClient client;
    private Account currentUser;

    public SupabaseAuthService(SupabaseRestClient client) {
        this.client = client;
    }

    public AuthSession signIn(String email, String password) {
        clearSession();
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        return sessionFrom(client.authPost("token?grant_type=password", body), email);
    }

    public AuthSession signUp(String email, String password) {
        clearSession();
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        JsonObject response = client.authPost("signup", body);
        if (!response.has("access_token") || response.get("access_token").isJsonNull()) {
            return null;
        }
        return sessionFrom(response, email);
    }

    public void signOut() {
        try {
            if (client.hasAccessToken()) {
                client.authLogout();
            }
        } finally {
            clearSession();
        }
    }

    private void clearSession() {
        currentUser = null;
        client.clearAccessToken();
    }

    public Account currentUser() {
        if (currentUser == null) throw new IllegalStateException("Sign in first.");
        return currentUser;
    }

    private void requireAdmin() {
        if (!currentUser().admin) throw new SecurityException("Only admins can manage users.");
    }

    public List<Account> listUsers() {
        requireAdmin();
        List<Account> users = new ArrayList<>();
        for (JsonElement row : client.rpc("missionos_list_users", new JsonObject()).getAsJsonArray()) {
            JsonObject user = row.getAsJsonObject();
            users.add(new Account(user.get("id").getAsString(), user.get("email").getAsString(),
                    user.get("is_admin").getAsBoolean()));
        }
        return users;
    }

    public void setAdmin(String userId, boolean admin) {
        requireAdmin();
        if (currentUser.id.equals(userId)) throw new SecurityException("You cannot change your own role.");
        JsonObject args = new JsonObject();
        args.addProperty("target_id", userId);
        args.addProperty("make_admin", admin);
        client.rpc("missionos_set_admin", args);
    }

    private AuthSession sessionFrom(JsonObject response, String email) {
        if (!response.has("access_token") || response.get("access_token").isJsonNull()) {
            throw new SupabaseException("Supabase authentication response did not contain an access token.");
        }
        String token = response.get("access_token").getAsString();
        String refreshToken = null;
        if (response.has("refresh_token") && !response.get("refresh_token").isJsonNull()) {
            refreshToken = response.get("refresh_token").getAsString();
        }
        client.setSession(token, refreshToken);
        JsonObject user = response.has("user") && response.get("user").isJsonObject()
                ? response.getAsJsonObject("user") : new JsonObject();
        JsonElement metadata = user.get("app_metadata");
        boolean admin = metadata != null && metadata.isJsonObject()
                && new JsonPrimitive("admin").equals(metadata.getAsJsonObject().get("role"));
        String id = user.has("id") && !user.get("id").isJsonNull() ? user.get("id").getAsString() : "";
        if (user.has("email") && !user.get("email").isJsonNull()) email = user.get("email").getAsString();
        currentUser = new Account(id, email, admin);
        return new AuthSession(token, refreshToken, admin);
    }

    public static final class Account {
        public final String id;
        public final String email;
        public final boolean admin;

        private Account(String id, String email, boolean admin) {
            this.id = id;
            this.email = email;
            this.admin = admin;
        }
    }

    public static class AuthSession {
        private final String accessToken;
        private final String refreshToken;
        private final boolean admin;

        private AuthSession(String accessToken, String refreshToken, boolean admin) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.admin = admin;
        }

        public boolean isAdmin() {
            return admin;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public String getRefreshToken() {
            return refreshToken;
        }
    }
}
