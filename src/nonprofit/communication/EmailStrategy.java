package nonprofit.communication;

// Email notification strategy (simulated output).
public class EmailStrategy implements NotificationStrategy {
    @Override
    public String send(String to, String message) {

        return "[EMAIL to " + to + "] " + message;
    }
}
