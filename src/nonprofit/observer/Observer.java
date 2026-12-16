package nonprofit.observer;

/*receives updates from subject*/
public interface Observer {
    void update(String eventType, Object data);
}
