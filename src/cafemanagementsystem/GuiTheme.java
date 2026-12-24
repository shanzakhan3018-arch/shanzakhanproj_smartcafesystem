package cafemanagementsystem;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class GuiTheme {
    public static final Color BACKGROUND = new Color(250, 246, 240);
    public static final Color SIDEBAR = new Color(43, 27, 18);
    public static final Color SIDEBAR_HOVER = new Color(74, 47, 32);
    public static final Color ACCENT = new Color(194, 106, 38);
    public static final Color ACCENT_DARK = new Color(154, 79, 25);
    public static final Color TEXT = new Color(47, 36, 29);
    public static final Color MUTED = new Color(122, 106, 95);
    public static final Color BORDER = new Color(231, 220, 203);
    public static final Color CARD = Color.WHITE;
    public static final Color SUCCESS = new Color(35, 125, 82);
    public static final Color DANGER = new Color(180, 55, 45);
    public static final Color SELECTION = new Color(250, 231, 211);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 28);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 17);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font SMALL_FONT = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font STAT_VALUE_FONT = new Font("SansSerif", Font.BOLD, 25);
    public static final Font STAT_LABEL_FONT = new Font("SansSerif", Font.BOLD, 11);

    private GuiTheme() {
    }

    public static class RoundedPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private Color fillColor;
        private int radius;

        public RoundedPanel(Color fillColor, int radius) {
            this.fillColor = fillColor;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class RoundedButton extends JButton {
        private static final long serialVersionUID = 1L;
        private Color normalColor;
        private Color hoverColor;
        private Color textColor;

        public RoundedButton(String text, Color normalColor,
                             Color hoverColor, Color textColor) {
            super(text);
            this.normalColor = normalColor;
            this.hoverColor = hoverColor;
            this.textColor = textColor;
            setFont(BUTTON_FONT);
            setForeground(textColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            Color color = getModel().isRollover() ? hoverColor : normalColor;
            if (!isEnabled()) {
                color = new Color(205, 196, 187);
            }
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    public static JButton primaryButton(String text) {
        return new RoundedButton(text, ACCENT, ACCENT_DARK, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        return new RoundedButton(text, new Color(239, 230, 218),
                new Color(229, 214, 193), TEXT);
    }

    public static JButton dangerButton(String text) {
        return new RoundedButton(text, DANGER, new Color(145, 42, 35), Color.WHITE);
    }

    public static JButton successButton(String text) {
        return new RoundedButton(text, SUCCESS, new Color(27, 99, 65), Color.WHITE);
    }

    public static JPanel card() {
        RoundedPanel panel = new RoundedPanel(CARD, 18);
        panel.setLayout(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        return panel;
    }

    public static JPanel statCard(String label, String value, Color accent) {
        JPanel panel = card();
        panel.setPreferredSize(new Dimension(210, 112));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(5, 10));
        panel.add(accentBar, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new BorderLayout(0, 5));
        textPanel.setOpaque(false);
        JLabel labelLabel = new JLabel(label.toUpperCase());
        labelLabel.setFont(STAT_LABEL_FONT);
        labelLabel.setForeground(MUTED);
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(STAT_VALUE_FONT);
        valueLabel.setForeground(TEXT);
        textPanel.add(labelLabel, BorderLayout.NORTH);
        textPanel.add(valueLabel, BorderLayout.CENTER);
        panel.add(textPanel, BorderLayout.CENTER);
        panel.putClientProperty("valueLabel", valueLabel);
        return panel;
    }

    public static void setStatValue(JPanel card, String value) {
        Object label = card.getClientProperty("valueLabel");
        if (label instanceof JLabel) {
            ((JLabel) label).setText(value);
        }
    }

    public static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SECTION_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL_FONT);
        label.setForeground(MUTED);
        return label;
    }

    public static class PlaceholderTextField extends JTextField {
        private static final long serialVersionUID = 1L;
        private String placeholder;

        public PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty() && placeholder != null) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(MUTED);
                g2.setFont(getFont());
                java.awt.Insets insets = getInsets();
                int y = getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2;
                g2.drawString(placeholder, insets.left + 2, y);
                g2.dispose();
            }
        }
    }

    public static JTextField textField(String placeholder) {
        JTextField field = new PlaceholderTextField(placeholder);
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 10, 8, 10)));
        field.setToolTipText(placeholder);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        return field;
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setForeground(TEXT);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(91, 58, 41));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(10, 36));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component component = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    component.setBackground(row % 2 == 0
                            ? Color.WHITE : new Color(250, 246, 240));
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return component;
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.LEFT);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
}
