package main.ui;

import main.dao.CaseLawyerDAO;
import main.dao.LookupDAO;
import main.model.CaseLawyer;
import main.model.ComboItem;
import main.util.DbErrorHelper;
import main.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Case-Lawyer page: choose a case, see its lawyers with their dates,
 * assign a lawyer, edit the dates of a link, or remove a link.
 * Only the cases_lawyer table is changed.
 */
public class CaseLawyerPanel extends JPanel {

    private static final String[] COLUMNS =
            { "Lawyer ID", "Lawyer Name", "Role", "Contact No", "Starting Date", "End Date" };

    private final CaseLawyerDAO dao = new CaseLawyerDAO();
    private final LookupDAO lookupDao = new LookupDAO();

    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<ComboItem> caseCombo = new JComboBox<>();
    private final JLabel infoLabel = new JLabel(" ");

    /** The links currently shown, in the same order as the table model rows. */
    private List<CaseLawyer> current = new ArrayList<>();
    private boolean loadingCases = false;

    public CaseLawyerPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.LIGHT_GRAY);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        add(buildTop(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        refresh();
    }

    // ------------------------------------------------------------ building the UI

    private JPanel buildTop() {
        JLabel title = new JLabel("Case - Lawyer Association");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pick = new JLabel("Select case:");
        pick.setFont(Theme.FONT_BOLD);
        pick.setForeground(Theme.NAVY);

        Theme.styleCombo(caseCombo);
        caseCombo.setPreferredSize(new Dimension(520, 32));
        caseCombo.addActionListener(e -> {
            if (!loadingCases) {
                loadTable();
            }
        });

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(pick);
        row.add(caseCombo);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(8));
        top.add(row);
        return top;
    }

    private JScrollPane buildTableArea() {
        Theme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(90);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return scroll;
    }

    private JPanel buildBottom() {
        JButton assignBtn = Theme.button("Assign Lawyer", Theme.GREEN);
        JButton editBtn = Theme.button("Edit Dates", Theme.ROYAL);
        JButton removeBtn = Theme.button("Remove Link", Theme.RED);
        JButton refreshBtn = Theme.button("Refresh", Theme.NAVY);

        assignBtn.addActionListener(e -> assignLawyer());
        editBtn.addActionListener(e -> editDates());
        removeBtn.addActionListener(e -> removeLawyer());
        refreshBtn.addActionListener(e -> refresh());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(assignBtn);
        buttons.add(editBtn);
        buttons.add(removeBtn);
        buttons.add(refreshBtn);

        infoLabel.setFont(Theme.FONT_BOLD);
        infoLabel.setForeground(Theme.TEXT);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(buttons, BorderLayout.WEST);
        bottom.add(infoLabel, BorderLayout.EAST);
        return bottom;
    }

    // ------------------------------------------------------------ loading data from MySQL

    /** Re-reads the case list (keeping the selected case) and the lawyer table. */
    public void refresh() {
        reloadCases();
        loadTable();
    }

    private void reloadCases() {
        try {
            ComboItem previous = (ComboItem) caseCombo.getSelectedItem();
            List<ComboItem> cases = lookupDao.getCases();
            loadingCases = true;
            try {
                caseCombo.removeAllItems();
                for (ComboItem c : cases) {
                    caseCombo.addItem(c);
                }
                if (previous != null) {
                    for (int i = 0; i < caseCombo.getItemCount(); i++) {
                        Integer id = caseCombo.getItemAt(i).getId();
                        if (id != null && id.equals(previous.getId())) {
                            caseCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            } finally {
                loadingCases = false;
            }
        } catch (SQLException ex) {
            showError("Could not load the case list", ex);
        }
    }

    private void loadTable() {
        ComboItem selected = (ComboItem) caseCombo.getSelectedItem();
        if (selected == null) {
            current = new ArrayList<>();
            model.setRowCount(0);
            infoLabel.setForeground(Theme.TEXT);
            infoLabel.setText("No case available");
            return;
        }
        try {
            List<CaseLawyer> links = dao.getLawyersOfCase(selected.getId());
            current = links;
            model.setRowCount(0);
            for (CaseLawyer cl : links) {
                model.addRow(new Object[] {
                        cl.getLawyerId(),
                        cl.getLawyerName(),
                        nz(cl.getLawyerRole()),
                        cl.getLawyerContNo() == null ? "" : cl.getLawyerContNo().toString(),
                        cl.getStartingDt() == null ? "" : cl.getStartingDt().toString(),
                        cl.getEndDt() == null ? "" : cl.getEndDt().toString()
                });
            }
            infoLabel.setForeground(Theme.TEXT);
            infoLabel.setText(links.size() + " lawyer(s) linked to this case");
        } catch (SQLException ex) {
            showError("Could not load the lawyers of this case", ex);
        }
    }

    // ------------------------------------------------------------ button actions

    private void assignLawyer() {
        ComboItem selectedCase = (ComboItem) caseCombo.getSelectedItem();
        if (selectedCase == null) {
            JOptionPane.showMessageDialog(this, "Please select a case first.",
                    "No case selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            List<ComboItem> available = dao.getAvailableLawyers(selectedCase.getId());
            if (available.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "There is no lawyer left to assign. Every lawyer is already linked to this case,\n"
                        + "or no lawyer exists yet (add one on the Lawyers tab).",
                        "Nothing to assign", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            CaseLawyerFormDialog dialog = new CaseLawyerFormDialog(owner(), selectedCase.getId(),
                    selectedCase.getLabel(), null, available);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadTable();
                showSuccess("Lawyer assigned to case " + selectedCase.getId() + ".");
            }
        } catch (SQLException ex) {
            showError("Could not open the Assign Lawyer form", ex);
        }
    }

    private void editDates() {
        ComboItem selectedCase = (ComboItem) caseCombo.getSelectedItem();
        CaseLawyer link = getSelectedLink();
        if (selectedCase == null || link == null) {
            return;
        }
        CaseLawyerFormDialog dialog = new CaseLawyerFormDialog(owner(), selectedCase.getId(),
                selectedCase.getLabel(), link, new ArrayList<ComboItem>());
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadTable();
            showSuccess("Dates updated for lawyer " + link.getLawyerId() + ".");
        }
    }

    private void removeLawyer() {
        ComboItem selectedCase = (ComboItem) caseCombo.getSelectedItem();
        CaseLawyer link = getSelectedLink();
        if (selectedCase == null || link == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Remove lawyer " + link.getLawyerId() + " (" + link.getLawyerName() + ") from case "
                + selectedCase.getId() + "?\n\n"
                + "Only the link is removed. The lawyer and the case stay in the database.",
                "Confirm Remove", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.remove(selectedCase.getId(), link.getLawyerId()) == 0) {
                JOptionPane.showMessageDialog(this,
                        "This link no longer exists in the database. The list will be refreshed.",
                        "Link not found", JOptionPane.WARNING_MESSAGE);
            }
            loadTable();
            showSuccess("Lawyer " + link.getLawyerId() + " removed from case " + selectedCase.getId() + ".");
        } catch (SQLException ex) {
            showError("Remove failed", ex);
        }
    }

    // ------------------------------------------------------------ small helpers

    /** The link of the selected table row, or null (after a warning) if nothing is selected. */
    private CaseLawyer getSelectedLink() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a lawyer in the table first.",
                    "No lawyer selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow >= current.size()) {
            return null;
        }
        return current.get(modelRow);
    }

    private Window owner() {
        return SwingUtilities.getWindowAncestor(this);
    }

    private void showError(String title, SQLException ex) {
        infoLabel.setForeground(Theme.RED);
        infoLabel.setText("Database error - see message");
        JOptionPane.showMessageDialog(this, DbErrorHelper.explain(ex), title, JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        infoLabel.setForeground(Theme.GREEN);
        infoLabel.setText(message);
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}