package nonprofit.view;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import nonprofit.service.SupabaseAuthService;
import nonprofit.service.SupabaseAuthService.Account;

// Admin-only tab for existing email accounts. Load on selection like other tabs.
class UsersPanel extends TabPanel {
    private final SupabaseAuthService auth;
    private final DefaultTableModel model = newModel("Email", "Role");
    private final JTable table = Ui.table(model);
    private final JButton change = primaryButton("Change role", this::changeRole);
    private List<Account> users = List.of();

    UsersPanel(SupabaseAuthService auth) {
        this.auth = auth;
        add(new JLabel("Select an account to change its role. The user will see updated menus at next sign-in."),
                BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        change.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            Account user = selectedUser();
            boolean editable = user != null && !user.id.equals(auth.currentUser().id);
            change.setEnabled(editable);
            change.setText(editable ? (user.admin ? "Make staff" : "Make admin") : "Change role");
        });
        add(Ui.searchable(table), BorderLayout.CENTER);
        add(buttonRow(change, button("Refresh", this::refresh)), BorderLayout.SOUTH);
    }

    private Account selectedUser() {
        int row = table.getSelectedRow();
        return row < 0 ? null : users.get(table.convertRowIndexToModel(row));
    }

    private void changeRole() {
        Account user = selectedUser();
        if (user == null) return;
        String role = user.admin ? "Staff" : "Admin";
        int answer = JOptionPane.showConfirmDialog(this, "Change " + user.email + " to " + role + "?",
                "Change role", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        auth.setAdmin(user.id, !user.admin);
        refresh();
    }

    @Override
    protected void refresh() {
        table.clearSelection();
        model.setRowCount(0);
        users = auth.listUsers();
        for (Account user : users) {
            String email = user.email + (user.id.equals(auth.currentUser().id) ? " (you)" : "");
            model.addRow(new Object[]{email, user.admin ? "Admin" : "Staff"});
        }
    }
}
