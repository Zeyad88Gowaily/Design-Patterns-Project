package nonprofit.communication;

// Context class that sends messages using the active NotificationStrategy.
public class Notifier {
    private NotificationStrategy strategy;

    public Notifier(NotificationStrategy strategy) { this.strategy = strategy; }

    public void setStrategy(NotificationStrategy strategy) { this.strategy = strategy; }

    public String notify(String to, String message) { return strategy.send(to, message); }
}
