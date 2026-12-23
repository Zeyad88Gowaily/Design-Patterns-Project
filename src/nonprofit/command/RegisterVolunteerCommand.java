package nonprofit.command;

import nonprofit.model.Registration;
import nonprofit.repository.DataStore;
import nonprofit.service.EventService;

// Command that registers a volunteer for an event and can undo it.
public class RegisterVolunteerCommand implements Command {
    private final EventService service;
    private final int eventId;
    private final int volunteerId;
    private int createdRegistrationId;
    private Registration createdRegistration;

    public RegisterVolunteerCommand(EventService service, int eventId, int volunteerId) {
        this.service = service;
        this.eventId = eventId;
        this.volunteerId = volunteerId;
    }

    @Override
    public boolean execute() {
        createdRegistration = service.register(eventId, volunteerId);
        if (createdRegistration == null) {
            return false;
        }
        createdRegistrationId = createdRegistration.getId();
        return true;
    }

    @Override
    public boolean undo() {
        if (createdRegistrationId <= 0) {
            return false;
        }
        return DataStore.getInstance().registrations().remove(createdRegistrationId);
    }

    @Override
    public String getDescription() {
        return "Register volunteer : " + volunteerId + " for event : " + eventId;
    }

    public Registration getCreatedRegistration() {
        return createdRegistration;
    }
}
