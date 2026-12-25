package nonprofit.command;

import nonprofit.service.EventService;

// Command that assigns a volunteer to an event and can undo it.
public class AssignVolunteerCommand implements Command {
    private final EventService service;
    private final int eventId;
    private final int volunteerId;
    private int assignmentId;

    public AssignVolunteerCommand(EventService service, int eventId, int volunteerId) {
        this.service = service;
        this.eventId = eventId;
        this.volunteerId = volunteerId;
    }

    @Override
    public boolean execute() {
        assignmentId = service.createAssignment(eventId, volunteerId);
        return assignmentId > 0;
    }

    @Override
    public boolean undo() {
        return service.undoAssignment(assignmentId);
    }

    @Override
    public String getDescription() {
        return "Assign volunteer : " + volunteerId + " to event : " + eventId;
    }
}
