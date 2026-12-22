package nonprofit.communication;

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
