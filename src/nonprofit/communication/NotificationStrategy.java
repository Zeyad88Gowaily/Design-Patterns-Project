package nonprofit.communication;

/* Strategy: one way of delivering a message, returning the formatted log line. */
public interface NotificationStrategy {
    String send(String to, String message);
}
