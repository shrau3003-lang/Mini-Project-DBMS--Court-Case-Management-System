package main.ui;

import main.dao.JudgeDAO;
import main.dao.LookupDAO;
import main.model.Judge;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** The Judges page. */
public class JudgePanel extends ListPanel {

    private final JudgeDAO dao = new JudgeDAO();
    private final LookupDAO lookupDao = new LookupDAO();

    public JudgePanel() {
        super("Judge Management", "judge",
              new String[] { "Judge ID", "Judge Name", "Designation", "Court", "Contact No", "Joining Date" },
              "Search (ID, name, designation, court, contact):");
        refresh();   // must be the last line
    }

    @Override
    protected List<Object[]> fetchRows(String keyword) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        for (Judge j : dao.search(keyword)) {
            rows.add(new Object[] {
                    j.getJudgeId(),
                    j.getJudgeName(),
                    nz(j.getDesignation()),
                    nz(j.getCourtName()),
                    str(j.getContNo()),
                    str(j.getJoiningDt())
            });
        }
        return rows;
    }

    @Override
    protected void addRecord() {
        try {
            JudgeFormDialog dialog = new JudgeFormDialog(owner(), null, dao.getNextId(), lookupDao.getCourts());
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Judge added successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Add Judge form", ex);
        }
    }

    @Override
    protected void editRecord(int id) {
        try {
            Judge existing = dao.getById(id);
            if (existing == null) {
                notFound();
                return;
            }
            JudgeFormDialog dialog = new JudgeFormDialog(owner(), existing, id, lookupDao.getCourts());
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Judge " + id + " updated successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Edit Judge form", ex);
        }
    }

    @Override
    protected void viewRecord(int id) {
        try {
            Judge j = dao.getById(id);
            if (j == null) {
                notFound();
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Judge ID     : ").append(j.getJudgeId()).append("\n");
            sb.append("Judge Name   : ").append(j.getJudgeName()).append("\n");
            sb.append("Designation  : ").append(nz(j.getDesignation())).append("\n");
            sb.append("Court        : ").append(j.getCourtId() == null ? "-"
                    : j.getCourtId() + " - " + nz(j.getCourtName())).append("\n");
            sb.append("Contact No   : ").append(str(j.getContNo())).append("\n");
            sb.append("Joining Date : ").append(str(j.getJoiningDt())).append("\n");
            sb.append("\nCases assigned to this judge : ").append(dao.getCaseCount(id)).append("\n");
            showDetails("Judge Details", sb.toString());
        } catch (SQLException ex) {
            showError("Could not load judge details", ex);
        }
    }

    @Override
    protected void deleteRecord(int id) {
        String name = getSelectedValue(1);
        try {
            int cases = dao.getCaseCount(id);
            if (cases > 0) {
                JOptionPane.showMessageDialog(this,
                        "Judge " + id + " (" + name + ") cannot be deleted.\n\n"
                        + "This judge is still assigned to " + cases + " case(s).\n"
                        + "Change the judge of those cases first.",
                        "Cannot delete", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete judge " + id + " (" + name + ")?\nThis cannot be undone.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            if (dao.delete(id) == 0) {
                notFound();
                return;
            }
            refresh();
            showSuccess("Judge " + id + " deleted.");
        } catch (SQLException ex) {
            showError("Delete failed", ex);
        }
    }
}