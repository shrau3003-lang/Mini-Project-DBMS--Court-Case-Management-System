package main.ui;

import main.dao.CaseDAO;
import main.dao.LookupDAO;
import main.model.LegalCase;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * The Cases page: table + search + filters + Add / View / Edit / Delete / Refresh.
 * The table is always filled from MySQL. After a failed database call
 * the old table content stays unchanged.
 */
public class CasesPanel extends JPanel {

    private static final String[] COLUMNS =
            { "Case ID", "Title", "Type", "Case Dis.", "Court", "Judge", "Filing Date", "Status" };
    private static final int STATUS_COLUMN = 7;

    private final CaseDAO caseDao = new CaseDAO();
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

    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusFilter =
            new JComboBox<>(new String[] { "All Statuses", "Pending", "Completed" });
    private final JComboBox<String> typeFilter = new JComboBox<>(new String[] { "All Types" });
    private final JLabel infoLabel = new JLabel(" ");

    private boolean loadingFilters = false;   // stops filter events while we refill the dropdown

    public CasesPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.LIGHT_GRAY);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        add(buildTop(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        refreshAll();
    }

    // ------------------------------------------------------------ building the UI

    private JPanel buildTop() {
        JLabel title = new JLabel("Case Management");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        Theme.styleField(searchField);
        Theme.styleCombo(statusFilter);
        Theme.styleCombo(typeFilter);

        JButton searchBtn = Theme.button("Search", Theme.ROYAL);
        JButton clearBtn = Theme.button("Clear", Theme.NAVY);

        searchField.addActionListener(e -> loadTable());
        searchBtn.addActionListener(e -> loadTable());
        statusFilter.addActionListener(e -> { if (!loadingFilters) loadTable(); });
        typeFilter.addActionListener(e -> { if (!loadingFilters) loadTable(); });
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadingFilters = true;
            statusFilter.setSelectedIndex(0);
            typeFilter.setSelectedIndex(0);
            loadingFilters = false;
            loadTable();
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filters.setOpaque(false);
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);
        filters.add(label("Search (ID or Title):"));
        filters.add(searchField);
        filters.add(searchBtn);
        filters.add(label("Status:"));
        filters.add(statusFilter);
        filters.add(label("Type:"));
        filters.add(typeFilter);
        filters.add(clearBtn);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(8));
        top.add(filters);
        return top;
    }

    private JScrollPane buildTableArea() {
        Theme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(STATUS_COLUMN).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(0).setMaxWidth(90);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    viewCase();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return scroll;
    }

    private JPanel buildBottom() {
        JButton addBtn = Theme.button("Add Case", Theme.GREEN);
        JButton viewBtn = Theme.button("View Details", Theme.ROYAL);
        JButton editBtn = Theme.button("Edit", Theme.ROYAL);
        JButton deleteBtn = Theme.button("Delete", Theme.RED);
        JButton refreshBtn = Theme.button("Refresh", Theme.NAVY);

        addBtn.addActionListener(e -> addCase());
        viewBtn.addActionListener(e -> viewCase());
        editBtn.addActionListener(e -> editCase());
        deleteBtn.addActionListener(e -> deleteCase());
        refreshBtn.addActionListener(e -> refreshAll());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(addBtn);
        buttons.add(viewBtn);
        buttons.add(editBtn);
        buttons.add(deleteBtn);
        buttons.add(refreshBtn);

        infoLabel.setFont(Theme.FONT_BOLD);
        infoLabel.setForeground(Theme.TEXT);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(buttons, BorderLayout.WEST);
        bottom.add(infoLabel, BorderLayout.EAST);
        return bottom;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BOLD);
        l.setForeground(Theme.NAVY);
        return l;
    }

    // ------------------------------------------------------------ loading data from MySQL

    /** Re-reads the Type filter values AND the table from MySQL. */
    private void refreshAll() {
        reloadTypeFilter();
        loadTable();
    }

    private void reloadTypeFilter() {
        try {
            List<String> types = caseDao.getCaseTypes();
            Object previous = typeFilter.getSelectedItem();
            loadingFilters = true;
            try {
                typeFilter.removeAllItems();
                typeFilter.addItem("All Types");
                for (String t : types) {
                    typeFilter.addItem(t);
                }
                if (previous != null) {
                    typeFilter.setSelectedItem(previous);
                }
            } finally {
                loadingFilters = false;
            }
        } catch (SQLException ex) {
            showError("Could not load case types", ex);
        }
    }

    /** Reads the search box and filters, queries MySQL, then replaces the table rows. */
    private void loadTable() {
        String status = statusFilter.getSelectedIndex() <= 0 ? null : (String) statusFilter.getSelectedItem();
        String type = typeFilter.getSelectedIndex() <= 0 ? null : (String) typeFilter.getSelectedItem();

        try {
            List<LegalCase> rows = caseDao.search(searchField.getText(), status, type);

            // only touch the table after the query succeeded
            model.setRowCount(0);
            for (LegalCase c : rows) {
                model.addRow(new Object[] {
                        c.getCaseId(),
                        c.getCaseTitle(),
                        nz(c.getCaseType()),
                        nz(c.getCaseDis()),
                        nz(c.getCourtName()),
                        nz(c.getJudgeName()),
                        c.getFilingDt() == null ? "" : c.getFilingDt().toString(),
                        nz(c.getCaseStatus())
                });
            }
            infoLabel.setForeground(Theme.TEXT);
            infoLabel.setText(rows.size() + " case(s) shown");
        } catch (SQLException ex) {
            showError("Could not load cases", ex);
        }
    }

    // ------------------------------------------------------------ button actions

    private void addCase() {
        try {
            int nextId = caseDao.getNextId();
            CaseFormDialog dialog = new CaseFormDialog(owner(), null, nextId,
                    lookupDao.getCourts(), lookupDao.getJudges(), caseDao.getCaseTypes());
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refreshAll();
                showSuccess("Case added successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Add Case form", ex);
        }
    }

    private void editCase() {
        Integer id = getSelectedCaseId();
        if (id == null) {
            return;
        }
        try {
            LegalCase existing = caseDao.getById(id);
            if (existing == null) {
                notFound();
                return;
            }
            CaseFormDialog dialog = new CaseFormDialog(owner(), existing, existing.getCaseId(),
                    lookupDao.getCourts(), lookupDao.getJudges(), caseDao.getCaseTypes());
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refreshAll();
                showSuccess("Case " + id + " updated successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Edit Case form", ex);
        }
    }

    private void viewCase() {
        Integer id = getSelectedCaseId();
        if (id == null) {
            return;
        }
        try {
            LegalCase c = caseDao.getById(id);
            if (c == null) {
                notFound();
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Case ID      : ").append(c.getCaseId()).append("\n");
            sb.append("Title        : ").append(c.getCaseTitle()).append("\n");
            sb.append("Type         : ").append(nz(c.getCaseType())).append("\n");
            sb.append("Case Dis.    : ").append(nz(c.getCaseDis())).append("\n");
            sb.append("Court        : ").append(c.getCourtId() == null ? "-"
                    : c.getCourtId() + " - " + nz(c.getCourtName())).append("\n");
            sb.append("Judge        : ").append(c.getJudgeId() == null ? "-"
                    : c.getJudgeId() + " - " + nz(c.getJudgeName())).append("\n");
            sb.append("Filing Date  : ").append(c.getFilingDt() == null ? "-" : c.getFilingDt()).append("\n");
            sb.append("Status       : ").append(nz(c.getCaseStatus())).append("\n");

            List<String> clients = caseDao.getClientsOfCase(id);
            sb.append("\nClients (").append(clients.size()).append("):\n");
            if (clients.isEmpty()) {
                sb.append("  (none linked)\n");
            }
            for (String line : clients) {
                sb.append("  ").append(line).append("\n");
            }

            List<String> lawyers = caseDao.getLawyersOfCase(id);
            sb.append("\nLawyers (").append(lawyers.size()).append("):\n");
            if (lawyers.isEmpty()) {
                sb.append("  (none linked)\n");
            }
            for (String line : lawyers) {
                sb.append("  ").append(line).append("\n");
            }

            JTextArea area = new JTextArea(sb.toString(), 16, 52);
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            area.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Case Details", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showError("Could not load case details", ex);
        }
    }

    private void deleteCase() {
        Integer id = getSelectedCaseId();
        if (id == null) {
            return;
        }
        String title = String.valueOf(model.getValueAt(table.convertRowIndexToModel(table.getSelectedRow()), 1));

        try {
            int[] n = caseDao.getRelatedCounts(id);
            String message = "Delete case " + id + " (" + title + ")?\n\n"
                    + "This will also permanently delete its:\n"
                    + "   - " + n[0] + " hearing(s)\n"
                    + "   - " + n[1] + " judgement(s)\n"
                    + "   - " + n[2] + " client link(s)\n"
                    + "   - " + n[3] + " lawyer link(s)\n\n"
                    + "A copy of the case record itself is saved in deleted_cases by a database trigger.\n"
                    + "The hearings, judgements and links are NOT saved there.";

            int choice = JOptionPane.showConfirmDialog(this, message, "Confirm Delete",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            int deleted = caseDao.delete(id);
            if (deleted == 0) {
                notFound();
                return;
            }
            refreshAll();
            showSuccess("Case " + id + " deleted. It was saved in deleted_cases by the trigger.");
        } catch (SQLException ex) {
            showError("Delete failed", ex);
        }
    }

    // ------------------------------------------------------------ small helpers

    /** Returns the CaseId of the selected row, or null (after a warning) if nothing is selected. */
    private Integer getSelectedCaseId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a case in the table first.",
                    "No case selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (Integer) model.getValueAt(table.convertRowIndexToModel(viewRow), 0);
    }

    private void notFound() {
        JOptionPane.showMessageDialog(this,
                "This case no longer exists in the database. The list will be refreshed.",
                "Case not found", JOptionPane.WARNING_MESSAGE);
        refreshAll();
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

    /** Colors the Status column text: green = Completed, amber = Pending. */
    private static class StatusRenderer extends Theme.StripedRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
            c.setFont(Theme.FONT_BOLD);
            if (!isSelected) {
                if ("Completed".equals(value)) {
                    c.setForeground(Theme.GREEN);
                } else if ("Pending".equals(value)) {
                    c.setForeground(new Color(0xB4, 0x53, 0x09));
                }
            }
            return c;
        }
    }
}
