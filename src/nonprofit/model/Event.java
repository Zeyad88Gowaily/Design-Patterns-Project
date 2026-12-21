package nonprofit.model;

import java.util.ArrayList;
import java.util.List;

/** An event with its assigned volunteers, required skills and status. */
public class Event extends Entity {
    private String name;
    private String date;
    private String location;
    private String eventType = "";              // value from the EVENT_TYPE lookup
    private EventState status = EventState.PLANNED;
    private List<Volunteer> volunteers = new ArrayList<Volunteer>();
    private List<String> requiredSkills = new ArrayList<String>();

    // Gson also uses the field defaults for older rows without a status.
    private Event() {}

    public Event(String name, String date, String location) {
        this.name = name;
        this.date = date;
        this.location = location;
    }

    public String getName()                 { return name; }
    public String getDate()                 { return date; }
    public String getLocation()             { return location; }
    public String getEventType()            { return eventType; }
    public String getStatus()               { return getState().name(); }
    // Gson maps unknown and null status values in legacy rows to null.
    public EventState getState()            { return status == null ? EventState.PLANNED : status; }
    public List<Volunteer> getVolunteers()   { return volunteers; }
    public List<String> getRequiredSkills()  { return requiredSkills; }

    public void setName(String name)         { this.name = name; }
    public void setDate(String date)         { this.date = date; }
    public void setLocation(String location) { this.location = location; }
    public void setEventType(String type)    { this.eventType = type; }
    public void setVolunteers(List<Volunteer> volunteers) { this.volunteers = volunteers; }

    public void transitionTo(EventState next) {
        if (next == null || !getState().nextStates().contains(next)) {
            throw new IllegalStateException("Cannot change event from " + getStatus() + " to " + next + ".");
        }
        status = next;
    }

    @Override
    public String toString() {
        return "#" + id + " " + name
                + (eventType.isEmpty() ? "" : " [" + eventType + "]")
                + " (" + date + ", " + location + ") " + getStatus()
                + " volunteers=" + volunteers.size()
                + " requiredSkills=" + requiredSkills;
    }
}
