package nonprofit.communication;

// Simple Factory that creates a notification strategy by channel name.
public class NotificationFactory {
    public static NotificationStrategy create(String type) {
        if ("sms".equalsIgnoreCase(type)) {
            return new SmsStrategy();
        }
        if ("social".equalsIgnoreCase(type) || "socialmedia".equalsIgnoreCase(type)) {
            return new SocialMediaStrategy();
        }
        return new EmailStrategy();
    }
}
