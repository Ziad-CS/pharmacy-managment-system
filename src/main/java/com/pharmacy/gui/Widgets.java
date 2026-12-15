package com.pharmacy.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public final class Widgets {

    private Widgets() {
    }

    public static class PageHeader extends JPanel {

        public PageHeader(String eyebrow, String title, String subtitle, JComponent... actions) {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(0, 0, 14, 0));

            JPanel left = new JPanel();
            left.setOpaque(false);
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            JLabel eyebrowLabel = UiKit.eyebrow(eyebrow);
            eyebrowLabel.setAlignmentX(LEFT_ALIGNMENT);
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(Theme.display(30));
            titleLabel.setForeground(Theme.INK);
            titleLabel.setAlignmentX(LEFT_ALIGNMENT);
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(Theme.body(12.5f));
            subtitleLabel.setForeground(Theme.INK_SOFT);
            subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
            left.add(eyebrowLabel);
            left.add(Box.createRigidArea(new Dimension(0, 8)));
            left.add(titleLabel);
            left.add(Box.createRigidArea(new Dimension(0, 6)));
            left.add(subtitleLabel);
            add(left, BorderLayout.WEST);

            if (actions != null && actions.length > 0) {
                JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                right.setOpaque(false);
                right.setBorder(new EmptyBorder(24, 0, 0, 0));
                for (JComponent action : actions) {
                    right.add(action);
                }
                add(right, BorderLayout.EAST);
            }
        }
    }

    public static class StatTile extends JPanel {

        private final String label;
        private final String value;
        private final String note;
        private final Color accent;
        private final String icon;

        public StatTile(String label, String value, String note, Color accent, String icon) {
            this.label = label;
            this.value = value;
            this.note = note;
            this.accent = accent;
            this.icon = icon;
            setOpaque(false);
            setPreferredSize(new Dimension(240, 96));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            Theme.card(g2, 0, 0, getWidth(), getHeight() - 2, 16, Theme.SURFACE, Theme.LINE);
            Theme.tracked(g2, label.toUpperCase(), 22, 27, Theme.bodyBold(9.2f), Theme.INK_FAINT, 1.4f);
            g2.setFont(Theme.display(26));
            g2.setColor(Theme.INK);
            g2.drawString(value, 20, 62);
            g2.setFont(Theme.body(11f));
            g2.setColor(Theme.INK_SOFT);
            g2.drawString(note, 22, 82);
            int size = 32;
            int x = getWidth() - size - 20;
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 26));
            g2.fill(new java.awt.geom.Ellipse2D.Double(x, 16, size, size));
            g2.translate(x + 8, 24);
            Icons.paint(g2, icon, 16, accent);
            g2.dispose();
        }
    }

    public static class Bars extends JComponent {

        private final List<Double> values = new ArrayList<>();
        private final List<String> labels = new ArrayList<>();
        private final Color accent;

        public Bars(Color accent) {
            this.accent = accent;
            setPreferredSize(new Dimension(200, 120));
        }

        public void setData(List<Double> newValues, List<String> newLabels) {
            values.clear();
            values.addAll(newValues);
            labels.clear();
            labels.addAll(newLabels);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            int w = getWidth();
            int h = getHeight();
            int baseline = h - 26;
            double max = 1;
            for (double value : values) {
                max = Math.max(max, value);
            }
            int count = Math.max(1, values.size());
            int gap = 14;
            int barWidth = Math.max(12, (w - gap * (count - 1)) / count);
            g2.setColor(Theme.LINE_SOFT);
            g2.drawLine(0, baseline, w, baseline);
            for (int i = 0; i < values.size(); i++) {
                int x = i * (barWidth + gap);
                int barHeight = (int) Math.round((values.get(i) / max) * (baseline - 20));
                if (barHeight < 4) {
                    barHeight = 4;
                }
                int y = baseline - barHeight;
                boolean isLast = i == values.size() - 1;
                g2.setColor(isLast ? accent : new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60));
                g2.fill(Theme.round(x, y, barWidth, barHeight, 7));
                g2.setFont(Theme.bodyMedium(9.6f));
                g2.setColor(isLast ? Theme.INK : Theme.INK_FAINT);
                String value = Theme.money(values.get(i));
                int tw = g2.getFontMetrics().stringWidth(value);
                if (values.get(i) > 0) {
                    g2.drawString(value, x + (barWidth - tw) / 2, y - 7);
                }
                g2.setFont(Theme.body(9.4f));
                g2.setColor(Theme.INK_FAINT);
                String label = labels.get(i);
                int lw = g2.getFontMetrics().stringWidth(label);
                g2.drawString(label, x + (barWidth - lw) / 2, h - 8);
            }
            g2.dispose();
        }
    }

    public static class AttentionRow extends JPanel {

        private final Color dot;
        private final String label;
        private final String caption;
        private final String count;

        public AttentionRow(Color dot, String label, String caption, String count) {
            this.dot = dot;
            this.label = label;
            this.caption = caption;
            this.count = count;
            setOpaque(false);
            setPreferredSize(new Dimension(200, 46));
            setMaximumSize(new Dimension(2000, 46));
            setMinimumSize(new Dimension(100, 46));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            int mid = getHeight() / 2;
            g2.setColor(dot);
            g2.fill(new java.awt.geom.Ellipse2D.Double(0, mid - 4, 8, 8));
            g2.setFont(Theme.bodyMedium(12.2f));
            g2.setColor(Theme.INK);
            g2.drawString(label, 20, mid - 1);
            g2.setFont(Theme.body(10.6f));
            g2.setColor(Theme.INK_FAINT);
            g2.drawString(caption, 20, mid + 13);
            g2.setFont(Theme.display(17));
            g2.setColor(Theme.INK);
            int width = g2.getFontMetrics().stringWidth(count);
            g2.drawString(count, getWidth() - width - 2, mid + 6);
            g2.setColor(Theme.LINE_SOFT);
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            g2.dispose();
        }
    }

    public static class CardTitle extends JPanel {

        public CardTitle(String title, String caption) {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(0, 0, 14, 0));
            JLabel name = new JLabel(title);
            name.setFont(Theme.displaySemi(17));
            name.setForeground(Theme.INK);
            add(name, BorderLayout.WEST);
            if (caption != null) {
                JLabel note = new JLabel(caption);
                note.setFont(Theme.body(11f));
                note.setForeground(Theme.INK_FAINT);
                add(note, BorderLayout.EAST);
            }
        }
    }

    public static class FieldLabel extends UiKit.Tracked {

        public FieldLabel(String text) {
            super(text, Theme.bodyBold(9.2f), Theme.INK_FAINT, 1.4f);
            setBorder(new EmptyBorder(0, 2, 0, 0));
        }
    }

    public static JPanel dottedRule() {
        JComponent rule = new JComponent() {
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
        rule.setPreferredSize(new Dimension(10, 1));
        rule.setMaximumSize(new Dimension(2000, 1));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(rule, BorderLayout.CENTER);
        holder.setMaximumSize(new Dimension(2000, 1));
        return holder;
    }

    public static JLabel valueLabel(String text, float size) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.display(size));
        label.setForeground(Theme.INK);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.body(11.2f));
        label.setForeground(Theme.INK_FAINT);
        return label;
    }

    public static void spacer(JPanel panel, int height) {
        panel.add(Box.createRigidArea(new Dimension(0, height)));
    }

    public static String firstName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "there";
        }
        return fullName.trim().split("\\s+")[0];
    }

    public static String greeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        }
        if (hour < 17) {
            return "Good afternoon";
        }
        return "Good evening";
    }

    public static JComponent empty(String message) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setOpaque(false);
        JLabel label = new JLabel(message);
        label.setFont(Theme.body(12.2f));
        label.setForeground(Theme.INK_FAINT);
        panel.add(label);
        return panel;
    }

    public static FontMetrics metrics(Graphics g, java.awt.Font font) {
        g.setFont(font);
        return g.getFontMetrics();
    }
}
