package main.ui;

import main.dao.LookupDAO;
import main.dao.ReportDAO;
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
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

/**
 * Reports page: summary cards (live counts) + a report picker + a result table.
 * Everything is read from MySQL. If a query fails, the old table stays and the error is shown.
 */
public class ReportsPanel extends JPanel {

    private static final String[] REPORTS = {
        "Cases by status",                                   // 0
        "Pending cases",                                     // 1
        "Completed cases",                                   // 2
        "Cases by court",                                    // 3
        "Cases by judge",                                    // 4
        "Hearings summary (by status)",                      // 5
        "Hearings for a selected case",                      // 6
        "Lawyer-wise cases",                                 // 7
        "Client-wise cases",                                 // 8
        "Judgement details",                                 // 9
        "Hearings per case (TotalHearings function)",        // 10
        "Pending case age (PendingCaseAge function)",        // 11
        "Case details (GetCaseDetails procedure)",           // 12
        "Client case report (GetClientCaseReport procedure)" // 13
    };
    private static final int HEARINGS_FOR_CASE = 6;
    private static final int HEARINGS_PER_CASE = 10;
    private static final int PENDING_AGE = 11;
    private static final int CASE_DETAILS = 12;
    private static final int CLIENT_REPORT = 13;

    private static final String[] CARD_TITLES =
            { "Total Cases", "Pending Cases", "Completed Cases", "Total Hearings", "Total Judgements" };

    private final ReportDAO reportDao = new ReportDAO();
    private final LookupDAO lookupDao = new LookupDAO();

