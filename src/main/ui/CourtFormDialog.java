package main.ui;

import main.dao.CourtDAO;
import main.model.Court;
import main.util.Theme;
import main.util.Validator;

import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.Window;
import java.sql.SQLException;

/** Add / Edit form for one court. */
public class CourtFormDialog extends BaseFormDialog {

    private final CourtDAO dao = new CourtDAO();
    private final boolean editing;

    private final JTextField idField = new JTextField(22);
    private final JTextField nameField = new JTextField(22);
    private final JTextField typeField = new JTextField(22);
    private final JTextField locationField = new JTextField(22);
    private final JTextField contactField = new JTextField(22);

    /**
     * @param existing null = Add mode, otherwise Edit mode for that court
     * @param nextId   suggested ID for Add mode (read from MySQL)
     */
    public CourtFormDialog(Window owner, Court existing, int nextId) {
        super(owner, existing == null ? "Add New Court" : "Edit Court");
        this.editing = existing != null;

        Theme.styleField(idField);
        Theme.styleField(nameField);
        Theme.styleField(typeField);
        Theme.styleField(locationField);
        Theme.styleField(contactField);

        if (editing) {
            idField.setText(String.valueOf(existing.getCourtId()));
            FormUtil.lock(idField);                       // primary key must not change
            nameField.setText(existing.getCourtName());
            typeField.setText(existing.getCourtType() == null ? "" : existing.getCourtType());
            locationField.setText(existing.getLocation() == null ? "" : existing.getLocation());
            contactField.setText(existing.getContNo() == null ? "" : existing.getContNo().toString());
        } else {
            idField.setText(String.valueOf(nextId));
        }

        addRow("Court ID *", idField);
        addRow("Court Name *", nameField);
        addRow("Court Type", typeField);
        addRow("Location", locationField);
        addRow("Contact No (10 digits)", contactField);
        finishLayout(editing ? "Update" : "Save");
    }

    @Override
    protected boolean save() throws SQLException {
        Court c = new Court();
        c.setCourtId(Validator.positiveInt(idField.getText(), "Court ID"));
        c.setCourtName(Validator.required(nameField.getText(), "Court Name", 50));
        c.setCourtType(Validator.optional(typeField.getText(), "Court Type", 50));
        c.setLocation(Validator.optional(locationField.getText(), "Location", 50));
        c.setContNo(FormUtil.optionalContact(contactField.getText(), "Contact No"));

        if (editing) {
            if (dao.update(c) == 0) {
                JOptionPane.showMessageDialog(this,
                        "This court no longer exists in the database, so nothing was updated.",
                        "Update failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            dao.insert(c);
        }
        return true;
    }
}