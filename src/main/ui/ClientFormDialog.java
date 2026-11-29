package main.ui;

import main.dao.ClientDAO;
import main.model.Client;
import main.util.Theme;
import main.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.Window;
import java.sql.SQLException;
import java.util.List;

/** Add / Edit form for one client. */
public class ClientFormDialog extends BaseFormDialog {

    private final ClientDAO dao = new ClientDAO();
    private final boolean editing;

    private final JTextField idField = new JTextField(22);
    private final JTextField nameField = new JTextField(22);
    private final JTextField addressField = new JTextField(22);
    private final JComboBox<String> roleCombo;
    private final JTextField contactField = new JTextField(22);

    /**
     * @param existing null = Add mode, otherwise Edit mode for that client
     * @param nextId   suggested ID for Add mode (read from MySQL)
     * @param roles    roles already used in the table (the box is also editable)
     */
    public ClientFormDialog(Window owner, Client existing, int nextId, List<String> roles) {
        super(owner, existing == null ? "Add New Client" : "Edit Client");
        this.editing = existing != null;

        roleCombo = new JComboBox<>(roles.toArray(new String[0]));
        roleCombo.setEditable(true);

        Theme.styleField(idField);
        Theme.styleField(nameField);
        Theme.styleField(addressField);
        Theme.styleCombo(roleCombo);
        Theme.styleField(contactField);

        if (editing) {
            idField.setText(String.valueOf(existing.getClientId()));
            FormUtil.lock(idField);                       // primary key must not change
            nameField.setText(existing.getClientName());
            addressField.setText(existing.getAddress() == null ? "" : existing.getAddress());
            roleCombo.setSelectedItem(existing.getRole() == null ? "" : existing.getRole());
            contactField.setText(existing.getContNo() == null ? "" : existing.getContNo().toString());
        } else {
            idField.setText(String.valueOf(nextId));
            roleCombo.setSelectedItem("");
        }

        addRow("Client ID *", idField);
        addRow("Client Name *", nameField);
        addRow("Address", addressField);
        addRow("Role (pick or type)", roleCombo);
        addRow("Contact No (10 digits)", contactField);
        finishLayout(editing ? "Update" : "Save");
    }

    @Override
    protected boolean save() throws SQLException {
        Client c = new Client();
        c.setClientId(Validator.positiveInt(idField.getText(), "Client ID"));
        c.setClientName(Validator.required(nameField.getText(), "Client Name", 50));
        c.setAddress(Validator.optional(addressField.getText(), "Address", 200));
        c.setRole(Validator.optional(FormUtil.editorText(roleCombo), "Role", 50));
        c.setContNo(FormUtil.optionalContact(contactField.getText(), "Contact No"));

        if (editing) {
            if (dao.update(c) == 0) {
                JOptionPane.showMessageDialog(this,
                        "This client no longer exists in the database, so nothing was updated.",
                        "Update failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            dao.insert(c);
        }
        return true;
    }
}