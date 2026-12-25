package nonprofit.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import nonprofit.model.Event;
import nonprofit.model.EventState;
import nonprofit.model.Registration;
import nonprofit.model.Ticket;
import nonprofit.model.Volunteer;
import nonprofit.observer.Observer;
import nonprofit.observer.Subject;
import nonprofit.repository.DataStore;
import nonprofit.repository.SupabaseException;

// Service for events, state checks, assignments, registrations, and tickets.
public class EventService implements Subject {
    private DataStore db = DataStore.getInstance();
    private final List<Observer> observers = new ArrayList<Observer>();
    private static final int TICKET_START = 1000;

    private final boolean admin;

    public EventService() {
        this(false);
    }

    public EventService(boolean admin) {
        this.admin = admin;
    }

    @Override
    public void attach(Observer observer) { observers.add(observer); }

    @Override
    public void detach(Observer observer) { observers.remove(observer); }

    @Override
    public void notifyObservers(String eventType, Object data) {
        for (Observer observer : observers) {
            observer.update(eventType, data);
        }
    }

    public Event create(String name, String date, String location) {
        Event event = db.events().add(new Event(name, date, location));
        notifyObservers("EVENT_CREATED", event);
        return event;
    }

    public Event create(String name, String date, String location, String eventType,
                        List<String> requiredSkills) {
        Event event = new Event(name, date, location);
        if (eventType == null) {
            event.setEventType("");
        } else {
            event.setEventType(eventType);
        }
        if (requiredSkills != null) {
            event.getRequiredSkills().addAll(requiredSkills);
        }
        Event saved = db.events().add(event);
        notifyObservers("EVENT_CREATED", saved);
        return saved;
    }

    public List<Event> getAll()     { return db.events().getAll(); }
    public Event getById(int id)    { return db.events().getById(id); }

    public boolean update(int id, String name, String date, String location) {
        Event event = db.events().getById(id);
        if (event == null) return false;
        if (name != null && name.length() > 0)         event.setName(name);
        if (date != null && date.length() > 0)         event.setDate(date);
        if (location != null && location.length() > 0) event.setLocation(location);
        return saveDetails(event);
    }

    // Validate the lifecycle transition before saving.
    public boolean changeStatus(int id, EventState next) {
        Event event = getById(id);
        if (event == null) return false;
        event.transitionTo(next);
        return saveDetails(event);
    }

    private boolean saveDetails(Event event) {
        if (!db.events().saveDetails(event)) return false;
        notifyObservers("EVENT_UPDATED", event);
        return true;
    }

    public boolean delete(int id) {
        if (!admin) throw new SecurityException("Only admins can delete events.");
        return db.events().remove(id);
    }

    public boolean assignVolunteer(int eventId, int volunteerId) {
        return createAssignment(eventId, volunteerId) > 0;
    }

    public int createAssignment(int eventId, int volunteerId) {
        Event event = getById(eventId);
        Volunteer volunteer = db.volunteers().getById(volunteerId);
        if (event == null || volunteer == null) return 0;
        for (Volunteer assigned : event.getVolunteers()) {
            if (assigned.getId() == volunteerId) return 0;
        }
        int assignmentId = db.events().addAssignment(eventId, volunteerId);
        event.getVolunteers().add(volunteer);
        notifyObservers("EVENT_UPDATED", event);
        return assignmentId;
    }

    public boolean undoAssignment(int assignmentId) {
        return assignmentId > 0 && db.events().removeAssignment(assignmentId);
    }

    public List<Volunteer> suggestVolunteers(int eventId) {
        Event event = db.events().getById(eventId);
        if (event == null) return new ArrayList<Volunteer>();

        List<Volunteer> suggestions = new ArrayList<Volunteer>();
        for (Volunteer volunteer : db.volunteers().getAll()) {
            for (String required : event.getRequiredSkills()) {
                for (String skill : volunteer.getSkills()) {
                    if (skill.equalsIgnoreCase(required) && !suggestions.contains(volunteer)) {
                        suggestions.add(volunteer);
                    }
                }
            }
        }
        return suggestions;
    }

    // Only OPEN events allow registration and ticketing.
    private Event openEvent(int id) {
        Event event = getById(id);
        if (event != null && !event.getState().allowsRegistration()) {
            throw new IllegalStateException("Registration and ticketing require an OPEN event.");
        }
        return event;
    }

    public Registration register(int eventId, int volunteerId) {
        Event event = openEvent(eventId);
        Volunteer volunteer = db.volunteers().getById(volunteerId);
        if (event == null || volunteer == null) return null;

        for (Registration registration : db.registrations().getAll()) {
            if (registration.getEventId() == eventId && registration.getVolunteerId() == volunteerId) {
                return null;
            }
        }

        Registration newRegistration = new Registration(volunteerId, eventId, LocalDate.now().toString());
        return db.registrations().add(newRegistration);
    }

    public boolean undoRegistration(int registrationId, int eventId, int volunteerId) {
        if (registrationId <= 0) return false;
        String message = "Cannot undo registration because a ticket has been issued.";
        for (Ticket ticket : getTickets(eventId)) {
            if (ticket.getVolunteerId() == volunteerId) {
                throw new IllegalStateException(message);
            }
        }
        try {
            return db.registrations().remove(registrationId);
        } catch (SupabaseException ex) {
            // A ticket may have been issued after the check above.
            if (ex.getMessage().contains("tickets_registration_fk")) {
                throw new IllegalStateException(message, ex);
            }
            throw ex;
        }
    }

    public List<Registration> getRegistrations(int eventId) {
        List<Registration> result = new ArrayList<Registration>();
        for (Registration registration : db.registrations().getAll()) {
            if (registration.getEventId() == eventId) result.add(registration);
        }
        return result;
    }

    public Ticket issueTicket(int eventId, int volunteerId) {
        if (openEvent(eventId) == null) return null;
        boolean registered = false;
        for (Registration registration : db.registrations().getAll()) {
            if (registration.getEventId() == eventId && registration.getVolunteerId() == volunteerId) {
                registered = true;
                break;
            }
        }
        if (!registered) return null;

        int highest = TICKET_START;
        for (Ticket existingTicket : db.tickets().getAll()) {
            if (existingTicket.getEventId() == eventId && existingTicket.getVolunteerId() == volunteerId) {
                return null;
            }
            highest = Math.max(highest, numberOf(existingTicket.getTicketNumber()));
        }

        String ticketNumber = "TKT-" + (highest + 1);
        Ticket ticket = new Ticket(ticketNumber, eventId, volunteerId);
        return db.tickets().add(ticket);
    }

    private static int numberOf(String ticketNumber) {
        try {
            return Integer.parseInt(ticketNumber.substring(ticketNumber.lastIndexOf('-') + 1));
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    public List<Ticket> getTickets(int eventId) {
        List<Ticket> result = new ArrayList<Ticket>();
        for (Ticket ticket : db.tickets().getAll()) {
            if (ticket.getEventId() == eventId) result.add(ticket);
        }
        return result;
    }

    public boolean markAttendance(int ticketId) {
        Ticket ticket = db.tickets().getById(ticketId);
        if (ticket == null || ticket.isCheckedIn()) return false;
        Event event = getById(ticket.getEventId());
        if (event == null) return false;
        if (!event.getState().allowsCheckIn()) {
            throw new IllegalStateException("Check-in requires an ONGOING event.");
        }
        ticket.checkIn();
        return db.tickets().save(ticket);
    }
}
