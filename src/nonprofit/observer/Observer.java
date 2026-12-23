package nonprofit.observer;

// Observer interface notified when a Subject changes state.
public interface Observer {
    void update(String eventType, Object data);
}
