package nonprofit.command;

import java.util.List;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.repository.DataStore;
import nonprofit.service.EventService;

// Command that assigns a volunteer to an event and can undo it.
public class AssignVolunteerCommand implements Command {
    private final EventService service;
    private final int eventId;
    private final int volunteerId;

    public AssignVolunteerCommand(EventService service, int eventId, int volunteerId) {
        this.service = service;
        this.eventId = eventId;
        this.volunteerId = volunteerId;
    }

    @Override
    public boolean execute() {
        return service.assignVolunteer(eventId, volunteerId);
    }

    @Override
    // Remove the assigned volunteer and save the updated event.
    public boolean undo() {
        Event event = service.getById(eventId);
        if (event == null) {
            return false;
        }
        List<Volunteer> volunteers = event.getVolunteers();
        boolean removed = false;
        for (int i = 0; i < volunteers.size(); i++) {
            if (volunteers.get(i).getId() == volunteerId) {
                volunteers.remove(i);
                removed = true;
                break;
            }
        }
        if (!removed) {
            return false;
        }
        return DataStore.getInstance().events().save(event);
    }

    @Override
    public String getDescription() {
        return "Assign volunteer : " + volunteerId + " to event : " + eventId;
    }
}
