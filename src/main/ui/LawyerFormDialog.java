package main.ui;

import main.dao.LawyerDAO;
import main.model.Lawyer;
import main.util.Theme;
import main.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.Window;
import java.sql.SQLException;
import java.util.List;

/** Add / Edit form for one lawyer. */
public class LawyerFormDialog extends BaseFormDialog {

    private final LawyerDAO dao = new LawyerDAO();
    private final boolean editing;

    private final JTextField idField = new JTextField(22);
    private final JTextField nameField = new JTextField(22);
    private final JComboBox<String> roleCombo;
    private final JTextField contactField = new JTextField(22);

    /**
     * @param existing null = Add mode, otherwise Edit mode for that lawyer
     * @param nextId   suggested ID for Add mode (read from MySQL)
     * @param roles    roles already used in the table (the box is also editable)
     */
    public LawyerFormDialog(Window owner, Lawyer existing, int nextId, List<String> roles) {
        super(owner, existing == null ? "Add New Lawyer" : "Edit Lawyer");
        this.editing = existing != null;

        roleCombo = new JComboBox<>(roles.toArray(new String[0]));
        roleCombo.setEditable(true);

        Theme.styleField(idField);
        Theme.styleField(nameField);
        Theme.styleCombo(roleCombo);
        Theme.styleField(contactField);

        if (editing) {
            idField.setText(String.valueOf(existing.getLawyerId()));
            FormUtil.lock(idField);                       // primary key must not change
            nameField.setText(existing.getLawyerName());
            roleCombo.setSelectedItem(existing.getRole() == null ? "" : existing.getRole());
            contactField.setText(existing.getContNo() == null ? "" : existing.getContNo().toString());
        } else {
            idField.setText(String.valueOf(nextId));
            roleCombo.setSelectedItem("");
        }

        addRow("Lawyer ID *", idField);
        addRow("Lawyer Name *", nameField);
        addRow("Role (pick or type)", roleCombo);
        addRow("Contact No (10 digits)", contactField);
        finishLayout(editing ? "Update" : "Save");
    }

    @Override
    protected boolean save() throws SQLException {
        Lawyer l = new Lawyer();
        l.setLawyerId(Validator.positiveInt(idField.getText(), "Lawyer ID"));
        l.setLawyerName(Validator.required(nameField.getText(), "Lawyer Name", 50));
        l.setRole(Validator.optional(FormUtil.editorText(roleCombo), "Role", 50));
        l.setContNo(FormUtil.optionalContact(contactField.getText(), "Contact No"));

        if (editing) {
            if (dao.update(l) == 0) {
                JOptionPane.showMessageDialog(this,
                        "This lawyer no longer exists in the database, so nothing was updated.",
                        "Update failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            dao.insert(l);
        }
        return true;
    }
}