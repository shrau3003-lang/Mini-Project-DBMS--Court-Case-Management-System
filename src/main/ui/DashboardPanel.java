package main.ui;

import main.dao.DashboardDAO;
import main.dao.ReportDAO;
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
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

/**
 * Home page: live summary cards, quick navigation buttons, recent cases and Exit.
 * All numbers and rows come from MySQL. If a query fails, the old values stay on screen.
 */
public class DashboardPanel extends JPanel {

    private static final int RECENT_LIMIT = 10;

    private static final String[] CARD_TITLES =
            { "Total Cases", "Pending Cases", "Completed Cases", "Total Hearings" };

    /** Tab titles exactly as written in Main.java. A title that does not exist is ignored. */
    private static final String[] QUICK_TABS =
            { "Cases", "Hearings", "Judgements", "Clients", "Lawyers", "Reports" };

    private static final String[] COLUMNS =
            { "Case ID", "Title", "Type", "Court", "Judge", "Filing Date", "Status" };
    private static final int STATUS_COLUMN = 6;

    private final ReportDAO reportDao = new ReportDAO();
    private final DashboardDAO dashboardDao = new DashboardDAO();
    private final Consumer<String> navigator;

    private final JLabel[] cardValues = new JLabel[CARD_TITLES.length];
    private final JLabel infoLabel = new JLabel(" ");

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

    /** @param navigator called with a tab title; Main.java switches to that tab */
    public DashboardPanel(Consumer<String> navigator) {
        this.navigator = navigator;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.LIGHT_GRAY);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        add(buildTop(), BorderLayout.NORTH);
        add(buildRecentArea(), BorderLayout.CENTER);
        infoLabel.setFont(Theme.FONT_BOLD);
        add(infoLabel, BorderLayout.SOUTH);

        refresh();
    }

    // ------------------------------------------------------------ building the UI

    private JPanel buildTop() {
        JPanel header = buildHeader();
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cards = new JPanel(new GridLayout(1, CARD_TITLES.length, 12, 0));
        cards.setOpaque(false);
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        Color[] colors = { Theme.NAVY, Theme.ROYAL, Theme.GREEN, Theme.ROYAL };
        for (int i = 0; i < CARD_TITLES.length; i++) {
            cardValues[i] = new JLabel("-");
            cards.add(makeCard(CARD_TITLES[i], cardValues[i], colors[i]));
        }

        JLabel navLabel = new JLabel("Quick navigation:");
        navLabel.setFont(Theme.FONT_BOLD);
        navLabel.setForeground(Theme.NAVY);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        nav.setOpaque(false);
        nav.setAlignmentX(Component.LEFT_ALIGNMENT);
        nav.add(navLabel);
        for (String tabTitle : QUICK_TABS) {
            JButton b = Theme.button(tabTitle, Theme.ROYAL);
            b.addActionListener(e -> navigator.accept(tabTitle));
            nav.add(b);
        }
        JButton refreshBtn = Theme.button("Refresh", Theme.NAVY);
        refreshBtn.addActionListener(e -> refresh());
        nav.add(refreshBtn);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(header);
        top.add(Box.createVerticalStrut(12));
        top.add(cards);
        top.add(Box.createVerticalStrut(8));
        top.add(nav);
        return top;
    }

    private JPanel buildHeader() {
        JLabel logo = new JLabel("CCMS");
        logo.setFont(Theme.FONT_TITLE);
        logo.setForeground(Color.WHITE);
        logo.setOpaque(true);
        logo.setBackground(Theme.ROYAL);
        logo.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel title = new JLabel("Court Case Management System");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Dashboard - live data from MySQL (dbms_miniproject)");
        subtitle.setFont(Theme.FONT_BASE);
        subtitle.setForeground(new Color(0xC7, 0xD2, 0xE8));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(subtitle);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.setOpaque(false);
        left.add(logo);
        left.add(text);

        JButton exitBtn = Theme.button("Exit", Theme.RED);
        exitBtn.addActionListener(e -> exitApplication());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        right.setOpaque(false);
        right.add(exitBtn);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.NAVY);
        header.setBorder(new EmptyBorder(10, 14, 10, 14));
        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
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

    private JPanel buildRecentArea() {
        JLabel heading = new JLabel("Recent Cases (latest " + RECENT_LIMIT + " by filing date)");
        heading.setFont(Theme.FONT_BOLD);
        heading.setForeground(Theme.NAVY);

        Theme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(STATUS_COLUMN).setCellRenderer(new StatusRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel area = new JPanel(new BorderLayout(0, 6));
        area.setOpaque(false);
        area.add(heading, BorderLayout.NORTH);
        area.add(scroll, BorderLayout.CENTER);
        return area;
    }

    // ------------------------------------------------------------ loading data from MySQL

    /** Called when the page is built, when its tab is opened, and by the Refresh button. */
    public void refresh() {
        try {
            // read everything first; touch the screen only if both queries succeeded
            int[] counts = reportDao.getSummaryCounts();   // {total, pending, completed, hearings, judgements}
            List<Object[]> rows = dashboardDao.getRecentCases(RECENT_LIMIT);

            for (int i = 0; i < cardValues.length; i++) {
                cardValues[i].setText(String.valueOf(counts[i]));
            }
            model.setRowCount(0);
            for (Object[] row : rows) {
                model.addRow(row);
            }

            if (rows.isEmpty()) {
                infoLabel.setForeground(Theme.TEXT);
                infoLabel.setText("There are no cases in the database yet.");
            } else {
                infoLabel.setForeground(Theme.GREEN);
                infoLabel.setText("Showing " + rows.size() + " most recent case(s).");
            }
        } catch (SQLException ex) {
            infoLabel.setForeground(Theme.RED);
            infoLabel.setText("Database error - see message");
            JOptionPane.showMessageDialog(this, DbErrorHelper.explain(ex),
                    "Could not load the dashboard", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exitApplication() {
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to exit the application?",
                "Exit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /** Colors the Status column: green = Completed, amber = Pending. */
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