package main.ui;

import main.dao.ClientDAO;
import main.model.Client;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** The Clients page. */
public class ClientPanel extends ListPanel {

    private final ClientDAO dao = new ClientDAO();

    public ClientPanel() {
        super("Client Management", "client",
              new String[] { "Client ID", "Client Name", "Role", "Contact No", "Address" },
              "Search (ID, name, role, address, contact):");
        refresh();   // must be the last line
    }

    @Override
    protected List<Object[]> fetchRows(String keyword) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        for (Client c : dao.search(keyword)) {
            rows.add(new Object[] {
                    c.getClientId(),
                    c.getClientName(),
                    nz(c.getRole()),
                    str(c.getContNo()),
                    nz(c.getAddress())
            });
        }
        return rows;
    }

    @Override
    protected void addRecord() {
        try {
            ClientFormDialog dialog = new ClientFormDialog(owner(), null, dao.getNextId(), dao.getRoles());
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Client added successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Add Client form", ex);
        }
    }

    @Override
    protected void editRecord(int id) {
        try {
            Client existing = dao.getById(id);
            if (existing == null) {
                notFound();
                return;
            }
            ClientFormDialog dialog = new ClientFormDialog(owner(), existing, id, dao.getRoles());
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Client " + id + " updated successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Edit Client form", ex);
        }
    }

    @Override
    protected void viewRecord(int id) {
        try {
            Client c = dao.getById(id);
            if (c == null) {
                notFound();
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Client ID    : ").append(c.getClientId()).append("\n");
            sb.append("Client Name  : ").append(c.getClientName()).append("\n");
            sb.append("Role         : ").append(nz(c.getRole())).append("\n");
            sb.append("Contact No   : ").append(str(c.getContNo())).append("\n");
            sb.append("Address      : ").append(nz(c.getAddress())).append("\n");
            sb.append("\nCases linked to this client : ").append(dao.getCaseCount(id)).append("\n");
            showDetails("Client Details", sb.toString());
        } catch (SQLException ex) {
            showError("Could not load client details", ex);
        }
    }

    @Override
    protected void deleteRecord(int id) {
        String name = getSelectedValue(1);
        try {
            int cases = dao.getCaseCount(id);
            if (cases > 0) {
                JOptionPane.showMessageDialog(this,
                        "Client " + id + " (" + name + ") cannot be deleted.\n\n"
                        + "This client is still linked to " + cases + " case(s).\n"
                        + "Remove those links first (Case-Client tab).",
                        "Cannot delete", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete client " + id + " (" + name + ")?\nThis cannot be undone.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            if (dao.delete(id) == 0) {
                notFound();
                return;
            }
            refresh();
            showSuccess("Client " + id + " deleted.");
        } catch (SQLException ex) {
            showError("Delete failed", ex);
        }
    }
}