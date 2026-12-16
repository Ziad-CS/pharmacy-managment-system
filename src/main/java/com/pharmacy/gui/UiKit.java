package com.pharmacy.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

public final class UiKit {

    private UiKit() {
    }

    public enum Kind {
        PRIMARY, SECONDARY, GHOST, DANGER
    }

    public static class Card extends JPanel {

        private final int radius;
        private final Color fill;

        public Card() {
            this(20, 22, 16, Theme.SURFACE);
        }

        public Card(int padTop, int padSide, int radius, Color fill) {
            this.radius = radius;
            this.fill = fill;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(padTop, padSide, padTop, padSide));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            Theme.card(g2, 0, 0, getWidth(), getHeight() - 2, radius, fill, Theme.LINE);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class Btn extends JButton {

        private final Kind kind;
        private final String icon;
        private boolean hover;

        public Btn(String text, Kind kind) {
            this(text, kind, null);
        }

        public Btn(String text, Kind kind, String icon) {
            super(text);
            this.kind = kind;
            this.icon = icon;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setFont(Theme.bodyBold(12.5f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(0, 0, 0, 0));
            int textWidth = getFontMetrics(getFont()).stringWidth(text == null ? "" : text);
            int iconWidth = icon == null ? 0 : 22;
            setPreferredSize(new Dimension(textWidth + iconWidth + 40, 38));
            setMaximumSize(getPreferredSize());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            int w = getWidth();
            int h = getHeight();
            Color bg = new Color(0, 0, 0, 0);
            Color fg = Theme.INK;
            Color border = null;
            if (kind == Kind.PRIMARY) {
                bg = hover ? Theme.PINE_DEEP : Theme.PINE;
                fg = Theme.CREAM;
            } else if (kind == Kind.SECONDARY) {
                bg = hover ? Theme.SURFACE_ALT : Theme.SURFACE;
                fg = Theme.INK;
                border = Theme.LINE;
            } else if (kind == Kind.DANGER) {
                bg = hover ? Theme.TERRACOTTA_TINT : Theme.SURFACE;
                fg = Theme.TERRACOTTA;
                border = Theme.TERRACOTTA_TINT;
            } else {
                bg = hover ? new Color(0, 0, 0, 12) : new Color(0, 0, 0, 0);
                fg = Theme.INK_SOFT;
            }
            if (bg.getAlpha() > 0) {
                g2.setColor(bg);
                g2.fill(Theme.round(0.5, 0.5, w - 1, h - 1, 10));
            }
            if (border != null) {
                g2.setColor(border);
                g2.draw(Theme.round(0.5, 0.5, w - 1, h - 1, 10));
            }
            Font font = getFont();
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();
            String text = getText() == null ? "" : getText();
            int textWidth = fm.stringWidth(text);
            int iconWidth = icon == null ? 0 : 22;
            int startX = (w - textWidth - iconWidth) / 2;
            int baseline = (h - fm.getHeight()) / 2 + fm.getAscent();
            if (icon != null) {
                g2.translate(startX, (h - 16) / 2);
                Icons.paint(g2, icon, 16, fg);
                g2.translate(-startX, -(h - 16) / 2);
            }
            g2.setColor(isEnabled() ? fg : new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 110));
            g2.drawString(text, startX + iconWidth, baseline);
            g2.dispose();
        }
    }

    public static class IconBtn extends JButton {

        private final String icon;
        private final Color color;
        private boolean hover;

        public IconBtn(String icon, Color color) {
            this.icon = icon;
            this.color = color;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setPreferredSize(new Dimension(32, 32));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            if (hover) {
                g2.setColor(new Color(0, 0, 0, 14));
                g2.fill(Theme.round(0, 0, getWidth(), getHeight(), 9));
            }
            int size = 16;
            g2.translate((getWidth() - size) / 2, (getHeight() - size) / 2);
            Icons.paint(g2, icon, size, color);
            g2.dispose();
        }
    }

    public static class Field extends JTextField {

        private final String placeholder;
        private boolean focused;

