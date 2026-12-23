package nonprofit.communication;

// Social media notification strategy (simulated output).
public class SocialMediaStrategy implements NotificationStrategy {
    @Override
    public String send(String to, String message) {
        return "[SOCIAL MEDIA post for " + to + "] " + message;
    }
}
