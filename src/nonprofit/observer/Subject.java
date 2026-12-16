package nonprofit.observer;

/* Subject side of the Observer pattern. */
public interface Subject {
    void attach(Observer o);
    void detach(Observer o);
    void notifyObservers(String eventType, Object data);
}
