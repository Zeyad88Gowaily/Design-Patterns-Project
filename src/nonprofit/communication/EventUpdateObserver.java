package nonprofit.communication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.observer.Observer;
import nonprofit.repository.DataStore;

/* Observer: notifies volunteers when an event is created or updated. */
public class EventUpdateObserver implements Observer {
    private final Notifier notifier = new Notifier(NotificationFactory.create("email"));
    private final List<String> sent = new ArrayList<String>();

    @Override
    public void update(String eventType, Object data) {
        if (!(data instanceof Event)) return;
        Event event = (Event) data;

        if ("EVENT_CREATED".equals(eventType)) {
            for (Volunteer v : DataStore.getInstance().volunteers().getAll()) {
                sent.add(notifier.notify(v.getEmail(),
                        "New event created: \"" + event.getName()
                                + "\" on " + event.getDate()
                                + " at " + event.getLocation() + ". Sign up now!"));
            }
        } else if ("EVENT_UPDATED".equals(eventType)) {
            for (Volunteer v : event.getVolunteers()) {
                sent.add(notifier.notify(v.getEmail(),
                        "Event update: \"" + event.getName()
                                + "\" (" + event.getDate() + ", " + event.getLocation()
                                + ") has been updated. Please check the latest details."));
            }
        }
    }

    public List<String> getSent() {
        return Collections.unmodifiableList(sent);
    }
}
