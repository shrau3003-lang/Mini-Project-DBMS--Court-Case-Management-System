package main.ui;

import main.dao.CaseDAO;
import main.model.ComboItem;
import main.model.LegalCase;
import main.util.DbErrorHelper;
import main.util.Theme;
import main.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Add / Edit form for one case.
 * Save validates the input, runs the INSERT or UPDATE, and closes only if MySQL accepted it.
 * If MySQL rejects it, the real error is shown and the dialog stays open.
 */
public class CaseFormDialog extends JDialog {

    private final CaseDAO dao = new CaseDAO();
    private final boolean editing;
    private boolean saved = false;

    private final JTextField idField = new JTextField(22);
    private final JTextField titleField = new JTextField(22);
    private final JComboBox<String> typeCombo;
    private final JTextField disField = new JTextField(22);
    private final JComboBox<ComboItem> courtCombo = new JComboBox<>();
    private final JComboBox<ComboItem> judgeCombo = new JComboBox<>();
    private final JTextField filingField = new JTextField(22);
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[] { "Pending", "Completed" });

    /**
     * @param existing null = Add mode, otherwise Edit mode for that case
     * @param nextId   suggested ID for Add mode (read from MySQL)
     */
    public CaseFormDialog(Window owner, LegalCase existing, int nextId,
                          List<ComboItem> courts, List<ComboItem> judges, List<String> types) {
        super(owner, existing == null ? "Add New Case" : "Edit Case", ModalityType.APPLICATION_MODAL);
        this.editing = existing != null;

        typeCombo = new JComboBox<>(types.toArray(new String[0]));
        typeCombo.setEditable(true);

        courtCombo.addItem(ComboItem.NONE);
        for (ComboItem c : courts) {
            courtCombo.addItem(c);
        }
        judgeCombo.addItem(ComboItem.NONE);
        for (ComboItem j : judges) {
            judgeCombo.addItem(j);
        }

        // style
        Theme.styleField(idField);
        Theme.styleField(titleField);
        Theme.styleField(disField);
        Theme.styleField(filingField);
        Theme.styleCombo(typeCombo);
        Theme.styleCombo(courtCombo);
        Theme.styleCombo(judgeCombo);
        Theme.styleCombo(statusCombo);

        // fill values
        if (editing) {
            idField.setText(String.valueOf(existing.getCaseId()));
            idField.setEditable(false);                 // primary key must not change
            idField.setBackground(Theme.LIGHT_GRAY);
            titleField.setText(existing.getCaseTitle());
            typeCombo.setSelectedItem(existing.getCaseType() == null ? "" : existing.getCaseType());
            disField.setText(existing.getCaseDis() == null ? "" : existing.getCaseDis());
            selectById(courtCombo, existing.getCourtId());
            selectById(judgeCombo, existing.getJudgeId());
            filingField.setText(existing.getFilingDt() == null ? "" : existing.getFilingDt().toString());
            statusCombo.setSelectedItem(existing.getCaseStatus());
        } else {
            idField.setText(String.valueOf(nextId));
            typeCombo.setSelectedItem("");
            filingField.setText(LocalDate.now().toString());
            statusCombo.setSelectedItem("Pending");
        }

        buildLayout();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public boolean isSaved() {
        return saved;
    }

    // ------------------------------------------------------------ layout

    private void buildLayout() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 24, 10, 24));

        int row = 0;
        addRow(form, row++, "Case ID *", idField);
        addRow(form, row++, "Case Title *", titleField);
        addRow(form, row++, "Case Type (pick or type)", typeCombo);
        addRow(form, row++, "Case Dis.", disField);
        addRow(form, row++, "Court", courtCombo);
        addRow(form, row++, "Judge", judgeCombo);
        addRow(form, row++, "Filing Date (yyyy-MM-dd)", filingField);
        addRow(form, row++, "Case Status *", statusCombo);

        JButton save = Theme.button(editing ? "Update" : "Save", Theme.GREEN);
        JButton cancel = Theme.button("Cancel", Theme.NAVY);
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(Color.WHITE);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 14, 10, 14));
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
    }

    private void addRow(JPanel panel, int row, String labelText, java.awt.Component field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row;
        g.insets = new Insets(6, 4, 6, 12);
        g.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BOLD);
        label.setForeground(Theme.NAVY);
        g.gridx = 0;
        g.weightx = 0;
        panel.add(label, g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 4, 6, 4);
        panel.add(field, g);
    }

    // ------------------------------------------------------------ save

    private void onSave() {
        LegalCase c;
        try {
            c = readForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Please correct the input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (editing) {
                int changed = dao.update(c);
                if (changed == 0) {
                    JOptionPane.showMessageDialog(this,
                            "This case no longer exists in the database, so nothing was updated.",
                            "Update failed", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                dao.insert(c);
            }
            saved = true;
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DbErrorHelper.explain(ex),
                    editing ? "Update failed" : "Insert failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LegalCase readForm() {
        LegalCase c = new LegalCase();
        c.setCaseId(Validator.positiveInt(idField.getText(), "Case ID"));
        c.setCaseTitle(Validator.required(titleField.getText(), "Case Title", 100));
        c.setCaseType(Validator.optional(editorText(typeCombo), "Case Type", 50));
        c.setCaseDis(Validator.optional(disField.getText(), "Case Dis.", 50));
        c.setCourtId(((ComboItem) courtCombo.getSelectedItem()).getId());
        c.setJudgeId(((ComboItem) judgeCombo.getSelectedItem()).getId());
        c.setFilingDt(Validator.optionalDate(filingField.getText(), "Filing Date"));
        c.setCaseStatus((String) statusCombo.getSelectedItem());
        return c;
    }

    private static String editorText(JComboBox<String> box) {
        Object o = box.getEditor().getItem();
        return o == null ? "" : o.toString();
    }

    private static void selectById(JComboBox<ComboItem> box, Integer id) {
        if (id != null) {
            for (int i = 0; i < box.getItemCount(); i++) {
                Integer itemId = box.getItemAt(i).getId();
                if (itemId != null && itemId.equals(id)) {
                    box.setSelectedIndex(i);
                    return;
                }
            }
        }
        box.setSelectedIndex(0);   // "-- None --"
    }
}
