package main.ui;

import main.dao.HearingDAO;
import main.model.Hearing;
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
import javax.swing.ListSelectionModel;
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
import java.util.ArrayList;
import java.util.List;

/**
 * The Hearings page. Rows are identified by (HearingId, CaseId), so this page keeps the list of
 * Hearing objects it shows (same order as the table model) instead of using ListPanel.
 */
public class HearingPanel extends JPanel {

    private static final String ALL = "All statuses";
    private static final String[] COLUMNS = { "Hearing ID", "Case ID", "Case Title", "Hearing Date",
            "Time", "Court Room", "Status", "Next Date", "Proceeding" };

    private final HearingDAO dao = new HearingDAO();

    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column <= 1 ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JLabel infoLabel = new JLabel(" ");

    private List<Hearing> current = new ArrayList<>();

    public HearingPanel() {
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
        JLabel title = new JLabel("Hearing Management");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel searchText = new JLabel("Search (Hearing ID or Case ID):");
        searchText.setFont(Theme.FONT_BOLD);
        searchText.setForeground(Theme.NAVY);

        JLabel statusText = new JLabel("Status:");
        statusText.setFont(Theme.FONT_BOLD);
        statusText.setForeground(Theme.NAVY);

        Theme.styleField(searchField);
        Theme.styleCombo(statusFilter);
        statusFilter.addItem(ALL);
        for (String s : HearingDAO.STATUSES) {
            statusFilter.addItem(s);
        }

        JButton searchBtn = Theme.button("Search", Theme.ROYAL);
        JButton clearBtn = Theme.button("Clear", Theme.NAVY);

        searchField.addActionListener(e -> refresh());
        searchBtn.addActionListener(e -> refresh());
        statusFilter.addActionListener(e -> refresh());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilter.setSelectedIndex(0);   // fires refresh through the listener
            refresh();
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filters.setOpaque(false);
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);
        filters.add(searchText);
        filters.add(searchField);
        filters.add(statusText);
        filters.add(statusFilter);
        filters.add(searchBtn);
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
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(1).setMaxWidth(80);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    viewHearing();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return scroll;
    }

    private JPanel buildBottom() {
        JButton addBtn = Theme.button("Add", Theme.GREEN);
        JButton viewBtn = Theme.button("View Details", Theme.ROYAL);
        JButton editBtn = Theme.button("Edit", Theme.ROYAL);
        JButton deleteBtn = Theme.button("Delete", Theme.RED);
        JButton refreshBtn = Theme.button("Refresh", Theme.NAVY);

        addBtn.addActionListener(e -> addHearing());
        viewBtn.addActionListener(e -> viewHearing());
        editBtn.addActionListener(e -> editHearing());
        deleteBtn.addActionListener(e -> deleteHearing());
        refreshBtn.addActionListener(e -> refresh());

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

    // ------------------------------------------------------------ loading data from MySQL

    /** Re-reads the table from MySQL using the search text and the status filter. */
    public void refresh() {
        String status = (String) statusFilter.getSelectedItem();
        if (status == null || ALL.equals(status)) {
            status = null;
        }
        try {
            List<Hearing> list = dao.search(searchField.getText(), status);
            // only touch the table after the query succeeded
            current = list;
            model.setRowCount(0);
            for (Hearing h : list) {
                model.addRow(new Object[] {
                        h.getHearingId(),
                        h.getCaseId(),
                        h.getCaseTitle(),
                        str(h.getHearingDt()),
                        str(h.getHearingTime()),
                        nz(h.getCourtRoom()),
                        nz(h.getHearingStatus()),
                        str(h.getNextDt()),
                        nz(h.getProceeding())
                });
            }
            infoLabel.setForeground(Theme.TEXT);
            infoLabel.setText(list.size() + " record(s) shown");
        } catch (SQLException ex) {
            showError("Could not load the hearing list", ex);
        }
    }

    // ------------------------------------------------------------ button actions

    private void addHearing() {
        try {
            HearingFormDialog dialog = new HearingFormDialog(owner(), null);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Hearing added successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Add Hearing form", ex);
        }
    }

    private void editHearing() {
        Hearing selected = getSelectedHearing();
        if (selected == null) {
            return;
        }
        try {
            Hearing fresh = dao.getById(selected.getHearingId(), selected.getCaseId());
            if (fresh == null) {
                notFound();
                return;
            }
            HearingFormDialog dialog = new HearingFormDialog(owner(), fresh);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Hearing " + fresh.getHearingId() + " of case " + fresh.getCaseId()
                        + " updated successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Edit Hearing form", ex);
        }
    }

    private void viewHearing() {
        Hearing selected = getSelectedHearing();
        if (selected == null) {
            return;
        }
        try {
            Hearing h = dao.getById(selected.getHearingId(), selected.getCaseId());
            if (h == null) {
                notFound();
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Hearing ID    : ").append(h.getHearingId()).append("\n");
            sb.append("Case          : ").append(h.getCaseId()).append(" - ").append(h.getCaseTitle()).append("\n");
            sb.append("Hearing Date  : ").append(str(h.getHearingDt())).append("\n");
            sb.append("Hearing Time  : ").append(str(h.getHearingTime())).append("\n");
            sb.append("Court Room    : ").append(nz(h.getCourtRoom())).append("\n");
            sb.append("Status        : ").append(nz(h.getHearingStatus())).append("\n");
            sb.append("Next Date     : ").append(str(h.getNextDt())).append("\n");
            sb.append("\nProceeding:\n").append(nz(h.getProceeding())).append("\n");

            JTextArea area = new JTextArea(sb.toString(), 12, 48);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            area.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Hearing Details",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showError("Could not load hearing details", ex);
        }
    }

    private void deleteHearing() {
        Hearing selected = getSelectedHearing();
        if (selected == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete hearing " + selected.getHearingId() + " of case " + selected.getCaseId()
                + " (" + selected.getCaseTitle() + ")?\nThis cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(selected.getHearingId(), selected.getCaseId()) == 0) {
                notFound();
                return;
            }
            refresh();
            showSuccess("Hearing " + selected.getHearingId() + " of case " + selected.getCaseId() + " deleted.");
        } catch (SQLException ex) {
            showError("Delete failed", ex);
        }
    }

    // ------------------------------------------------------------ small helpers

    /** The hearing of the selected row, or null (after a warning) if nothing is selected. */
    private Hearing getSelectedHearing() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a hearing in the table first.",
                    "No hearing selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow >= current.size()) {
            return null;
        }
        return current.get(modelRow);
    }

    private void notFound() {
        JOptionPane.showMessageDialog(this,
                "This hearing no longer exists in the database. The list will be refreshed.",
                "Not found", JOptionPane.WARNING_MESSAGE);
        refresh();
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

    private static String str(Object o) {
        return o == null ? "" : o.toString();
    }
}