package main.ui;

import main.dao.JudgementDAO;
import main.model.Judgement;
import main.util.DbErrorHelper;
import main.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
 * The Judgements page. Rows are identified by (JudgementId, CaseId), so this page keeps the list
 * of Judgement objects it shows (same order as the table model).
 */
public class JudgementPanel extends JPanel {

    private static final String[] COLUMNS = { "Judgement ID", "Case ID", "Case Title",
            "Judgement Date", "Decision", "Summary" };

    private final JudgementDAO dao = new JudgementDAO();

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
    private final JTextField searchField = new JTextField(18);
    private final JLabel infoLabel = new JLabel(" ");

    private List<Judgement> current = new ArrayList<>();

    public JudgementPanel() {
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
        JLabel title = new JLabel("Judgement Management");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel searchText = new JLabel("Search (Judgement ID or Case ID):");
        searchText.setFont(Theme.FONT_BOLD);
        searchText.setForeground(Theme.NAVY);

        Theme.styleField(searchField);
        JButton searchBtn = Theme.button("Search", Theme.ROYAL);
        JButton clearBtn = Theme.button("Clear", Theme.NAVY);

        searchField.addActionListener(e -> refresh());
        searchBtn.addActionListener(e -> refresh());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filters.setOpaque(false);
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);
        filters.add(searchText);
        filters.add(searchField);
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
        table.getColumnModel().getColumn(0).setMaxWidth(110);
        table.getColumnModel().getColumn(1).setMaxWidth(80);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    viewJudgement();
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

        addBtn.addActionListener(e -> addJudgement());
        viewBtn.addActionListener(e -> viewJudgement());
        editBtn.addActionListener(e -> editJudgement());
        deleteBtn.addActionListener(e -> deleteJudgement());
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

    /** Re-reads the table from MySQL using the text in the search box. */
    public void refresh() {
        try {
            List<Judgement> list = dao.search(searchField.getText());
            // only touch the table after the query succeeded
            current = list;
            model.setRowCount(0);
            for (Judgement j : list) {
                model.addRow(new Object[] {
                        j.getJudgementId(),
                        j.getCaseId(),
                        j.getCaseTitle(),
                        str(j.getJudgementDt()),
                        j.getDecision(),
                        nz(j.getJudgementSum())
                });
            }
            infoLabel.setForeground(Theme.TEXT);
            infoLabel.setText(list.size() + " record(s) shown");
        } catch (SQLException ex) {
            showError("Could not load the judgement list", ex);
        }
    }

    // ------------------------------------------------------------ button actions

    private void addJudgement() {
        try {
            JudgementFormDialog dialog = new JudgementFormDialog(owner(), null);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                // read back what the AfterJudgementInsert trigger did to the case
                String status = dao.getCaseStatus(dialog.getSavedCaseId());
                showSuccess("Judgement added. Case " + dialog.getSavedCaseId()
                        + " status is now: " + (status == null ? "-" : status) + " (set by MySQL trigger).");
            }
        } catch (SQLException ex) {
            showError("Could not complete Add Judgement", ex);
        }
    }

    private void editJudgement() {
        Judgement selected = getSelectedJudgement();
        if (selected == null) {
            return;
        }
        try {
            Judgement fresh = dao.getById(selected.getJudgementId(), selected.getCaseId());
            if (fresh == null) {
                notFound();
                return;
            }
            JudgementFormDialog dialog = new JudgementFormDialog(owner(), fresh);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refresh();
                showSuccess("Judgement " + fresh.getJudgementId() + " of case " + fresh.getCaseId()
                        + " updated successfully.");
            }
        } catch (SQLException ex) {
            showError("Could not open the Edit Judgement form", ex);
        }
    }

    private void viewJudgement() {
        Judgement selected = getSelectedJudgement();
        if (selected == null) {
            return;
        }
        try {
            Judgement j = dao.getById(selected.getJudgementId(), selected.getCaseId());
            if (j == null) {
                notFound();
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Judgement ID   : ").append(j.getJudgementId()).append("\n");
            sb.append("Case           : ").append(j.getCaseId()).append(" - ").append(j.getCaseTitle()).append("\n");
            sb.append("Case status    : ").append(nz(dao.getCaseStatus(j.getCaseId()))).append("\n");
            sb.append("Judgement Date : ").append(str(j.getJudgementDt())).append("\n");
            sb.append("\nDecision:\n").append(j.getDecision()).append("\n");
            sb.append("\nSummary:\n").append(nz(j.getJudgementSum())).append("\n");

            JTextArea area = new JTextArea(sb.toString(), 12, 48);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            area.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Judgement Details",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showError("Could not load judgement details", ex);
        }
    }

    private void deleteJudgement() {
        Judgement selected = getSelectedJudgement();
        if (selected == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete judgement " + selected.getJudgementId() + " of case " + selected.getCaseId()
                + " (" + selected.getCaseTitle() + ")?\n\n"
                + "Note: the case status is NOT changed back by this. If the case was marked\n"
                + "Completed by this judgement, change its status on the Cases page if needed.\n\n"
                + "This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(selected.getJudgementId(), selected.getCaseId()) == 0) {
                notFound();
                return;
            }
            refresh();
            showSuccess("Judgement " + selected.getJudgementId() + " of case " + selected.getCaseId() + " deleted.");
        } catch (SQLException ex) {
            showError("Delete failed", ex);
        }
    }

    // ------------------------------------------------------------ small helpers

    /** The judgement of the selected row, or null (after a warning) if nothing is selected. */
    private Judgement getSelectedJudgement() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a judgement in the table first.",
                    "No judgement selected", JOptionPane.WARNING_MESSAGE);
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
                "This judgement no longer exists in the database. The list will be refreshed.",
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