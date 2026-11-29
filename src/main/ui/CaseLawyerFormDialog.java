package main.ui;

import main.dao.CaseLawyerDAO;
import main.model.CaseLawyer;
import main.model.ComboItem;
import main.util.Theme;
import main.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Assign a lawyer to a case (Add mode) or change the dates of an existing link (Edit mode).
 * In Edit mode the case and lawyer are read-only: they are the primary key of cases_lawyer.
 */
public class CaseLawyerFormDialog extends BaseFormDialog {

    private final CaseLawyerDAO dao = new CaseLawyerDAO();
    private final boolean editing;
    private final int caseId;
    private final CaseLawyer existing;

    private final JTextField caseField = new JTextField(26);
    private final JTextField lawyerField = new JTextField(26);                 // Edit mode only
    private final JComboBox<ComboItem> lawyerCombo = new JComboBox<>();        // Add mode only
    private final JTextField startField = new JTextField(26);
    private final JTextField endField = new JTextField(26);

    /**
     * @param caseId       the case the lawyer is linked to
     * @param caseLabel    text shown for the case, e.g. "3 - Property dispute"
     * @param existing     null = Add mode, otherwise the link to edit
     * @param availableLawyers lawyers not yet linked to this case (used in Add mode)
     */
    public CaseLawyerFormDialog(Window owner, int caseId, String caseLabel,
                                CaseLawyer existing, List<ComboItem> availableLawyers) {
        super(owner, existing == null ? "Assign Lawyer" : "Edit Lawyer Dates");
        this.editing = existing != null;
        this.caseId = caseId;
        this.existing = existing;

        Theme.styleField(caseField);
        Theme.styleField(lawyerField);
        Theme.styleCombo(lawyerCombo);
        Theme.styleField(startField);
        Theme.styleField(endField);

        caseField.setText(caseLabel);
        FormUtil.lock(caseField);

        addRow("Case", caseField);

        if (editing) {
            lawyerField.setText(existing.getLawyerId() + " - " + existing.getLawyerName());
            FormUtil.lock(lawyerField);
            startField.setText(existing.getStartingDt() == null ? "" : existing.getStartingDt().toString());
            endField.setText(existing.getEndDt() == null ? "" : existing.getEndDt().toString());
            addRow("Lawyer", lawyerField);
        } else {
            for (ComboItem item : availableLawyers) {
                lawyerCombo.addItem(item);
            }
            startField.setText(LocalDate.now().toString());
            addRow("Lawyer *", lawyerCombo);
        }

        addRow("Starting Date (yyyy-MM-dd)", startField);
        addRow("End Date (yyyy-MM-dd, optional)", endField);
        finishLayout(editing ? "Update" : "Assign");
    }

    @Override
    protected boolean save() throws SQLException {
        LocalDate start = Validator.optionalDate(startField.getText(), "Starting Date");
        LocalDate end = Validator.optionalDate(endField.getText(), "End Date");
        if (start != null && end != null && end.isBefore(start)) {
            throw new IllegalArgumentException("End Date cannot be before the Starting Date.");
        }

        if (editing) {
            int changed = dao.updateDates(caseId, existing.getLawyerId(), start, end);
            if (changed == 0) {
                JOptionPane.showMessageDialog(this,
                        "This link no longer exists in the database, so nothing was updated.",
                        "Update failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            ComboItem lawyer = (ComboItem) lawyerCombo.getSelectedItem();
            if (lawyer == null) {
                throw new IllegalArgumentException("Please choose a lawyer.");
            }
            dao.assign(caseId, lawyer.getId(), start, end);
        }
        return true;
    }
}