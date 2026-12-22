package nonprofit.command;

import nonprofit.model.Event;
import nonprofit.repository.DataStore;
import nonprofit.service.EventService;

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
    public boolean undo() {
        Event event = service.getById(eventId);
        if (event == null) {
            return false;
        }
        boolean removed = event.getVolunteers().removeIf(voulnteer -> voulnteer.getId() == volunteerId);
        return removed && DataStore.getInstance().events().save(event);
    }

    @Override
    public String getDescription() {
        return "Assign volunteer : " + volunteerId + " to event : " + eventId;
    }
}
