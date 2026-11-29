package main.ui;

import main.dao.CaseClientDAO;
import main.dao.LookupDAO;
import main.model.Client;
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
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

/**
 * Case-Client page: choose a case, see its clients, assign a new client or remove a link.
 * Only the cases_client table is changed. Clients and cases themselves are never deleted here.
 */
public class CaseClientPanel extends JPanel {

    private static final String[] COLUMNS = { "Client ID", "Client Name", "Role", "Contact No", "Address" };

    private final CaseClientDAO dao = new CaseClientDAO();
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

    private boolean loadingCases = false;   // stops combo events while we refill the combo

    public CaseClientPanel() {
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
        JLabel title = new JLabel("Case - Client Association");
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
        JButton assignBtn = Theme.button("Assign Client", Theme.GREEN);
        JButton removeBtn = Theme.button("Remove Link", Theme.RED);
        JButton refreshBtn = Theme.button("Refresh", Theme.NAVY);

        assignBtn.addActionListener(e -> assignClient());
        removeBtn.addActionListener(e -> removeClient());
        refreshBtn.addActionListener(e -> refresh());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(assignBtn);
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

    /** Re-reads the case list (keeping the selected case) and the client table. */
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
            model.setRowCount(0);
            infoLabel.setForeground(Theme.TEXT);
            infoLabel.setText("No case available");
            return;
        }
        try {
            List<Client> clients = dao.getClientsOfCase(selected.getId());
            model.setRowCount(0);
            for (Client c : clients) {
                model.addRow(new Object[] {
                        c.getClientId(),
                        c.getClientName(),
                        nz(c.getRole()),
                        c.getContNo() == null ? "" : c.getContNo().toString(),
                        nz(c.getAddress())
                });
            }
            infoLabel.setForeground(Theme.TEXT);
            infoLabel.setText(clients.size() + " client(s) linked to this case");
        } catch (SQLException ex) {
            showError("Could not load the clients of this case", ex);
        }
    }

    // ------------------------------------------------------------ button actions

    private void assignClient() {
        ComboItem selectedCase = (ComboItem) caseCombo.getSelectedItem();
        if (selectedCase == null) {
            JOptionPane.showMessageDialog(this, "Please select a case first.",
                    "No case selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            List<ComboItem> available = dao.getAvailableClients(selectedCase.getId());
            if (available.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "There is no client left to assign. Every client is already linked to this case,\n"
                        + "or no client exists yet (add one on the Clients tab).",
                        "Nothing to assign", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Object choice = JOptionPane.showInputDialog(this,
                    "Choose the client to assign to case:\n" + selectedCase.getLabel(),
                    "Assign Client", JOptionPane.QUESTION_MESSAGE, null,
                    available.toArray(), available.get(0));
            if (choice == null) {
                return;   // Cancel
            }
            ComboItem client = (ComboItem) choice;
            dao.assign(selectedCase.getId(), client.getId());
            loadTable();
            showSuccess("Client " + client.getId() + " assigned to case " + selectedCase.getId() + ".");
        } catch (SQLException ex) {
            showError("Assign failed", ex);
        }
    }

    private void removeClient() {
        ComboItem selectedCase = (ComboItem) caseCombo.getSelectedItem();
        int viewRow = table.getSelectedRow();
        if (selectedCase == null || viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a client in the table first.",
                    "No client selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int clientId = (Integer) model.getValueAt(modelRow, 0);
        String clientName = String.valueOf(model.getValueAt(modelRow, 1));

        int choice = JOptionPane.showConfirmDialog(this,
                "Remove client " + clientId + " (" + clientName + ") from case " + selectedCase.getId() + "?\n\n"
                + "Only the link is removed. The client and the case stay in the database.",
                "Confirm Remove", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.remove(selectedCase.getId(), clientId) == 0) {
                JOptionPane.showMessageDialog(this,
                        "This link no longer exists in the database. The list will be refreshed.",
                        "Link not found", JOptionPane.WARNING_MESSAGE);
            }
            loadTable();
            showSuccess("Client " + clientId + " removed from case " + selectedCase.getId() + ".");
        } catch (SQLException ex) {
            showError("Remove failed", ex);
        }
    }

    // ------------------------------------------------------------ small helpers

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