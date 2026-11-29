package main.ui;

import main.dao.DeletedCaseDAO;
import main.model.DeletedCase;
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
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Read-only page for the deleted_cases audit table: search, view details, refresh.
 * There are deliberately no Add / Edit / Delete buttons.
 */
public class DeletedCasePanel extends JPanel {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String[] COLUMNS = { "Case ID", "Case Title", "Case Type", "Description",
            "Court ID", "Judge ID", "Filing Date", "Status", "Deleted At" };

    private final DeletedCaseDAO dao = new DeletedCaseDAO();

    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return (column == 0 || column == 4 || column == 5) ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(20);
    private final JLabel infoLabel = new JLabel(" ");

    /** The archived rows currently shown, in the same order as the table model rows. */
    private List<DeletedCase> current = new ArrayList<>();

    public DeletedCasePanel() {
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
        JLabel title = new JLabel("Deleted Cases (read-only history)");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel searchText = new JLabel("Search (ID, title, type, status):");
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
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(4).setMaxWidth(80);
        table.getColumnModel().getColumn(5).setMaxWidth(80);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    viewDetails();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return scroll;
    }

    private JPanel buildBottom() {
        JButton viewBtn = Theme.button("View Details", Theme.ROYAL);
        JButton refreshBtn = Theme.button("Refresh", Theme.NAVY);

        viewBtn.addActionListener(e -> viewDetails());
        refreshBtn.addActionListener(e -> refresh());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(viewBtn);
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

    /** Re-reads the archive from MySQL using the text in the search box. */
    public void refresh() {
        try {
            List<DeletedCase> list = dao.search(searchField.getText());
            // only touch the table after the query succeeded
            current = list;
            model.setRowCount(0);
            for (DeletedCase d : list) {
                model.addRow(new Object[] {
                        d.getCaseId(),
                        nz(d.getCaseTitle()),
                        nz(d.getCaseType()),
                        nz(d.getCaseDis()),
                        d.getCourtId(),
                        d.getJudgeId(),
                        str(d.getFilingDt()),
                        nz(d.getCaseStatus()),
                        d.getDeletedAt() == null ? "" : d.getDeletedAt().format(STAMP)
                });
            }
            infoLabel.setForeground(Theme.TEXT);
            infoLabel.setText(list.size() + " archived record(s) shown");
        } catch (SQLException ex) {
            infoLabel.setForeground(Theme.RED);
            infoLabel.setText("Database error - see message");
            JOptionPane.showMessageDialog(this, DbErrorHelper.explain(ex),
                    "Could not load the deleted cases", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------ view details

    private void viewDetails() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an archived case in the table first.",
                    "No record selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow >= current.size()) {
            return;
        }
        DeletedCase d = current.get(modelRow);

        StringBuilder sb = new StringBuilder();
        sb.append("Case ID      : ").append(str(d.getCaseId())).append("\n");
        sb.append("Case Title   : ").append(nz(d.getCaseTitle())).append("\n");
        sb.append("Case Type    : ").append(nz(d.getCaseType())).append("\n");
        sb.append("Description  : ").append(nz(d.getCaseDis())).append("\n");
        sb.append("Court ID     : ").append(str(d.getCourtId())).append("\n");
        sb.append("Judge ID     : ").append(str(d.getJudgeId())).append("\n");
        sb.append("Filing Date  : ").append(str(d.getFilingDt())).append("\n");
        sb.append("Status       : ").append(nz(d.getCaseStatus())).append("\n");
        sb.append("Deleted At   : ").append(d.getDeletedAt() == null ? "" : d.getDeletedAt().format(STAMP)).append("\n");
        sb.append("\nThis is archived history. It cannot be edited or deleted here.\n");

        JTextArea area = new JTextArea(sb.toString(), 12, 48);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Deleted Case Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------ small helpers

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString();
    }
}