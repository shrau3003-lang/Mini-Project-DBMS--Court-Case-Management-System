package main;

import main.ui.CaseClientPanel;
import main.ui.CaseLawyerPanel;
import main.ui.CasesPanel;
import main.ui.ClientPanel;
import main.ui.CourtPanel;
import main.ui.DashboardPanel;                                 // NEW
import main.ui.DeletedCasePanel;
import main.ui.HearingPanel;
import main.ui.JudgePanel;
import main.ui.JudgementPanel;
import main.ui.LawyerPanel;
import main.ui.ListPanel;
import main.ui.ReportsPanel;
import main.util.Theme;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Dimension;

/** Launcher with one tab per page. The Dashboard is the first tab. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                System.out.println("Could not set look and feel, using default.");
            }

            JTabbedPane tabs = new JTabbedPane();
            tabs.setFont(Theme.FONT_BOLD);
            tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);

            // NEW: Dashboard first. Its quick buttons switch to the tab with the given title.
            tabs.addTab("Dashboard", new DashboardPanel(title -> {
                for (int i = 0; i < tabs.getTabCount(); i++) {
                    if (tabs.getTitleAt(i).equals(title)) {
                        tabs.setSelectedIndex(i);
                        return;
                    }
                }
            }));

            tabs.addTab("Cases", new CasesPanel());
            tabs.addTab("Courts", new CourtPanel());
            tabs.addTab("Judges", new JudgePanel());
            tabs.addTab("Clients", new ClientPanel());
            tabs.addTab("Lawyers", new LawyerPanel());
            tabs.addTab("Case-Client", new CaseClientPanel());
            tabs.addTab("Case-Lawyer", new CaseLawyerPanel());
            tabs.addTab("Hearings", new HearingPanel());
            tabs.addTab("Judgements", new JudgementPanel());
            tabs.addTab("Deleted Cases", new DeletedCasePanel());
            tabs.addTab("Reports", new ReportsPanel());

            // Re-read MySQL whenever the user opens a tab, so lists are never stale
            tabs.addChangeListener(e -> {
                Component page = tabs.getSelectedComponent();
                if (page instanceof ListPanel) {
                    ((ListPanel) page).refresh();
                } else if (page instanceof CasesPanel) {
                    // The Cases page is rebuilt so it shows changes made elsewhere,
                    // for example a case marked Completed by the judgement trigger.
                    tabs.setComponentAt(tabs.getSelectedIndex(), new CasesPanel());
                } else if (page instanceof CaseClientPanel) {
                    ((CaseClientPanel) page).refresh();
                } else if (page instanceof CaseLawyerPanel) {
                    ((CaseLawyerPanel) page).refresh();
                } else if (page instanceof HearingPanel) {
                    ((HearingPanel) page).refresh();
                } else if (page instanceof JudgementPanel) {
                    ((JudgementPanel) page).refresh();
                } else if (page instanceof DeletedCasePanel) {
                    ((DeletedCasePanel) page).refresh();
                } else if (page instanceof ReportsPanel) {
                    ((ReportsPanel) page).refresh();
                } else if (page instanceof DashboardPanel) {    // NEW
                    ((DashboardPanel) page).refresh();
                }
            });

            JFrame frame = new JFrame("Court Case Management System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(tabs);
            frame.setSize(1300, 700);
            frame.setMinimumSize(new Dimension(950, 560));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}