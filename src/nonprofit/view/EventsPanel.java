package nonprofit.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import nonprofit.controller.EventPanelController;
import nonprofit.controller.LookupPanelController;
import nonprofit.model.Event;
import nonprofit.model.EventState;
import nonprofit.model.Registration;
import nonprofit.model.Ticket;
import nonprofit.model.Volunteer;

// Swing tab for events, status changes, registrations, tickets, and undo/redo.
class EventsPanel extends TabPanel {
    private final EventPanelController controller;
    private final LookupPanelController lookups;
    private final DefaultTableModel model = newModel(
            "ID", "Name", "Type", "Date", "Location", "Status", "Volunteers", "Required Skills");
    private final JTable table = Ui.table(model);

    EventsPanel(EventPanelController controller, LookupPanelController lookups, boolean admin) {
        this.controller = controller;
        this.lookups = lookups;
        add(Ui.searchable(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(3, 1, 5, 0));
        JPanel eventActions = buttonRow(
                primaryButton("Create", this::createEvent),
                button("Edit", this::editEvent),
                button("Status", this::changeStatus));
        if (admin) eventActions.add(button("Delete", this::deleteEvent));
        eventActions.add(button("Refresh", this::refresh));
        buttons.add(eventActions);
        buttons.add(buttonRow(
                button("Assign Volunteer", this::assignVolunteer),
                button("Suggest Volunteers", this::suggestVolunteers),
                button("Undo", this::undoLast),
                button("Redo", this::redoLast)));
        buttons.add(buttonRow(
                button("Register", this::register),
                button("Issue Ticket", this::issueTicket),
                button("Mark Attendance", this::markAttendance),
                button("List Registrations", this::listRegistrations),
                button("List Tickets", this::listTickets)));
        add(buttons, BorderLayout.SOUTH);
        refresh();
    }

    private void createEvent() {
        JTextField name = new JTextField();
        JTextField date = new JTextField();
        JTextField location = new JTextField();
        JComboBox<String> type = lookupCombo(lookups, "EVENT_TYPE", "");
        JTextField skills = new JTextField();
        JPanel fields = form("Name:", name, "Date:", date, "Location:", location,
                "Event Type (optional):", type, "Required Skills (comma-sep, optional):", skills);
        if (JOptionPane.showConfirmDialog(this, fields, "Create Event", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) {
            return;
        }
        if (name.getText().trim().isEmpty()) {
            showError("Name is required.");
            return;
        }
        controller.create(name.getText().trim(), date.getText().trim(), location.getText().trim(),
                comboText(type), splitList(skills.getText()));
        refresh();
    }

    private void editEvent() {
        int id = selectedId(table, "an event");
        if (id < 0) return;
        Event event = controller.getById(id);
        if (event == null) {
            showError("Not found.");
            return;
        }
        JTextField name = new JTextField(event.getName());
        JTextField date = new JTextField(event.getDate());
        JTextField location = new JTextField(event.getLocation());
        JPanel fields = form("Name:", name, "Date:", date, "Location:", location);
        if (JOptionPane.showConfirmDialog(this, fields, "Edit Event #" + id, JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {
            controller.update(id, name.getText().trim(), date.getText().trim(), location.getText().trim());
            refresh();
        }
    }

    // Show only valid next states from the EventState enum.
    private void changeStatus() {
        int id = selectedId(table, "an event");
        if (id < 0) return;
        Event event = controller.getById(id);
        if (event == null) {
            showError("Event not found.");
            return;
        }
        List<EventState> choices = event.getState().nextStates();
        if (choices.isEmpty()) {
            showInfo(event.getStatus() + " is a final status.");
            return;
        }
        EventState next = (EventState) JOptionPane.showInputDialog(this,
                event.getName() + " is " + event.getStatus() + ". Change to:",
                "Event Status", JOptionPane.QUESTION_MESSAGE, null, choices.toArray(), choices.get(0));
        if (next == null) return;
        if (!controller.changeStatus(id, next)) showError("Could not update the event.");
        refresh();
    }

    private void undoLast() {
        String action = controller.getLastAction();
        if (action.isEmpty()) showInfo("Nothing to undo.");
        else if (controller.undoLast()) showInfo("Undone: " + action);
        else showError("Could not undo " + action + ". The record may have changed.");
        refresh();
    }

    private void redoLast() {
        String action = controller.getRedoAction();
        if (action.isEmpty()) showInfo("Nothing to redo.");
        else if (controller.redoLast()) showInfo("Redone: " + action);
        else showError("Could not redo " + action + ". The record may have changed.");
        refresh();
    }

    private void deleteEvent() {
        int id = selectedId(table, "an event");
        if (id >= 0 && confirmDelete("event #" + id)) {
            if (!controller.delete(id)) showError("Event was not deleted. Check access or refresh.");
            refresh();
        }
    }

    private void assignVolunteer() {
        int eventId = selectedId(table, "an event");
        if (eventId < 0) return;
        Integer volunteerId = askId("Volunteer ID to assign:");
        if (volunteerId != null) {
            if (controller.assignVolunteer(eventId, volunteerId)) {
                showInfo("Assigned.");
            } else {
                showInfo("Event or volunteer not found, or already assigned.");
            }
            refresh();
        }
    }

    private void suggestVolunteers() {
        int eventId = selectedId(table, "an event");
        if (eventId < 0) return;
        List<Volunteer> suggestions = controller.suggestVolunteers(eventId);
        if (suggestions.isEmpty()) {
            showInfo("No matching volunteers found.");
            return;
        }
        StringBuilder text = new StringBuilder("Suggested volunteers:\n");
        for (Volunteer volunteer : suggestions) {
            text.append("  #").append(volunteer.getId()).append(" ").append(volunteer.getName())
                    .append(" skills=").append(volunteer.getSkills()).append("\n");
        }
        showInfo(text.toString());
    }

    private void register() {
        int eventId = selectedId(table, "an event");
        if (eventId < 0) return;
        Integer volunteerId = askId("Volunteer ID to register:");
        if (volunteerId != null) {
            Registration registration = controller.register(eventId, volunteerId);
            if (registration != null) {
                showInfo("Registered: " + registration);
            } else {
                showInfo("Failed (not found or already registered).");
            }
        }
    }

    private void issueTicket() {
        int eventId = selectedId(table, "an event");
        if (eventId < 0) return;
        Integer volunteerId = askId("Volunteer ID to issue ticket for:");
        if (volunteerId != null) {
            Ticket ticket = controller.issueTicket(eventId, volunteerId);
            if (ticket != null) {
                showInfo("Ticket issued: " + ticket);
            } else {
                showInfo("Failed (not registered or already issued).");
            }
        }
    }

    private void markAttendance() {
        Integer ticketId = askId("Ticket ID to check in:");
        if (ticketId != null) {
            if (controller.markAttendance(ticketId)) {
                showInfo("Checked in.");
            } else {
                showInfo("Ticket not found or already checked in.");
            }
        }
    }

    private void listRegistrations() {
        int eventId = selectedId(table, "an event");
        if (eventId < 0) return;
        List<Registration> registrations = controller.getRegistrations(eventId);
        if (registrations.isEmpty()) {
            showInfo("No registrations for event #" + eventId + ".");
            return;
        }
        StringBuilder text = new StringBuilder("Registrations for event #" + eventId + ":\n");
        for (Registration registration : registrations) {
            text.append("  ").append(registration).append("\n");
        }
        showInfo(text.toString());
    }

    private void listTickets() {
        int eventId = selectedId(table, "an event");
        if (eventId < 0) return;
        List<Ticket> tickets = controller.getTickets(eventId);
        if (tickets.isEmpty()) {
            showInfo("No tickets for event #" + eventId + ".");
            return;
        }
        StringBuilder text = new StringBuilder("Tickets for event #" + eventId + ":\n");
        for (Ticket ticket : tickets) {
            text.append("  ").append(ticket).append("\n");
        }
        showInfo(text.toString());
    }

    private Integer askId(String prompt) {
        String input = JOptionPane.showInputDialog(this, prompt);
        if (input == null) return null;
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            showError("Invalid ID.");
            return null;
        }
    }

    @Override
    protected void refresh() {
        model.setRowCount(0);
        for (Event event : controller.getAll()) {
            model.addRow(new Object[]{event.getId(), event.getName(), event.getEventType(), event.getDate(),
                    event.getLocation(), event.getStatus(), event.getVolunteers().size(),
                    String.join(", ", event.getRequiredSkills())});
        }
    }
}
