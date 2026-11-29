package main.ui;

import main.dao.LawyerDAO;
import main.model.Lawyer;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** The Lawyers page. */
public class LawyerPanel extends ListPanel {

    private final LawyerDAO dao = new LawyerDAO();

    public LawyerPanel() {
        super("Lawyer Management", "lawyer",
              new String[] { "Lawyer ID", "Lawyer Name", "Role", "Contact No" },
              "Search (ID, name, role, contact):");
        refresh();   // must be the last line
    }

    @Override
    protected List<Object[]> fetchRows(String keyword) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        for (Lawyer l : dao.search(keyword)) {
            rows.add(new Object[] {
                    l.getLawyerId(),
                    l.getLawyerName(),
                    nz(l.getRole()),
                    str(l.getContNo())
            });
        }
        return rows;
    }

    @Override
    protected void addRecord() {
        try {
            LawyerFormDialog dialog = new LawyerFormDialog(owner(), null, dao.getNextId(), dao.getRoles());
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Lawyer added successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Add Lawyer form", ex);
        }
    }

    @Override
    protected void editRecord(int id) {
        try {
            Lawyer existing = dao.getById(id);
            if (existing == null) {
                notFound();
                return;
            }
            LawyerFormDialog dialog = new LawyerFormDialog(owner(), existing, id, dao.getRoles());
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Lawyer " + id + " updated successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Edit Lawyer form", ex);
        }
    }

    @Override
    protected void viewRecord(int id) {
        try {
            Lawyer l = dao.getById(id);
            if (l == null) {
                notFound();
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Lawyer ID    : ").append(l.getLawyerId()).append("\n");
            sb.append("Lawyer Name  : ").append(l.getLawyerName()).append("\n");
            sb.append("Role         : ").append(nz(l.getRole())).append("\n");
            sb.append("Contact No   : ").append(str(l.getContNo())).append("\n");
            sb.append("\nCases linked to this lawyer : ").append(dao.getCaseCount(id)).append("\n");
            showDetails("Lawyer Details", sb.toString());
        } catch (SQLException ex) {
            showError("Could not load lawyer details", ex);
        }
    }

    @Override
    protected void deleteRecord(int id) {
        String name = getSelectedValue(1);
        try {
            int cases = dao.getCaseCount(id);
            if (cases > 0) {
                JOptionPane.showMessageDialog(this,
                        "Lawyer " + id + " (" + name + ") cannot be deleted.\n\n"
                        + "This lawyer is still linked to " + cases + " case(s).\n"
                        + "Remove those links first (Case-Lawyer tab).",
                        "Cannot delete", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete lawyer " + id + " (" + name + ")?\nThis cannot be undone.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            if (dao.delete(id) == 0) {
                notFound();
                return;
            }
            refresh();
            showSuccess("Lawyer " + id + " deleted.");
        } catch (SQLException ex) {
            showError("Delete failed", ex);
        }
    }
}