        public Field(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            setFont(Theme.body(13f));
            setForeground(Theme.INK);
            setCaretColor(Theme.PINE);
            setSelectionColor(Theme.PINE_TINT);
            setSelectedTextColor(Theme.INK);
            setPreferredSize(new Dimension(220, 40));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        protected int leftInset() {
            return 14;
        }

        @Override
        public void setBorder(javax.swing.border.Border border) {
            super.setBorder(border);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            g2.setColor(Theme.SURFACE);
            g2.fill(Theme.round(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10));
            g2.setColor(focused ? Theme.PINE : Theme.LINE);
            g2.draw(Theme.round(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10));
            g2.dispose();
            super.paintComponent(g);
            if (getText().isEmpty() && placeholder != null && !focused) {
                Graphics2D g3 = Theme.quality((Graphics2D) g.create());
                g3.setFont(getFont());
                g3.setColor(Theme.INK_FAINT);
                FontMetrics fm = g3.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g3.drawString(placeholder, leftInset(), y);
                g3.dispose();
            }
        }
    }

    public static class SearchField extends Field {

        public SearchField(String placeholder) {
            super(placeholder);
            setBorder(new EmptyBorder(9, 38, 9, 14));
        }

        @Override
        protected int leftInset() {
            return 38;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            g2.translate(14, (getHeight() - 15) / 2);
            Icons.paint(g2, "search", 15, Theme.INK_FAINT);
            g2.dispose();
        }
    }

    public static class Select<T> extends JComponent {

        private List<T> items;
        private T value;
        private final String placeholder;
        private final Runnable onChange;
        private boolean hover;

        public Select(List<T> items, String placeholder, Runnable onChange) {
            this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
            this.placeholder = placeholder;
            this.onChange = onChange;
            setPreferredSize(new Dimension(200, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        openPopup();
                    }
                }
            });
        }

        public void setItems(List<T> newItems) {
            this.items = new ArrayList<>(newItems);
            if (value != null && !items.contains(value)) {
                value = null;
            }
            repaint();
        }

        public T getValue() {
            return value;
        }

        public void setValue(T newValue) {
            this.value = newValue;
            repaint();
            if (onChange != null) {
                onChange.run();
            }
        }

        private void openPopup() {
            JPopupMenu menu = new JPopupMenu();
            menu.setBorder(BorderFactory.createLineBorder(Theme.LINE));
            menu.setBackground(Theme.SURFACE);
            if (items.isEmpty()) {
                JMenuItem empty = new JMenuItem("Nothing to choose");
                empty.setEnabled(false);
                empty.setFont(Theme.body(12.5f));
                menu.add(empty);
            }
            for (T item : items) {
                JMenuItem entry = new JMenuItem(item.toString());
                entry.setFont(Theme.body(12.5f));
                entry.setOpaque(true);
                entry.setBackground(Theme.SURFACE);
                entry.setForeground(Theme.INK);
                entry.setBorder(new EmptyBorder(8, 14, 8, 14));
                entry.addActionListener(e -> setValue(item));
                menu.add(entry);
            }
            menu.show(this, 0, getHeight() + 4);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            g2.setColor(hover ? Theme.SURFACE_ALT : Theme.SURFACE);
            g2.fill(Theme.round(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10));
            g2.setColor(Theme.LINE);
            g2.draw(Theme.round(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10));
            g2.setFont(Theme.body(13f));
            FontMetrics fm = g2.getFontMetrics();
            String text = value == null ? placeholder : value.toString();
            g2.setColor(value == null ? Theme.INK_FAINT : Theme.INK);
            g2.drawString(text, 14, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.translate(getWidth() - 30, (getHeight() - 14) / 2);
            Icons.paint(g2, "chevron", 14, Theme.INK_SOFT);
            g2.dispose();
        }
    }

    public static class Badge {

        private final String text;
        private final Color fg;
        private final Color bg;

        public Badge(String text, Color fg, Color bg) {
            this.text = text;
            this.fg = fg;
            this.bg = bg;
        }

        public String getText() {
            return text;
        }
    }

    public static Badge badge(String text, Color fg, Color bg) {
        return new Badge(text, fg, bg);
    }

    public static class BadgeRenderer extends JLabel implements TableCellRenderer {

        private Badge badge;

