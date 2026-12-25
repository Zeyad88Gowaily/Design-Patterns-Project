package nonprofit.view;

import java.awt.BorderLayout;
import java.time.Year;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import nonprofit.controller.DonationPanelController;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.template.DonationReceiptDocument;
import nonprofit.template.TaxDocument;

// Swing tab for donors, donations, payment provider, receipts, and tax docs.
class DonationsPanel extends TabPanel {

    private static final String[] RECEIPT_CHANNELS = {"email", "sms", "social"};
    private static final String[] PAYMENT_PROVIDERS = {"Stripe", "PayPal"};

    private final DonationPanelController controller;
    private final DefaultTableModel donorModel = newModel("ID", "Name", "Email", "Phone", "Notification");
    private final DefaultTableModel donationModel = newModel("ID", "Type", "Amount", "Donor", "Date", "Payment Ref");
    private final JTable donorTable = Ui.table(donorModel);
    private final JTable donationTable = Ui.table(donationModel);

    DonationsPanel(DonationPanelController controller, boolean admin) {
        this.controller = controller;

        JPanel donationActions = buttonRow(
                primaryButton("Make Donation", this::makeDonation),
                button("Receipt", this::showReceipt));
        if (admin) donationActions.add(button("Delete Donation", this::deleteDonation));
        donationActions.add(button("Refresh", this::refreshDonations));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                section("Donors", donorTable, buttonRow(
                        primaryButton("Add Donor", this::addDonor),
                        button("Edit Donor", this::editDonor),
                        button("Delete Donor", this::deleteDonor),
                        button("Tax Doc", this::showTaxDocument),
                        button("Refresh", this::refreshDonors))),
                section("Donations", donationTable, donationActions));
        split.setResizeWeight(0.4);
        add(split, BorderLayout.CENTER);