    private final JLabel[] cardValues = new JLabel[CARD_TITLES.length];
    private final JComboBox<String> reportCombo = new JComboBox<>(REPORTS);
    private final JComboBox<ComboItem> caseCombo = new JComboBox<>();
    private final JComboBox<ComboItem> clientCombo = new JComboBox<>();
    private final JLabel caseLabel = new JLabel("Case:");
    private final JLabel clientLabel = new JLabel("Client:");
    private final JLabel infoLabel = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private boolean loadingLists = false;   // stops events while the dropdowns are refilled

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.LIGHT_GRAY);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        add(buildTop(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(infoLabel, BorderLayout.SOUTH);
        infoLabel.setFont(Theme.FONT_BOLD);

        refresh();
    }

    // ------------------------------------------------------------ building the UI

    private JPanel buildTop() {
        JLabel title = new JLabel("Reports");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // summary cards
        JPanel cards = new JPanel(new GridLayout(1, CARD_TITLES.length, 12, 0));
        cards.setOpaque(false);
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        Color[] colors = { Theme.NAVY, Theme.ROYAL, Theme.GREEN, Theme.ROYAL, Theme.NAVY };
        for (int i = 0; i < CARD_TITLES.length; i++) {
            cardValues[i] = new JLabel("-");
            cards.add(makeCard(CARD_TITLES[i], cardValues[i], colors[i]));
        }

        // report picker
        Theme.styleCombo(reportCombo);
        Theme.styleCombo(caseCombo);
        Theme.styleCombo(clientCombo);
        caseLabel.setFont(Theme.FONT_BOLD);
        caseLabel.setForeground(Theme.NAVY);
        clientLabel.setFont(Theme.FONT_BOLD);
        clientLabel.setForeground(Theme.NAVY);
        JLabel reportLabel = new JLabel("Report:");
        reportLabel.setFont(Theme.FONT_BOLD);
        reportLabel.setForeground(Theme.NAVY);

        JButton runBtn = Theme.button("Run Report", Theme.GREEN);
        JButton refreshBtn = Theme.button("Refresh", Theme.NAVY);

        reportCombo.addActionListener(e -> {
            updateParameterControls();
            loadReport();
        });
        caseCombo.addActionListener(e -> {
            if (!loadingLists) {
                loadReport();
            }
        });
        clientCombo.addActionListener(e -> {
            if (!loadingLists) {
                loadReport();
            }
        });
        runBtn.addActionListener(e -> loadReport());
        refreshBtn.addActionListener(e -> refresh());

        JPanel picker = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        picker.setOpaque(false);
        picker.setAlignmentX(Component.LEFT_ALIGNMENT);
        picker.add(reportLabel);
        picker.add(reportCombo);
        picker.add(caseLabel);
        picker.add(caseCombo);
        picker.add(clientLabel);
        picker.add(clientCombo);
        picker.add(runBtn);
        picker.add(refreshBtn);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(10));
        top.add(cards);
        top.add(Box.createVerticalStrut(8));
        top.add(picker);

        updateParameterControls();
        return top;
    }

    private JPanel makeCard(String title, JLabel valueLabel, Color color) {
        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_BOLD);
        t.setForeground(Color.WHITE);

        valueLabel.setFont(Theme.FONT_TITLE);
        valueLabel.setForeground(Color.WHITE);

        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(color);
        card.setBorder(new EmptyBorder(12, 16, 12, 16));
        card.add(t, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JScrollPane buildTableArea() {
        Theme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return scroll;
    }

    // ------------------------------------------------------------ loading data from MySQL

    /** Called by Main when the tab is opened and by the Refresh button. */
    public void refresh() {
        loadLists();
        loadCards();
        loadReport();
    }

    private void loadCards() {
        try {
            int[] counts = reportDao.getSummaryCounts();
            for (int i = 0; i < counts.length; i++) {
                cardValues[i].setText(String.valueOf(counts[i]));
            }
        } catch (SQLException ex) {
            for (JLabel l : cardValues) {
                l.setText("?");
            }
            showError("Could not load summary counts", ex);
        }
    }

    /** Refills the Case and Client dropdowns from MySQL and keeps the previous selection if it still exists. */
    private void loadLists() {
        try {
            List<ComboItem> cases = lookupDao.getCases();
            List<ComboItem> clients = lookupDao.getClients();
            loadingLists = true;
            try {
                refill(caseCombo, cases);
                refill(clientCombo, clients);
            } finally {
                loadingLists = false;
            }
        } catch (SQLException ex) {
            showError("Could not load the case/client lists", ex);
        }
    }

    private void refill(JComboBox<ComboItem> box, List<ComboItem> items) {
        Object previous = box.getSelectedItem();
        Integer previousId = previous instanceof ComboItem ? ((ComboItem) previous).getId() : null;
        box.removeAllItems();
        for (ComboItem item : items) {
            box.addItem(item);
            if (previousId != null && previousId.equals(item.getId())) {
                box.setSelectedItem(item);
            }
        }
    }

    private void updateParameterControls() {
        int choice = reportCombo.getSelectedIndex();
        boolean needsCase = choice == HEARINGS_FOR_CASE || choice == CASE_DETAILS;
        boolean needsClient = choice == CLIENT_REPORT;
        caseLabel.setVisible(needsCase);
        caseCombo.setVisible(needsCase);
        clientLabel.setVisible(needsClient);
        clientCombo.setVisible(needsClient);
    }

    /** Runs the selected report and replaces the table rows only if the query succeeded. */
    private void loadReport() {
        int choice = reportCombo.getSelectedIndex();
        try {
            ReportDAO.Result result;
            switch (choice) {
                case 0: result = reportDao.casesByStatus(); break;
                case 1: result = reportDao.pendingCases(); break;
                case 2: result = reportDao.completedCases(); break;
                case 3: result = reportDao.casesByCourt(); break;
                case 4: result = reportDao.casesByJudge(); break;
                case 5: result = reportDao.hearingsByStatus(); break;
                case HEARINGS_FOR_CASE:
                case CASE_DETAILS: {
                    Integer caseId = selectedId(caseCombo);
                    if (caseId == null) {
                        clearTable("There are no cases in the database to choose from.");
                        return;
                    }
                    result = choice == HEARINGS_FOR_CASE
                            ? reportDao.hearingsForCase(caseId)
                            : reportDao.caseDetails(caseId);
                    break;
                }
                case 7: result = reportDao.lawyerWiseCases(); break;
                case 8: result = reportDao.clientWiseCases(); break;
                case 9: result = reportDao.judgementDetails(); break;
                case HEARINGS_PER_CASE: result = reportDao.hearingsPerCase(); break;
                case PENDING_AGE: result = reportDao.pendingCaseAges(); break;
                case CLIENT_REPORT: {
                    Integer clientId = selectedId(clientCombo);
                    if (clientId == null) {
                        clearTable("There are no clients in the database to choose from.");
                        return;
                    }
                    result = reportDao.clientCaseReport(clientId);
                    break;
                }
                default: result = reportDao.judgementDetails(); break;
            }

            model.setDataVector(result.rows.toArray(new Object[0][]), result.columns);

            if (result.rows.isEmpty()) {
                String hint = (choice == CASE_DETAILS || choice == CLIENT_REPORT)
                        ? " This procedure uses inner joins, so it returns nothing when the case or client "
                          + "has no court, judge, lawyer or case link."
                        : "";
                showInfo("No records found for \"" + REPORTS[choice] + "\"." + hint, Theme.TEXT);
            } else {
                showInfo(REPORTS[choice] + ": " + result.rows.size() + " row(s)", Theme.GREEN);
            }
        } catch (SQLException ex) {
            showError("Could not run the report", ex);
        }
    }

    private Integer selectedId(JComboBox<ComboItem> box) {
        Object selected = box.getSelectedItem();
        return selected instanceof ComboItem ? ((ComboItem) selected).getId() : null;
    }

    private void clearTable(String message) {
        model.setDataVector(new Object[0][0], new Object[0]);
        showInfo(message, Theme.TEXT);
    }

    // ------------------------------------------------------------ messages

    private void showInfo(String message, Color color) {
        infoLabel.setForeground(color);
        infoLabel.setText(message);
    }

    private void showError(String title, SQLException ex) {
        infoLabel.setForeground(Theme.RED);
        infoLabel.setText("Database error - see message");
        JOptionPane.showMessageDialog(this, DbErrorHelper.explain(ex), title, JOptionPane.ERROR_MESSAGE);
    }
}