        public BadgeRenderer() {
            setOpaque(false);
            setBorder(new EmptyBorder(0, 14, 0, 14));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean hasFocus, int row, int column) {
            badge = value instanceof Badge ? (Badge) value : null;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (badge == null) {
                return;
            }
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            g2.setFont(Theme.bodyBold(10.5f));
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(badge.text);
            int width = textWidth + 20;
            int height = 22;
            int x = 14;
            int y = (getHeight() - height) / 2;
            g2.setColor(badge.bg);
            g2.fill(Theme.round(x, y, width, height, 11));
            g2.setColor(badge.fg);
            g2.drawString(badge.text, x + 10, y + (height - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    public static class ImageRenderer extends JLabel implements TableCellRenderer {

        private String file;
        private int size = 34;

        public ImageRenderer() {
            setOpaque(false);
            setBorder(new EmptyBorder(0, 14, 0, 6));
        }

        public ImageRenderer(int size) {
            this();
            this.size = size;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean hasFocus, int row, int column) {
            file = value == null ? null : value.toString();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (file == null) {
                return;
            }
            BufferedImage image = Images.thumb(file, size, 9);
            if (image == null) {
                return;
            }
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            int x = 14;
            int y = (getHeight() - size) / 2;
            g2.drawImage(image, x, y, null);
            g2.dispose();
        }
    }

    public static class HeaderRenderer extends DefaultTableCellRenderer {

        public HeaderRenderer() {
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, hasFocus, row, column);
            setFont(Theme.bodyBold(9.6f));
            setForeground(Theme.INK_FAINT);
            setText(value == null ? "" : value.toString().toUpperCase());
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Theme.LINE);
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            g2.dispose();
        }
    }

    public static class CellRenderer extends DefaultTableCellRenderer {

        private final Font font;
        private final Color color;
        private final int alignment;

        public CellRenderer(Font font, Color color, int alignment) {
            this.font = font;
            this.color = color;
            this.alignment = alignment;
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setFont(font);
            setForeground(color);
            setHorizontalAlignment(alignment);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setBackground(selected ? Theme.PINE_TINT : Theme.SURFACE);
            setText(value == null ? "" : value.toString());
            return this;
        }
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JLabel eyebrow(String text) {
        return new Tracked(text, Theme.bodyBold(9.8f), Theme.TERRACOTTA, 1.6f);
    }

    public static JComponent hairline() {
        JComponent line = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.LINE);
                g.drawLine(0, 0, getWidth(), 0);
            }
        };
        line.setPreferredSize(new Dimension(10, 1));
        return line;
    }

