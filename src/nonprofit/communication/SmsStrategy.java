package nonprofit.communication;

public class SmsStrategy implements NotificationStrategy {
    @Override
    public String send(String to, String message) {
        // Simulated SMS delivery; real gateway comes in Phase 2
        return "[SMS to " + to + "] " + message;
    }
}
