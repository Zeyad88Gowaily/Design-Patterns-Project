package nonprofit.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import nonprofit.controller.DashboardPanelController;
import nonprofit.model.Donation;
import nonprofit.model.Event;
import nonprofit.model.Volunteer;

// Shared dashboard with a financial overview or active volunteer assignments.
class DashboardPanel extends TabPanel {
    private final DashboardPanelController controller;
    private final boolean adminView;
    private final JPanel cards = new JPanel(new GridLayout(1, 0, 12, 0));
    private final DefaultTableModel donationModel = newModel("Type", "Amount", "Donor", "Date");
    private final DefaultTableModel eventModel = newModel("Name", "Date", "Location", "Status");

    DashboardPanel(DashboardPanelController controller, boolean adminView) {
        this.controller = controller;
        this.adminView = adminView;

        JPanel lists = new JPanel(new GridLayout(1, 0, 12, 0));
        if (adminView) {
            lists.add(titled("Latest donations", Ui.table(donationModel)));
        } else {
            eventModel.addColumn("Required skills");
            eventModel.addColumn("Assigned volunteers");
        }
        lists.add(titled(adminView ? "Events" : "Active events and assignments", Ui.table(eventModel)));
        add(cards, BorderLayout.NORTH);
        add(lists, BorderLayout.CENTER);
    }

    private static JPanel titled(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private static java.awt.Color borderColor() {
        java.awt.Color color = javax.swing.UIManager.getColor("Component.borderColor");
        if (color != null) {
            return color;
        }
        return java.awt.Color.GRAY;
    }

    private static JPanel card(String label, String value) {
        JLabel number = new JLabel(value);
        number.setFont(number.getFont().deriveFont(Font.BOLD, 26f));
        JLabel caption = new JLabel(label);

        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor(), 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        card.add(number);
        card.add(caption);
        return card;
    }

    @Override
    protected void refresh() {
        cards.removeAll();
        for (Map.Entry<String, String> stat : controller.getStats().entrySet()) {
            cards.add(card(stat.getKey(), stat.getValue()));
        }
        cards.revalidate();
        cards.repaint();

        if (adminView) {
            donationModel.setRowCount(0);
            for (Donation donation : controller.getRecentDonations(8)) {
                donationModel.addRow(new Object[]{donation.getType(), donation.getAmount(),
                        donation.getDonor().getName(), donation.getDate()});
            }
        }
        eventModel.setRowCount(0);
        for (Event event : controller.getEvents()) {
            if (adminView) {
                eventModel.addRow(new Object[]{event.getName(), event.getDate(),
                        event.getLocation(), event.getStatus()});
            } else if (!event.getState().nextStates().isEmpty()) {
                String names = event.getVolunteers().stream().map(Volunteer::getName)
                        .collect(Collectors.joining(", "));
                eventModel.addRow(new Object[]{event.getName(), event.getDate(), event.getLocation(),
                        event.getStatus(), String.join(", ", event.getRequiredSkills()),
                        names.isEmpty() ? "Unassigned" : names});
            }
        }
    }
}
