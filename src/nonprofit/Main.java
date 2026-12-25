package nonprofit;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import nonprofit.communication.DonationReceiptObserver;
import nonprofit.communication.EventUpdateObserver;
import nonprofit.controller.*;
import nonprofit.facade.DashboardFacade;
import nonprofit.facade.NotificationFacade;
import nonprofit.payment.PayPalPaymentAdapter;
import nonprofit.payment.PaymentProcessor;
import nonprofit.payment.StripePaymentAdapter;
import nonprofit.repository.DataStore;
import nonprofit.repository.SupabaseConfig;
import nonprofit.repository.SupabaseException;
import nonprofit.repository.SupabaseRestClient;
import nonprofit.service.*;
import nonprofit.view.AuthenticationDialog;
import nonprofit.view.ControlPanelView;
import nonprofit.view.Theme;

// App entry point: configures Supabase, login, patterns, and Swing UI.
public class Main {
    public static void main(String[] args) {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.err.println("MissionOS requires a graphical desktop environment.");
            return;
        }
        Theme.install();

        final SupabaseConfig config;
        final SupabaseRestClient client;
        try {
            config = SupabaseConfig.fromEnvironment();
            client = new SupabaseRestClient(config.getUrl(), config.getApiKey());
        } catch (IllegalStateException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "MissionOS configuration",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        SupabaseAuthService authService = new SupabaseAuthService(client);
        startAuthenticatedSession(authService, client);
    }

    // Pick PayPal when PAYMENT_PROVIDER=paypal, otherwise default to Stripe.
    private static PaymentProcessor choosePaymentProcessor() {
        String provider = System.getenv("PAYMENT_PROVIDER");
        if ("paypal".equalsIgnoreCase(provider)) {
            return new PayPalPaymentAdapter();
        }
        return new StripePaymentAdapter();
    }

    private static void startAuthenticatedSession(SupabaseAuthService authService,
                                                  SupabaseRestClient client) {
        SupabaseAuthService.AuthSession session = AuthenticationDialog.show(authService);
        if (session == null) {
            return;
        }
        showAuthenticatedApplication(authService, client, session);
    }

    private static void showAuthenticatedApplication(SupabaseAuthService authService,
                                                     SupabaseRestClient client,
                                                     SupabaseAuthService.AuthSession session) {
        client.setSession(session.getAccessToken(), session.getRefreshToken());
        DataStore.configure(client);

        boolean admin = session.isAdmin();
        DonationService donationService = new DonationService(choosePaymentProcessor(), admin);
        VolunteerService volunteerService = new VolunteerService();
        EventService eventService = new EventService(admin);
        BeneficiaryService beneficiaryService = new BeneficiaryService();
        LookupOperations lookupService = new AdminLookupProxy(new LookupService(), admin);
        donationService.attach(new DonationReceiptObserver());
        eventService.attach(new EventUpdateObserver());

        DashboardFacade dashboardFacade = new DashboardFacade(donationService, volunteerService,
                eventService, beneficiaryService);
        NotificationFacade notificationFacade = new NotificationFacade(donationService, volunteerService,
                beneficiaryService);

        try {
            ControlPanelView gui = new ControlPanelView(authService,
                    new DashboardPanelController(dashboardFacade),
                    new DonationPanelController(donationService),
                    new VolunteerPanelController(volunteerService),
                    new EventPanelController(eventService),
                    new BeneficiaryPanelController(beneficiaryService),
                    new LookupPanelController(lookupService),
                    new NotificationPanelController(notificationFacade), () -> {
                        try {
                            authService.signOut();
                        } catch (SupabaseException ex) {
                            JOptionPane.showMessageDialog(null, ex.getMessage(), "Sign out failed",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                        SwingUtilities.invokeLater(
                                () -> startAuthenticatedSession(authService, client));
                    });
            gui.setVisible(true);
        } catch (RuntimeException ex) {
            String message;
            if (ex instanceof SupabaseException) {
                message = ex.getMessage();
            } else {
                message = ex.toString();
            }
            JOptionPane.showMessageDialog(null, message, "Could not open the application",
                    JOptionPane.ERROR_MESSAGE);
            startAuthenticatedSession(authService, client);
        }
    }
}
