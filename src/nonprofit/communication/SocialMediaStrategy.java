package nonprofit.communication;

/* Strategy: posts the message to social media (simulated). */
public class SocialMediaStrategy implements NotificationStrategy {
    @Override
    public String send(String to, String message) {
        return "[SOCIAL MEDIA post for " + to + "] " + message;
    }
}
