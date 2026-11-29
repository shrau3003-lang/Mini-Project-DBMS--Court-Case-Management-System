package main.ui;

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
import java.util.List;

/**
 * Base class of the Court / Judge / Client / Lawyer pages:
 * title, search box, table, and the Add / View / Edit / Delete / Refresh buttons.
 *
 * A child class supplies the rows (fetchRows) and what each button does.
 * IMPORTANT: the child constructor must call refresh() itself, as its LAST line.
 * (It cannot be done here because the child's DAO field does not exist yet while
 * this constructor is running.)
 */
public abstract class ListPanel extends JPanel {

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField searchField = new JTextField(22);
    private final JLabel infoLabel = new JLabel(" ");
    private final String entityName;

    /**
     * @param pageTitle   big title, e.g. "Court Management"
     * @param entityName  lower-case word used in messages, e.g. "court"
     * @param columns     table column names; column 0 MUST be the integer ID
     * @param searchLabel text in front of the search box
     */
    protected ListPanel(String pageTitle, String entityName, String[] columns, String searchLabel) {
        this.entityName = entityName;

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Integer.class : String.class;
            }
        };
        table = new JTable(model);

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.LIGHT_GRAY);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        add(buildTop(pageTitle, searchLabel), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);
    }

    // ------------------------------------------------------------ what a child class must provide

    /** Rows for the table. Column 0 must be an Integer ID, the others Strings ("" for NULL). */
    protected abstract List<Object[]> fetchRows(String keyword) throws SQLException;

    protected abstract void addRecord();

    protected abstract void editRecord(int id);

    protected abstract void viewRecord(int id);

    protected abstract void deleteRecord(int id);

    // ------------------------------------------------------------ building the UI

    private JPanel buildTop(String pageTitle, String searchLabel) {
        JLabel title = new JLabel(pageTitle);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        Theme.styleField(searchField);
        JButton searchBtn = Theme.button("Search", Theme.ROYAL);
        JButton clearBtn = Theme.button("Clear", Theme.NAVY);

        searchField.addActionListener(e -> refresh());
        searchBtn.addActionListener(e -> refresh());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });

        JLabel searchText = new JLabel(searchLabel);
        searchText.setFont(Theme.FONT_BOLD);
        searchText.setForeground(Theme.NAVY);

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
        table.getColumnModel().getColumn(0).setMaxWidth(90);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    Integer id = getSelectedId();
                    if (id != null) {
                        viewRecord(id);
                    }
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

        addBtn.addActionListener(e -> addRecord());
        viewBtn.addActionListener(e -> {
            Integer id = getSelectedId();
            if (id != null) {
                viewRecord(id);
            }
        });
        editBtn.addActionListener(e -> {
            Integer id = getSelectedId();
            if (id != null) {
                editRecord(id);
            }
        });
        deleteBtn.addActionListener(e -> {
            Integer id = getSelectedId();
            if (id != null) {
                deleteRecord(id);
            }
        });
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

    // ------------------------------------------------------------ loading data

    /** Re-reads the table from MySQL using the text in the search box. */
    public void refresh() {
        try {
            List<Object[]> rows = fetchRows(searchField.getText());
            // only touch the table after the query succeeded
            model.setRowCount(0);
            for (Object[] row : rows) {
                model.addRow(row);
            }
            infoLabel.setForeground(Theme.TEXT);
            infoLabel.setText(rows.size() + " record(s) shown");
        } catch (SQLException ex) {
            showError("Could not load the " + entityName + " list", ex);
        }
    }

    // ------------------------------------------------------------ helpers for child classes

    /** ID of the selected row, or null (after a warning) if nothing is selected. */
    protected Integer getSelectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a " + entityName + " in the table first.",
                    "No " + entityName + " selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (Integer) model.getValueAt(table.convertRowIndexToModel(viewRow), 0);
    }

    /** Text of one column of the selected row (for messages like "Delete court 3 (Name)?"). */
    protected String getSelectedValue(int column) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return "";
        }
        return String.valueOf(model.getValueAt(table.convertRowIndexToModel(viewRow), column));
    }

    protected void notFound() {
        JOptionPane.showMessageDialog(this,
                "This " + entityName + " no longer exists in the database. The list will be refreshed.",
                "Not found", JOptionPane.WARNING_MESSAGE);
        refresh();
    }

    protected void showDetails(String title, String text) {
        JTextArea area = new JTextArea(text, 14, 48);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.INFORMATION_MESSAGE);
    }

    protected Window owner() {
        return SwingUtilities.getWindowAncestor(this);
    }

    protected void showError(String title, SQLException ex) {
        infoLabel.setForeground(Theme.RED);
        infoLabel.setText("Database error - see message");
        JOptionPane.showMessageDialog(this, DbErrorHelper.explain(ex), title, JOptionPane.ERROR_MESSAGE);
    }

    protected void showSuccess(String message) {
        infoLabel.setForeground(Theme.GREEN);
        infoLabel.setText(message);
    }

    /** null -> "" (for table cells). */
    protected static String nz(String s) {
        return s == null ? "" : s;
    }

    /** Any object (Long, LocalDate, ...) -> text, null -> "". */
    protected static String str(Object o) {
        return o == null ? "" : o.toString();
    }
}