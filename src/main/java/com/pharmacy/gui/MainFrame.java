package com.pharmacy.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import com.pharmacy.common.Session;
import com.pharmacy.medicine.MedicineService;
import com.pharmacy.user.Role;
import com.pharmacy.user.UserModel;

public class MainFrame extends JFrame {

    private final UserModel user;
    private final JPanel content = new JPanel(new CardLayout());
    private final JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
    private final List<Screen> screens = new ArrayList<>();
    private final List<NavBtn> navButtons = new ArrayList<>();

    public MainFrame(UserModel user) {
        this.user = user;
        setTitle("Apotheca - Pharmacy Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1420, 900);
        setMinimumSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);
        build();
    }

    public UserModel getUser() {
        return user;
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CANVAS);
        root.add(masthead(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(navigation(), BorderLayout.NORTH);
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(22, 34, 16, 34));
        body.add(content, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        root.add(statusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        registerScreens();
        showScreen(0);
    }

    private void registerScreens() {
        if (user.getRole() == Role.ADMIN) {
            add("Overview", "home", new DashboardPanel(this));
            add("Users", "users", new UsersPanel(this));
            add("Medicines", "pill", new MedicinesPanel(this));
            add("Suppliers", "truck", new SuppliersPanel(this));
            add("Inventory", "box", new InventoryPanel(this));
            add("Reports", "chart", new ReportsPanel(this));
        } else if (user.getRole() == Role.PHARMACIST) {
            add("Overview", "home", new DashboardPanel(this));
            add("Point of sale", "cart", new SalesPanel(this));
            add("Receipts", "receipt", new ReceiptsPanel(this));
            add("Medicines", "pill", new MedicinesPanel(this));
        } else {
            add("Overview", "home", new DashboardPanel(this));
            add("Replenishment", "box", new InventoryPanel(this));
            add("Expiry watch", "clock", new ExpiryPanel(this));
            add("Medicines", "pill", new MedicinesPanel(this));
        }
        navBar.revalidate();
        navBar.repaint();
    }

    private void add(String label, String icon, JPanel panel) {
        int index = screens.size();
        screens.add((Screen) panel);
        content.add(panel, String.valueOf(index));
        NavBtn button = new NavBtn(label, icon);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                showScreen(index);
            }
        });
        navButtons.add(button);
        navBar.add(button);
    }

    public void showScreen(int index) {
        CardLayout layout = (CardLayout) content.getLayout();
        layout.show(content, String.valueOf(index));
        for (int i = 0; i < navButtons.size(); i++) {
            navButtons.get(i).setActive(i == index);
        }
        screens.get(index).onShow();
    }

    private JComponent masthead() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE);
        bar.setPreferredSize(new Dimension(10, 76));
        bar.setBorder(new EmptyBorder(0, 34, 0, 28));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 13, 0));
        brand.setOpaque(false);
        brand.add(brandMark());
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        names.setBorder(new EmptyBorder(6, 0, 0, 0));
        JLabel wordmark = new JLabel("Apotheca") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.quality((Graphics2D) g.create());
                g2.setFont(getFont());
                g2.setColor(getForeground());
                g2.drawString(getText(), 0, getHeight() - 4);
                g2.dispose();
            }
        };
        wordmark.setFont(Theme.display(23));
        wordmark.setForeground(Theme.PINE);
        wordmark.setPreferredSize(new Dimension(130, 28));
        UiKit.Tracked sub = new UiKit.Tracked("Pharmacy suite", Theme.bodyBold(8.4f), Theme.INK_FAINT, 2.1f);
        names.add(wordmark);
        names.add(sub);
        brand.add(names);
        bar.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(18, 0, 0, 0));
        JLabel date = new JLabel(Theme.longDate(LocalDate.now()));
        date.setFont(Theme.body(11.8f));
        date.setForeground(Theme.INK_SOFT);
        right.add(date);
        right.add(divider());
        right.add(avatar());
        JPanel who = new JPanel();
        who.setOpaque(false);
        who.setLayout(new BoxLayout(who, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(user.getFullName());
        name.setFont(Theme.bodyBold(12.6f));
        name.setForeground(Theme.INK);
        JLabel role = new JLabel(formatRole(user.getRole()));
        role.setFont(Theme.body(11f));
        role.setForeground(Theme.INK_FAINT);
        who.add(name);
        who.add(role);
        right.add(who);
        UiKit.IconBtn out = new UiKit.IconBtn("logout", Theme.INK_SOFT);
        out.setToolTipText("Sign out");
        out.addActionListener(e -> {
            Session.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });
        right.add(out);
        bar.add(right, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(bar, BorderLayout.CENTER);
        wrapper.add(UiKit.hairline(), BorderLayout.SOUTH);
        return wrapper;
    }

    private String formatRole(Role role) {
        if (role == null) {
            return "";
        }
        String name = role.name();
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    private String extractInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "U";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    private JComponent brandMark() {
        JComponent mark = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.quality((Graphics2D) g.create());
                g2.setColor(Theme.PINE);
                g2.fill(Theme.round(0, 0, 42, 42, 13));
                g2.setColor(Theme.CREAM);
                g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                java.awt.geom.Path2D bowl = new java.awt.geom.Path2D.Double();
                bowl.moveTo(11, 19);
                bowl.curveTo(12.5, 29.5, 29.5, 29.5, 31, 19);
                bowl.closePath();
                g2.draw(bowl);
                g2.draw(new java.awt.geom.Line2D.Double(8.5, 18.5, 33.5, 18.5));
                g2.draw(new java.awt.geom.Line2D.Double(25, 17, 31.5, 8.5));
                g2.dispose();
            }
        };
        mark.setPreferredSize(new Dimension(42, 42));
        return mark;
    }

    private JComponent divider() {
        JComponent line = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.LINE);
                g.drawLine(0, 0, 0, getHeight());
            }
        };
        line.setPreferredSize(new Dimension(1, 28));
        return line;
    }

    private JComponent avatar() {
        JComponent avatar = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.quality((Graphics2D) g.create());
                g2.setColor(Theme.PINE_TINT);
                g2.fill(new java.awt.geom.Ellipse2D.Double(0, 0, 36, 36));
                g2.setColor(Theme.PINE);
                g2.setFont(Theme.bodyBold(12.5f));
                FontMetrics fm = g2.getFontMetrics();
                String initials = extractInitials(user.getFullName());
                int width = fm.stringWidth(initials);
                g2.drawString(initials, (36 - width) / 2, (36 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(36, 36));
        return avatar;
    }

    private JComponent navigation() {
        navBar.setOpaque(false);
        navBar.setBorder(new EmptyBorder(0, 34, 0, 30));
        navBar.setPreferredSize(new Dimension(10, 52));
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(navBar, BorderLayout.CENTER);
        wrapper.add(UiKit.hairline(), BorderLayout.SOUTH);
        return wrapper;
    }

    private JComponent statusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE_ALT);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
                new EmptyBorder(7, 34, 7, 34)));
        JLabel left = new JLabel("Local data folder: " + new File("data").getAbsolutePath() + "   -   "
                + new MedicineService().getAll().size() + " medicines on file");
        left.setFont(Theme.body(10.8f));
        left.setForeground(Theme.INK_FAINT);
        JLabel right = new JLabel("Apotheca 1.0   -   signed in as " + user.getUsername());
        right.setFont(Theme.body(10.8f));
        right.setForeground(Theme.INK_FAINT);
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    public void flash(String message, boolean error) {
        JPanel toast = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.quality((Graphics2D) g.create());
                g2.setColor(error ? Theme.TERRACOTTA : Theme.PINE);
                g2.fill(Theme.round(0, 0, getWidth(), getHeight(), 12));
                g2.dispose();
            }
        };
        toast.setOpaque(false);
        toast.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 11));
        JLabel icon = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.quality((Graphics2D) g.create());
                Icons.paint(g2, error ? "alert" : "check", 16, Theme.CREAM);
                g2.dispose();
            }
        };
        icon.setPreferredSize(new Dimension(16, 16));
        JLabel text = new JLabel(message);
        text.setFont(Theme.bodyBold(12.2f));
        text.setForeground(Theme.CREAM);
        toast.add(icon);
        toast.add(text);

        JLayeredPane layers = getLayeredPane();
        int width = text.getPreferredSize().width + 78;
        int height = 42;
        toast.setBounds((getWidth() - width) / 2, 146, width, height);
        layers.add(toast, JLayeredPane.POPUP_LAYER);
        layers.repaint();
        Timer timer = new Timer(2800, e -> {
            layers.remove(toast);
            layers.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }

    public static class NavBtn extends JComponent {

        private final String label;
        private final String icon;
        private boolean active;
        private boolean hover;

        public NavBtn(String label, String icon) {
            this.label = label;
            this.icon = icon;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(measure() + 26, 52));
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

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        private int measure() {
            FontMetrics fm = getFontMetrics(Theme.bodyBold(11.6f));
            return fm.stringWidth(label.toUpperCase()) + 20;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            Color color = active ? Theme.PINE : (hover ? Theme.INK : Theme.INK_SOFT);
            g2.setFont(Theme.bodyBold(11.6f));
            int textWidth = (int) Theme.trackedWidth(g2, label.toUpperCase(), g2.getFont(), 1.1f);
            int startX = (getWidth() - textWidth - 20) / 2;
            int baseline = getHeight() / 2 + 4;
            g2.translate(startX, getHeight() / 2 - 7);
            Icons.paint(g2, icon, 14, color);
            g2.translate(-startX, -(getHeight() / 2 - 7));
            Theme.tracked(g2, label.toUpperCase(), startX + 20, baseline, g2.getFont(), color, 1.1f);
            if (active) {
                g2.setColor(Theme.PINE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(0, getHeight() - 2, getWidth(), getHeight() - 2);
            }
            g2.dispose();
        }
    }
}