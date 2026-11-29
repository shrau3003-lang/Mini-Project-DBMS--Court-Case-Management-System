package main.ui;

import main.dao.JudgementDAO;
import main.dao.LookupDAO;
import main.model.ComboItem;
import main.model.Judgement;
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
 * Add / Edit form for one judgement.
 * In Edit mode the Judgement ID and the Case are read-only, because together they are the primary key.
 * The case status is changed by the AfterJudgementInsert trigger, not by this class.
 */
public class JudgementFormDialog extends BaseFormDialog {

    private final JudgementDAO dao = new JudgementDAO();
    private final boolean editing;
    private final Judgement existing;
    private int savedCaseId = -1;

    private final JTextField idField = new JTextField(30);
    private final JComboBox<ComboItem> caseCombo = new JComboBox<>();      // Add mode only
    private final JTextField caseField = new JTextField(30);               // Edit mode only
    private final JTextField dateField = new JTextField(30);
    private final JTextField decisionField = new JTextField(30);
    private final JTextField sumField = new JTextField(30);

    /**
     * @param existing null = Add mode, otherwise the judgement to edit
     * @throws SQLException if the case list or the next ID cannot be read
     */
    public JudgementFormDialog(Window owner, Judgement existing) throws SQLException {
        super(owner, existing == null ? "Add New Judgement" : "Edit Judgement");
        this.editing = existing != null;
        this.existing = existing;

        Theme.styleField(idField);
        Theme.styleCombo(caseCombo);
        Theme.styleField(caseField);
        Theme.styleField(dateField);
        Theme.styleField(decisionField);
        Theme.styleField(sumField);

        if (editing) {
            idField.setText(String.valueOf(existing.getJudgementId()));
            FormUtil.lock(idField);
            caseField.setText(existing.getCaseId() + " - " + existing.getCaseTitle());
            FormUtil.lock(caseField);
            dateField.setText(existing.getJudgementDt() == null ? "" : existing.getJudgementDt().toString());
            decisionField.setText(existing.getDecision());
            sumField.setText(existing.getJudgementSum() == null ? "" : existing.getJudgementSum());

            addRow("Judgement ID", idField);
            addRow("Case", caseField);
        } else {
            List<ComboItem> cases = new LookupDAO().getCases();
            if (cases.isEmpty()) {
                throw new SQLException("There is no case in the database yet. Add a case first.");
            }
            for (ComboItem c : cases) {
                caseCombo.addItem(c);
            }
            idField.setText(String.valueOf(dao.getNextId(caseCombo.getItemAt(0).getId())));
            caseCombo.addActionListener(e -> {
                ComboItem sel = (ComboItem) caseCombo.getSelectedItem();
                if (sel != null) {
                    try {
                        idField.setText(String.valueOf(dao.getNextId(sel.getId())));
                    } catch (SQLException ex) {
                        // keep the old suggestion; MySQL will reject a duplicate key on save
                    }
                }
            });
            dateField.setText(LocalDate.now().toString());

            addRow("Case *", caseCombo);
            addRow("Judgement ID *", idField);
        }

        addRow("Judgement Date (yyyy-MM-dd)", dateField);
        addRow("Decision * (max 100)", decisionField);
        addRow("Summary (max 100)", sumField);
        finishLayout(editing ? "Update" : "Save");
    }

    /** Case ID of the record that was saved (only meaningful after isSaved() is true). */
    public int getSavedCaseId() {
        return savedCaseId;
    }

    @Override
    protected boolean save() throws SQLException {
        Judgement j = new Judgement();
        j.setJudgementId(Validator.positiveInt(idField.getText(), "Judgement ID"));
        if (editing) {
            j.setCaseId(existing.getCaseId());
        } else {
            ComboItem c = (ComboItem) caseCombo.getSelectedItem();
            if (c == null) {
                throw new IllegalArgumentException("Please choose a case.");
            }
            j.setCaseId(c.getId());
        }
        j.setJudgementDt(Validator.optionalDate(dateField.getText(), "Judgement Date"));
        j.setDecision(Validator.required(decisionField.getText(), "Decision", 100));
        j.setJudgementSum(Validator.optional(sumField.getText(), "Summary", 100));

        if (editing) {
            if (dao.update(j) == 0) {
                JOptionPane.showMessageDialog(this,
                        "This judgement no longer exists in the database, so nothing was updated.",
                        "Update failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            dao.insert(j);   // the AfterJudgementInsert trigger now marks the case Completed
        }
        savedCaseId = j.getCaseId();
        return true;
    }
}