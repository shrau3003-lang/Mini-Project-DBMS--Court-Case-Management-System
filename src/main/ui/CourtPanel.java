package main.ui;

import main.dao.CourtDAO;
import main.model.Court;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** The Courts page. */
public class CourtPanel extends ListPanel {

    private final CourtDAO dao = new CourtDAO();

    public CourtPanel() {
        super("Court Management", "court",
              new String[] { "Court ID", "Court Name", "Type", "Location", "Contact No" },
              "Search (ID, name, type, location, contact):");
        refresh();   // must be the last line
    }

    @Override
    protected List<Object[]> fetchRows(String keyword) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        for (Court c : dao.search(keyword)) {
            rows.add(new Object[] {
                    c.getCourtId(),
                    c.getCourtName(),
                    nz(c.getCourtType()),
                    nz(c.getLocation()),
                    str(c.getContNo())
            });
        }
        return rows;
    }

    @Override
    protected void addRecord() {
        try {
            CourtFormDialog dialog = new CourtFormDialog(owner(), null, dao.getNextId());
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Court added successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Add Court form", ex);
        }
    }

    @Override
    protected void editRecord(int id) {
        try {
            Court existing = dao.getById(id);
            if (existing == null) {
                notFound();
                return;
            }
            CourtFormDialog dialog = new CourtFormDialog(owner(), existing, id);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Court " + id + " updated successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Edit Court form", ex);
        }
    }

    @Override
    protected void viewRecord(int id) {
        try {
            Court c = dao.getById(id);
            if (c == null) {
                notFound();
                return;
            }
            int[] use = dao.getUsage(id);
            StringBuilder sb = new StringBuilder();
            sb.append("Court ID     : ").append(c.getCourtId()).append("\n");
            sb.append("Court Name   : ").append(c.getCourtName()).append("\n");
            sb.append("Type         : ").append(nz(c.getCourtType())).append("\n");
            sb.append("Location     : ").append(nz(c.getLocation())).append("\n");
            sb.append("Contact No   : ").append(str(c.getContNo())).append("\n");
            sb.append("\nJudges in this court : ").append(use[0]).append("\n");
            sb.append("Cases in this court  : ").append(use[1]).append("\n");
            showDetails("Court Details", sb.toString());
        } catch (SQLException ex) {
            showError("Could not load court details", ex);
        }
    }

    @Override
    protected void deleteRecord(int id) {
        String name = getSelectedValue(1);
        try {
            int[] use = dao.getUsage(id);
            if (use[0] > 0 || use[1] > 0) {
                JOptionPane.showMessageDialog(this,
                        "Court " + id + " (" + name + ") cannot be deleted.\n\n"
                        + "It is still used by:\n"
                        + "   - " + use[0] + " judge(s)\n"
                        + "   - " + use[1] + " case(s)\n\n"
                        + "Change or remove those records first.",
                        "Cannot delete", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete court " + id + " (" + name + ")?\nThis cannot be undone.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            if (dao.delete(id) == 0) {
                notFound();
                return;
            }
            refresh();
            showSuccess("Court " + id + " deleted.");
        } catch (SQLException ex) {
            showError("Delete failed", ex);
        }
    }
}