package nonprofit.communication;

// SMS notification strategy (simulated output).
public class SmsStrategy implements NotificationStrategy {
    @Override
    public String send(String to, String message) {

        return "[SMS to " + to + "] " + message;
    }
}
