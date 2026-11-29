package main.util;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/** Colors, fonts and small styling helpers shared by every page. */
public class Theme {

    private Theme() { }

    // Colors
    public static final Color NAVY       = new Color(0x0B, 0x1F, 0x3A);
    public static final Color ROYAL      = new Color(0x41, 0x69, 0xE1);
    public static final Color LIGHT_GRAY = new Color(0xF3, 0xF4, 0xF6);
    public static final Color ROW_ALT    = new Color(0xEE, 0xF2, 0xFB);
    public static final Color BORDER     = new Color(0xD1, 0xD5, 0xDB);
    public static final Color TEXT       = new Color(0x1F, 0x29, 0x37);
    public static final Color GREEN      = new Color(0x2E, 0x9E, 0x5B);
    public static final Color RED        = new Color(0xC0, 0x39, 0x2B);

    // Fonts
    public static final Font FONT_BASE  = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_BOLD  = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 24);

    /** A flat, colored button. */
    public static JButton button(String text, Color background) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setBackground(background);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void styleField(JTextField f) {
        f.setFont(FONT_BASE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(5, 8, 5, 8)));
    }

    public static void styleCombo(JComboBox<?> c) {
        c.setFont(FONT_BASE);
        c.setBackground(Color.WHITE);
    }

    /** Navy header, striped rows, royal-blue selection. */
    public static void styleTable(JTable t) {
        t.setFont(FONT_BASE);
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(ROYAL);
        t.setSelectionForeground(Color.WHITE);
        t.setDefaultRenderer(Object.class, new StripedRenderer());
        t.setDefaultRenderer(Number.class, new StripedRenderer());

        JTableHeader h = t.getTableHeader();
        h.setFont(FONT_BOLD);
        h.setBackground(NAVY);
        h.setForeground(Color.WHITE);
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 34));
    }

    /** Cell renderer that paints alternating row colors. */
    public static class StripedRenderer extends DefaultTableCellRenderer {

        private static final Border PADDING = new EmptyBorder(0, 8, 0, 8);

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setBorder(PADDING);
            setFont(FONT_BASE);
            setHorizontalAlignment(LEFT);
            if (isSelected) {
                setBackground(ROYAL);
                setForeground(Color.WHITE);
            } else {
                setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                setForeground(TEXT);
            }
            return this;
        }
    }
}