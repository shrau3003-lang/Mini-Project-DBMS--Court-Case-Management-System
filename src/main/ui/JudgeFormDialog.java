package main.ui;

import main.dao.JudgeDAO;
import main.model.ComboItem;
import main.model.Judge;
import main.util.Theme;
import main.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.Window;
import java.sql.SQLException;
import java.util.List;

/** Add / Edit form for one judge. */
public class JudgeFormDialog extends BaseFormDialog {

    private final JudgeDAO dao = new JudgeDAO();
    private final boolean editing;

    private final JTextField idField = new JTextField(22);
    private final JTextField nameField = new JTextField(22);
    private final JTextField designationField = new JTextField(22);
    private final JComboBox<ComboItem> courtCombo = new JComboBox<>();
    private final JTextField contactField = new JTextField(22);
    private final JTextField joiningField = new JTextField(22);

    /**
     * @param existing null = Add mode, otherwise Edit mode for that judge
     * @param nextId   suggested ID for Add mode (read from MySQL)
     * @param courts   court dropdown items (from LookupDAO)
     */
    public JudgeFormDialog(Window owner, Judge existing, int nextId, List<ComboItem> courts) {
        super(owner, existing == null ? "Add New Judge" : "Edit Judge");
        this.editing = existing != null;

        courtCombo.addItem(ComboItem.NONE);
        for (ComboItem c : courts) {
            courtCombo.addItem(c);
        }

        Theme.styleField(idField);
        Theme.styleField(nameField);
        Theme.styleField(designationField);
        Theme.styleCombo(courtCombo);
        Theme.styleField(contactField);
        Theme.styleField(joiningField);

        if (editing) {
            idField.setText(String.valueOf(existing.getJudgeId()));
            FormUtil.lock(idField);                       // primary key must not change
            nameField.setText(existing.getJudgeName());
            designationField.setText(existing.getDesignation() == null ? "" : existing.getDesignation());
            FormUtil.selectById(courtCombo, existing.getCourtId());
            contactField.setText(existing.getContNo() == null ? "" : existing.getContNo().toString());
            joiningField.setText(existing.getJoiningDt() == null ? "" : existing.getJoiningDt().toString());
        } else {
            idField.setText(String.valueOf(nextId));
        }

        addRow("Judge ID *", idField);
        addRow("Judge Name *", nameField);
        addRow("Designation", designationField);
        addRow("Court", courtCombo);
        addRow("Contact No (10 digits)", contactField);
        addRow("Joining Date (yyyy-MM-dd)", joiningField);
        finishLayout(editing ? "Update" : "Save");
    }

    @Override
    protected boolean save() throws SQLException {
        Judge j = new Judge();
        j.setJudgeId(Validator.positiveInt(idField.getText(), "Judge ID"));
        j.setJudgeName(Validator.required(nameField.getText(), "Judge Name", 50));
        j.setDesignation(Validator.optional(designationField.getText(), "Designation", 50));
        j.setCourtId(((ComboItem) courtCombo.getSelectedItem()).getId());
        j.setContNo(FormUtil.optionalContact(contactField.getText(), "Contact No"));
        j.setJoiningDt(Validator.optionalDate(joiningField.getText(), "Joining Date"));

        if (editing) {
            if (dao.update(j) == 0) {
                JOptionPane.showMessageDialog(this,
                        "This judge no longer exists in the database, so nothing was updated.",
                        "Update failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            dao.insert(j);
        }
        return true;
    }
}