package nonprofit.observer;

// Subject interface for attaching, detaching, and notifying observers.
public interface Subject {
    void attach(Observer observer);
    void detach(Observer observer);
    void notifyObservers(String eventType, Object data);
}
