package nonprofit.communication;

// Strategy interface for sending a notification message.
public interface NotificationStrategy {
    String send(String to, String message);
}
