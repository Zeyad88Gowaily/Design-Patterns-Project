package nonprofit.communication;

public interface NotificationStrategy {
    String send(String to, String message);
}
