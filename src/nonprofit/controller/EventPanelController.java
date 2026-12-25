package nonprofit.controller;

import java.util.List;

import nonprofit.command.AssignVolunteerCommand;
import nonprofit.command.CommandHistory;
import nonprofit.command.RegisterVolunteerCommand;
import nonprofit.model.Event;
import nonprofit.model.EventState;
import nonprofit.model.Registration;
import nonprofit.model.Ticket;
import nonprofit.model.Volunteer;
import nonprofit.service.EventService;

// Controller linking the Events tab to EventService and CommandHistory.
public class EventPanelController {
    private final EventService service;
    private final CommandHistory history = new CommandHistory();

    public EventPanelController(EventService service) {
        this.service = service;
    }

    public Event create(String name, String date, String location, String type,
                        List<String> requiredSkills) {
        return service.create(name, date, location, type, requiredSkills);
    }

    public Event getById(int id) {
        return service.getById(id);
    }

    public boolean update(int id, String name, String date, String location) {
        return service.update(id, name, date, location);
    }

    public boolean changeStatus(int id, EventState next) {
        return service.changeStatus(id, next);
    }

    public boolean delete(int id) {
        return service.delete(id);
    }

    public boolean assignVolunteer(int eventId, int volunteerId) {
        return history.run(new AssignVolunteerCommand(service, eventId, volunteerId));
    }

    public List<Volunteer> suggestVolunteers(int eventId) {
        return service.suggestVolunteers(eventId);
    }

    public Registration register(int eventId, int volunteerId) {
        RegisterVolunteerCommand cmd = new RegisterVolunteerCommand(service, eventId, volunteerId);
        if (history.run(cmd)) {
            return cmd.getCreatedRegistration();
        }
        return null;
    }

    public boolean undoLast() {
        return history.undoLast();
    }

    public boolean redoLast() {
        return history.redoLast();
    }

    public String getRedoAction() {
        return history.getRedoDescription();
    }

    public String getLastAction() {
        return history.getLastDescription();
    }

    public Ticket issueTicket(int eventId, int volunteerId) {
        return service.issueTicket(eventId, volunteerId);
    }

    public boolean markAttendance(int ticketId) {
        return service.markAttendance(ticketId);
    }

    public List<Registration> getRegistrations(int eventId) {
        return service.getRegistrations(eventId);
    }

    public List<Ticket> getTickets(int eventId) {
        return service.getTickets(eventId);
    }

    public List<Event> getAll() {
        return service.getAll();
    }
}