        refresh();
    }

    private JPanel section(String title, JTable table, JPanel buttons) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(Ui.searchable(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void addDonor() {
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();
        JComboBox<String> channel = new JComboBox<>(RECEIPT_CHANNELS);
        JPanel fields = form("Name:", name, "Email:", email, "Phone:", phone, "Donation receipt via:", channel);
        if (JOptionPane.showConfirmDialog(this, fields, "Add Donor", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) {
            return;
        }
        if (name.getText().trim().isEmpty()) {
            showError("Name is required.");
            return;
        }
        String selected = (String) channel.getSelectedItem();
        if ("sms".equals(selected) && phone.getText().trim().isEmpty()) {
            showError("A phone number is required for SMS receipts.");
            return;
        }
        controller.addDonor(name.getText().trim(), email.getText().trim(), phone.getText().trim(), selected);
        refreshDonors();
    }

    private void editDonor() {
        int id = selectedId(donorTable, "a donor");
        if (id < 0) return;
        Donor donor = controller.getDonorById(id);
        if (donor == null) {
            showError("Not found.");
            return;
        }
        JTextField name = new JTextField(donor.getName());
        JTextField email = new JTextField(donor.getEmail());
        JTextField phone = new JTextField(donor.getPhone());
        JComboBox<String> channel = new JComboBox<>(RECEIPT_CHANNELS);
        channel.setSelectedItem(donor.getNotificationChannel());
        JPanel fields = form("Name:", name, "Email:", email, "Phone:", phone, "Donation receipt via:", channel);
        if (JOptionPane.showConfirmDialog(this, fields, "Edit Donor #" + id, JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {
            controller.updateDonor(id, name.getText().trim(), email.getText().trim(),
                    phone.getText().trim(), (String) channel.getSelectedItem());
            refreshDonors();
        }
    }

    private void deleteDonor() {
        int id = selectedId(donorTable, "a donor");
        if (id >= 0 && confirmDelete("donor #" + id)) {
            controller.deleteDonor(id);
            refreshDonors();
        }
    }

    private void makeDonation() {
        List<Donor> donors = controller.getDonors();
        if (donors.isEmpty()) {
            showError("Add a donor first.");
            return;
        }
        List<String> types = controller.getDonationTypes();
        if (types.isEmpty()) {
            showError("No donation types configured. Add one in Lookup Tables.");
            return;
        }
        String[] donorNames = new String[donors.size()];
        for (int i = 0; i < donorNames.length; i++) {
            donorNames[i] = "#" + donors.get(i).getId() + " " + donors.get(i).getName();
        }
        JComboBox<String> donorCombo = new JComboBox<>(donorNames);
        JComboBox<String> typeCombo = new JComboBox<>(types.toArray(new String[0]));
        JComboBox<String> providerCombo = new JComboBox<>(PAYMENT_PROVIDERS);
        JTextField amount = new JTextField();
        JTextField detail = new JTextField();
        JCheckBox giftAid = new JCheckBox("Gift Aid (+25%)");
        JCheckBox matching = new JCheckBox("Corporate matching fund (x2)");
        JTextField months = new JTextField("0");
        JPanel fields = form("Donor:", donorCombo, "Type:", typeCombo,
                "Payment Provider (online only):", providerCombo, "Amount:", amount,
                "Item description (in-kind only):", detail,
                "Add-ons:", giftAid, matching, "Recurring months (0 = one-off):", months);
        if (JOptionPane.showConfirmDialog(this, fields, "Make Donation", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            controller.setPaymentProvider((String) providerCombo.getSelectedItem());
            Donation saved = controller.donate(donors.get(donorCombo.getSelectedIndex()),
                    (String) typeCombo.getSelectedItem(), Double.parseDouble(amount.getText().trim()),
                    detail.getText().trim(), giftAid.isSelected(), matching.isSelected(),
                    Integer.parseInt(months.getText().trim()));
            refreshDonations();
            showInfo("Saved: " + saved);
        } catch (NumberFormatException ex) {
            showError("Amount must be a number and months a whole number.");
        }
    }

    // Generate and display a receipt using Template Method.
    private void showReceipt() {
        int id = selectedId(donationTable, "a donation");
        if (id < 0) return;
        for (Donation donation : controller.getDonations()) {
            if (donation.getId() == id) {
                showInfo(new DonationReceiptDocument(donation).generate());
                return;
            }
        }
        showError("Donation not found.");
    }

    // Build a tax statement for the selected donor.
    private void showTaxDocument() {
        int id = selectedId(donorTable, "a donor");
        if (id < 0) return;
        Donor donor = controller.getDonorById(id);
        if (donor == null) {
            showError("Donor not found.");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Calendar year:", Year.now().toString());
        if (input == null) return;
        if (!input.trim().matches("[1-9][0-9]{3}")) {
            showError("Enter a four-digit year.");
            return;
        }
        int year = Integer.parseInt(input.trim());
        showInfo(new TaxDocument(donor, controller.getDonations(), year).generate());
    }

    private void deleteDonation() {
        int id = selectedId(donationTable, "a donation");
        if (id >= 0 && confirmDelete("donation #" + id)) {
            if (!controller.deleteDonation(id)) showError("Donation was not deleted. Check access or refresh.");
            refreshDonations();
        }
    }

    @Override
    protected void refresh() {
        refreshDonors();
        refreshDonations();
    }

    private void refreshDonors() {
        donorModel.setRowCount(0);
        for (Donor donor : controller.getDonors()) {
            donorModel.addRow(new Object[]{donor.getId(), donor.getName(), donor.getEmail(), donor.getPhone(),
                    donor.getNotificationChannel()});
        }
    }

    private void refreshDonations() {
        donationModel.setRowCount(0);
        for (Donation donation : controller.getDonations()) {
            String paymentRef;
            if (donation.getPaymentReference() == null) {
                paymentRef = "";
            } else {
                paymentRef = donation.getPaymentReference();
            }
            donationModel.addRow(new Object[]{donation.getId(), donation.getType(), donation.getAmount(),
                    donation.getDonor().getName(), donation.getDate(), paymentRef});
        }
    }
}
