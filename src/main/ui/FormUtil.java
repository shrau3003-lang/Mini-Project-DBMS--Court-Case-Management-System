package main.ui;

import main.model.ComboItem;
import main.util.Theme;
import main.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Small helpers used by the form dialogs. */
public class FormUtil {

    private FormUtil() { }

    /** Optional 10-digit contact number. Empty text gives null (stored as NULL in MySQL). */
    public static Long optionalContact(String text, String field) {
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) {
            return null;
        }
        return Validator.contactNo(t, field);
    }

    /** Selects the item with this ID, or the first item ("-- None --") if there is no match. */
    public static void selectById(JComboBox<ComboItem> box, Integer id) {
        if (id != null) {
            for (int i = 0; i < box.getItemCount(); i++) {
                Integer itemId = box.getItemAt(i).getId();
                if (itemId != null && itemId.equals(id)) {
                    box.setSelectedIndex(i);
                    return;
                }
            }
        }
        box.setSelectedIndex(0);
    }

    /** Makes a text field read-only and grey (used for primary keys when editing). */
    public static void lock(JTextField field) {
        field.setEditable(false);
        field.setBackground(Theme.LIGHT_GRAY);
    }

    /** Text currently typed in an editable combo box. */
    public static String editorText(JComboBox<String> box) {
        Object o = box.getEditor().getItem();
        return o == null ? "" : o.toString();
    }
}