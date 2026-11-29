package main.ui;

import main.util.DbErrorHelper;
import main.util.Theme;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.SQLException;

/**
 * Base class of the Add / Edit forms.
 * A child class (1) calls addRow(...) for every field, (2) calls finishLayout(...),
 * and (3) implements save(). This class shows the warning / error dialogs and
 * closes the window only when save() succeeded.
 */
public abstract class BaseFormDialog extends JDialog {

    private final JPanel form = new JPanel(new GridBagLayout());
    private int nextRow = 0;
    private boolean saved = false;

    protected BaseFormDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 24, 10, 24));
    }

    /** True if the record was saved (the caller then refreshes its table). */
    public boolean isSaved() {
        return saved;
    }

    /**
     * Validate the input and run the INSERT / UPDATE.
     * Throw IllegalArgumentException for invalid input (shown as a warning).
     * Let SQLException escape for database errors (shown with the MySQL message).
     * Return true if saved, false if the dialog should stay open.
     */
    protected abstract boolean save() throws SQLException;

    protected void addRow(String labelText, Component field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = nextRow++;
        g.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BOLD);
        label.setForeground(Theme.NAVY);
        g.gridx = 0;
        g.weightx = 0;
        g.insets = new Insets(6, 4, 6, 12);
        form.add(label, g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 4, 6, 4);
        form.add(field, g);
    }

    /** Call this last in the child constructor, after all addRow(...) calls. */
    protected void finishLayout(String saveText) {
        JButton saveBtn = Theme.button(saveText, Theme.GREEN);
        JButton cancelBtn = Theme.button("Cancel", Theme.NAVY);
        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(Color.WHITE);
        buttons.setBorder(new EmptyBorder(0, 14, 10, 14));
        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveBtn);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void onSave() {
        try {
            if (save()) {
                saved = true;
                dispose();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Please correct the input",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DbErrorHelper.explain(ex), "Save failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}