    public static JComponent dashed() {
        JComponent line = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.LINE);
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f,
                        new float[]{3f, 4f}, 0f));
                g2.drawLine(0, 0, getWidth(), 0);
                g2.dispose();
            }
        };
        line.setPreferredSize(new Dimension(10, 1));
        return line;
    }

    public static JPanel row(int gap) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel column(int gap) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        if (gap > 0) {
            panel.setBorder(new EmptyBorder(0, 0, 0, 0));
        }
        return panel;
    }

    public static Component gap(int width, int height) {
        return Box.createRigidArea(new Dimension(width, height));
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(50);
        table.setShowGrid(false);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(Theme.SURFACE);
        table.setForeground(Theme.INK);
        table.setSelectionBackground(Theme.PINE_TINT);
        table.setSelectionForeground(Theme.INK);
        table.setFillsViewportHeight(true);
        table.setFocusable(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setBorder(null);
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(10, 42));
        header.setBackground(Theme.SURFACE);
        header.setBorder(null);
        header.setReorderingAllowed(false);
    }

    public static void setWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static class TableModel extends DefaultTableModel {

        public TableModel(String... columns) {
            super(columns, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(null);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.getViewport().setBackground(Theme.SURFACE);
        pane.setBackground(Theme.SURFACE);
        JScrollBar bar = pane.getVerticalScrollBar();
        bar.setPreferredSize(new Dimension(8, 10));
        bar.setUnitIncrement(18);
        bar.setUI(new SlimBar());
        bar.setOpaque(false);
        pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return pane;
    }

    public static class SlimBar extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = Theme.LINE;
            trackColor = Theme.SURFACE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zero();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zero();
        }

        private JButton zero() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle trackBounds) {
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle bounds) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            g2.setColor(new Color(0x23, 0x20, 0x1B, 45));
            g2.fill(Theme.round(bounds.x + 2, bounds.y + 2, bounds.width - 4, bounds.height - 4, 6));
            g2.dispose();
        }
    }

    public static class ListRenderer extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                boolean selected, boolean focus) {
            super.getListCellRendererComponent(list, value, index, selected, focus);
            setFont(Theme.body(13f));
            setBorder(new EmptyBorder(8, 12, 8, 12));
            return this;
        }
    }

    public static JPanel tag(String text, Color fg, Color bg) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.quality((Graphics2D) g.create());
                g2.setColor(bg);
                g2.fill(Theme.round(0, 0, getWidth(), getHeight(), getHeight() / 2.0));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 3));
        JLabel label = new JLabel(text);
        label.setFont(Theme.bodyBold(10.5f));
        label.setForeground(fg);
        panel.add(label);
        return panel;
    }


    public static int trackedWidth(java.awt.Font font, String text, float tracking) {
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = probe.createGraphics();
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        float width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += fm.stringWidth(String.valueOf(text.charAt(i))) + tracking;
        }
        g.dispose();
        return (int) Math.ceil(width - tracking);
    }

    public static class Tracked extends JLabel {

        private final float tracking;

        public Tracked(String text, Font font, Color color, float tracking) {
            super(text.toUpperCase());
            this.tracking = tracking;
            setFont(font);
            setForeground(color);
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(trackedWidth(getFont(), getText(), tracking) + 2, fm.getHeight() + 1);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            Theme.tracked(g2, getText(), 0, getHeight() - 3, getFont(), getForeground(), tracking);
            g2.dispose();
        }
    }

    public static class Segmented extends JComponent {

        private final String[] labels;
        private int active;
        private int hovered = -1;
        private final Runnable onChange;

        public Segmented(String[] labels, int active, Runnable onChange) {
            this.labels = labels;
            this.active = active;
            this.onChange = onChange;
            setPreferredSize(new Dimension(360, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    Segmented.this.hovered = indexAt(e.getX());
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    Segmented.this.hovered = -1;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    int index = indexAt(e.getX());
                    if (index >= 0 && index != Segmented.this.active) {
                        Segmented.this.active = index;
                        repaint();
                        if (Segmented.this.onChange != null) {
                            Segmented.this.onChange.run();
                        }
                    }
                }
            });
        }

        public int getActive() {
            return active;
        }

        private int indexAt(int x) {
            int each = getWidth() / labels.length;
            if (each <= 0) {
                return -1;
            }
            int index = x / each;
            return index < 0 || index >= labels.length ? -1 : index;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            int each = getWidth() / labels.length;
            g2.setColor(Theme.SURFACE_ALT);
            g2.fill(Theme.round(0, 0, getWidth(), getHeight(), 12));
            g2.setColor(Theme.LINE);
            g2.draw(Theme.round(0.5, 0.5, getWidth() - 1, getHeight() - 1, 12));
            for (int i = 0; i < labels.length; i++) {
                int x = i * each;
                boolean isActive = i == active;
                if (isActive) {
                    g2.setColor(Theme.PINE);
                    g2.fill(Theme.round(x + 4, 4, each - 8, getHeight() - 8, 9));
                } else if (i == hovered) {
                    g2.setColor(new Color(0, 0, 0, 12));
                    g2.fill(Theme.round(x + 4, 4, each - 8, getHeight() - 8, 9));
                }
                g2.setFont(Theme.bodyBold(11.6f));
                g2.setColor(isActive ? Theme.CREAM : Theme.INK_SOFT);
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(labels[i]);
                g2.drawString(labels[i], x + (each - tw) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    public static class PasswordField extends javax.swing.JPasswordField {

        private final String placeholder;
        private boolean focused;

        public PasswordField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            setFont(Theme.body(13f));
            setForeground(Theme.INK);
            setCaretColor(Theme.PINE);
            setSelectionColor(Theme.PINE_TINT);
            setSelectedTextColor(Theme.INK);
            setPreferredSize(new Dimension(220, 40));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            g2.setColor(Theme.SURFACE);
            g2.fill(Theme.round(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10));
            g2.setColor(focused ? Theme.PINE : Theme.LINE);
            g2.draw(Theme.round(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10));
            g2.dispose();
            super.paintComponent(g);
            if (getPassword().length == 0 && placeholder != null && !focused) {
                Graphics2D g3 = Theme.quality((Graphics2D) g.create());
                g3.setFont(getFont());
                g3.setColor(Theme.INK_FAINT);
                FontMetrics fm = g3.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g3.drawString(placeholder, 14, y);
                g3.dispose();
            }
        }
    }
}
