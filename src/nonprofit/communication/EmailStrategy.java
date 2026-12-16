package nonprofit.communication;

public class EmailStrategy implements NotificationStrategy {
    @Override
    public String send(String to, String message) {
        // Simulated email delivery; real gateway comes in Phase 2
        return "[EMAIL to " + to + "] " + message;
    }
}
