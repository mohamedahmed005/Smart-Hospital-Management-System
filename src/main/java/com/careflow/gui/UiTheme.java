package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Shared colors and components for all CareFlow panels. */
final class UiTheme {
    private UiTheme() {}

    static final Color BACKGROUND = new Color(241, 246, 247);
    static final Color INK = new Color(16, 42, 51);
    static final Color MUTED = new Color(100, 119, 128);
    static final Color BORDER = new Color(220, 231, 233);
    static final Color STRIPE = new Color(248, 251, 251);
    static final Color TEAL = new Color(13, 130, 124);
    static final Color TEAL_LIGHT = new Color(153, 208, 204);
    static final Color TEAL_TINT = new Color(224, 242, 241);
    static final Color BLUE = new Color(52, 101, 196);
    static final Color GREEN = new Color(36, 138, 90);
    static final Color AMBER = new Color(176, 112, 10);
    static final Color RED = new Color(196, 62, 62);

    static String money(double amount) {
        return String.format(Locale.US, "EGP %,.2f", amount);
    }

    static DefaultTableModel readOnlyModel(Object... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static Font font(int style, int size) {
        return new Font("Segoe UI", style, size); // Java falls back if not installed
    }

    static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    static JButton button(String text, Runnable action) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                ButtonModel m = getModel();
                g2.setColor(!isEnabled() ? TEAL_LIGHT : m.isPressed() ? INK : m.isRollover() ? TEAL.darker() : TEAL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (isFocusOwner()) {
                    g2.setColor(TEAL_LIGHT);
                    g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(font(Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    static JButton secondaryButton(String text, Runnable action) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                ButtonModel m = getModel();
                Color bg = !isEnabled() ? BACKGROUND : m.isPressed() ? TEAL_TINT : m.isRollover() ? STRIPE : Color.WHITE;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(isFocusOwner() ? TEAL : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(font(Font.BOLD, 12));
        btn.setForeground(INK);
        btn.setBorder(new EmptyBorder(7, 13, 7, 13));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    static JTextField textField(String text, int columns, String tooltip) {
        JTextField field = new JTextField(text, columns);
        if (tooltip != null && !tooltip.isBlank()) {
            field.setToolTipText(tooltip);
        }
        styleField(field);
        return field;
    }

    static void styleField(JTextField field) {
        field.setFont(font(Font.PLAIN, 13));
        field.setForeground(INK);
        field.setBackground(Color.WHITE);
        field.setCaretColor(TEAL);
        field.setSelectionColor(TEAL_TINT);
        field.setSelectedTextColor(INK);
        field.setBorder(inputBorder(BORDER));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(inputBorder(TEAL));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(inputBorder(BORDER));
            }
        });
    }

    static Border inputBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1, true),
                new EmptyBorder(6, 10, 6, 10));
    }

    static <T> void styleComboBox(JComboBox<T> combo, int width) {
        combo.setFont(font(Font.PLAIN, 13));
        combo.setForeground(INK);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (width > 0) {
            combo.setPreferredSize(new Dimension(width, 34));
        }
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(font(Font.PLAIN, 13));
                l.setBorder(new EmptyBorder(6, 10, 6, 10));
                l.setForeground(INK);
                l.setBackground(isSelected ? TEAL_TINT : Color.WHITE);
                return l;
            }
        });
    }

    static void styleCheckBox(JCheckBox box) {
        box.setOpaque(false);
        box.setFont(font(Font.PLAIN, 12));
        box.setForeground(INK);
        box.setFocusPainted(false);
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    static JPanel tableCard(JLabel title, JTable table) {
        JPanel card = new Card(null);
        card.add(title, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(font(Font.PLAIN, 13));
        table.setForeground(INK);
        table.setGridColor(BORDER);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(TEAL_TINT);
        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setDefaultRenderer(Object.class, new RowRenderer());
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer head = new DefaultTableCellRenderer();
        head.setFont(font(Font.BOLD, 12));
        table.getTableHeader().setDefaultRenderer((t, value, sel, focus, row, col) -> {
            JLabel l = (JLabel) head.getTableCellRendererComponent(t, value, false, false, row, col);
            l.setFont(font(Font.BOLD, 12));
            l.setForeground(MUTED);
            l.setBackground(BACKGROUND);
            l.setBorder(new EmptyBorder(8, 10, 8, 10));
            return l;
        });
    }

    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** White rounded card with an optional colored strip on the left. */
    static class Card extends JPanel {
        private final Color accent;

        Card(Color accent) {
            super(new BorderLayout(0, 12));
            this.accent = accent;
            setOpaque(false);
            setBorder(new EmptyBorder(14, accent == null ? 16 : 20, 14, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            if (accent != null) {
                g2.setColor(accent);
                g2.fillRoundRect(8, 16, 4, getHeight() - 32, 4, 4);
            }
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class RowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setForeground(INK);
            int modelRow = (row >= 0 && row < table.getRowCount()) ? table.convertRowIndexToModel(row) : row;
            boolean next = Integer.valueOf(modelRow).equals(table.getClientProperty("next"));
            setFont(font(next ? Font.BOLD : Font.PLAIN, 13));
            setBackground(selected || next ? TEAL_TINT : row % 2 == 0 ? Color.WHITE : STRIPE);
            setToolTipText(value == null ? null : value.toString());
            return this;
        }
    }

    /** Draws appointment, invoice, and inventory statuses as colored pills. */
    static class StatusRenderer extends RowRenderer {
        private Color color = MUTED;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            String s = value == null ? "—" : String.valueOf(value).trim();
            String upper = s.toUpperCase(Locale.ROOT);
            color = upper.equals("—") ? MUTED
                    : upper.equals("PAID") || upper.equals("IN_STOCK") ? GREEN
                    : upper.equals("UNPAID") || upper.equals("OUT_OF_STOCK") ? RED
                    : upper.equals("LOW_STOCK") || upper.startsWith("PARTIALLY") ? AMBER
                    : upper.contains("CANCEL") || upper.contains("NO_SHOW") ? RED
                    : upper.contains("COMPLETE") ? GREEN
                    : upper.equals("OVERDUE") || upper.contains("PROGRESS") || upper.contains("PENDING") ? AMBER
                    : BLUE;
            if (s.length() > 1) {
                setText(s.charAt(0) + s.substring(1).toLowerCase(Locale.ROOT).replace('_', ' '));
            }
            setForeground(color);
            setFont(font(Font.BOLD, 12));
            setHorizontalAlignment(CENTER);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            int w = Math.min(getWidth() - 8, g2.getFontMetrics(getFont()).stringWidth(getText()) + 24);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
            g2.fillRoundRect((getWidth() - w) / 2, 6, w, getHeight() - 12,
                    getHeight() - 12, getHeight() - 12);
            g2.dispose();
            setOpaque(false); // keep the label from painting over the pill
            super.paintComponent(g);
            setOpaque(true);
        }
    }
}