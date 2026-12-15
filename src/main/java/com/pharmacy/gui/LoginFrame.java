package com.pharmacy.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GradientPaint;
import java.awt.image.BufferedImage;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import com.pharmacy.user.UserModel;
import com.pharmacy.user.UserService;
import com.pharmacy.common.Session;

public class LoginFrame extends JFrame {

    private final UiKit.Field username = new UiKit.Field("e.g. admin");
    private final UiKit.PasswordField password = new UiKit.PasswordField("Your password");
    private final JLabel error = new JLabel(" ");
    private final UserService userService = new UserService();

    public LoginFrame() {
        setTitle("Apotheca - Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 740);
        setMinimumSize(new Dimension(1040, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CANVAS);
        root.add(new HeroPanel(), BorderLayout.WEST);
        root.add(formPanel(), BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(signInButton());
    }

    private UiKit.Btn signButton;

    private UiKit.Btn signInButton() {
        if (signButton == null) {
            signButton = new UiKit.Btn("Sign in", UiKit.Kind.PRIMARY, "arrow-right");
            signButton.setPreferredSize(new Dimension(360, 44));
            signButton.setMaximumSize(new Dimension(360, 44));
            signButton.setMinimumSize(new Dimension(360, 44));
            signButton.addActionListener(e -> attemptLogin());
        }
        return signButton;
    }

    private JPanel formPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.CANVAS);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(360, 372));

        JLabel eyebrow = UiKit.eyebrow("Staff sign in");
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel title = new JLabel("Welcome back");
        title.setFont(Theme.display(34));
        title.setForeground(Theme.INK);
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = new JLabel("Use the account your pharmacy manager created.");
        subtitle.setFont(Theme.body(12.6f));
        subtitle.setForeground(Theme.INK_SOFT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        form.add(eyebrow);
        form.add(Box.createRigidArea(new Dimension(0, 10)));
        form.add(title);
        form.add(Box.createRigidArea(new Dimension(0, 8)));
        form.add(subtitle);
        form.add(Box.createRigidArea(new Dimension(0, 30)));
        form.add(fieldLabel("Username"));
        form.add(Box.createRigidArea(new Dimension(0, 7)));
        username.setAlignmentX(LEFT_ALIGNMENT);
        username.setMaximumSize(new Dimension(360, 42));
        username.setPreferredSize(new Dimension(360, 42));
        form.add(username);
        form.add(Box.createRigidArea(new Dimension(0, 18)));
        form.add(fieldLabel("Password"));
        form.add(Box.createRigidArea(new Dimension(0, 7)));
        password.setAlignmentX(LEFT_ALIGNMENT);
        password.setMaximumSize(new Dimension(360, 42));
        password.setPreferredSize(new Dimension(360, 42));
        form.add(password);
        form.add(Box.createRigidArea(new Dimension(0, 10)));
        error.setFont(Theme.body(11.8f));
        error.setForeground(Theme.TERRACOTTA);
        error.setAlignmentX(LEFT_ALIGNMENT);
        form.add(error);
        form.add(Box.createRigidArea(new Dimension(0, 12)));
        UiKit.Btn sign = signInButton();
        sign.setAlignmentX(LEFT_ALIGNMENT);
        form.add(sign);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.CENTER;
        panel.add(form, c);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.CANVAS);
        wrapper.setBorder(new EmptyBorder(30, 44, 26, 44));
        wrapper.add(panel, BorderLayout.CENTER);

        JLabel footer = new JLabel("Local demo build  -  accounts and stock are saved in data/*.txt");
        footer.setFont(Theme.body(10.4f));
        footer.setForeground(Theme.INK_FAINT);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(footer);
        wrapper.add(bottom, BorderLayout.SOUTH);
        return wrapper;
    }

    private JComponent fieldLabel(String text) {
        UiKit.Tracked label = new UiKit.Tracked(text, Theme.bodyBold(9.4f), Theme.INK_FAINT, 1.5f);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void attemptLogin() {
        UserModel user = userService.login(username.getText().trim(), new String(password.getPassword()));
        if (user == null) {
            error.setText("Invalid username or password");
            password.setText("");
            password.requestFocusInWindow();
            return;
        }
        Session.login(user);
        dispose();
        new MainFrame(user).setVisible(true);
    }

    private static class HeroPanel extends JComponent {

        HeroPanel() {
            setPreferredSize(new Dimension(560, 740));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            int w = getWidth();
            int h = getHeight();
            g2.setColor(Theme.PINE_DEEP);
            g2.fillRect(0, 0, w, h);
            BufferedImage photo = Images.raw("hero.jpg");
            if (photo != null) {
                double scale = Math.max((double) w / photo.getWidth(), (double) h / photo.getHeight());
                int dw = (int) Math.ceil(photo.getWidth() * scale);
                int dh = (int) Math.ceil(photo.getHeight() * scale);
                g2.drawImage(photo, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
            }
            g2.setPaint(new GradientPaint(0, 0, new Color(0x14, 0x35, 0x28, 238),
                    0, h * 0.55f, new Color(0x14, 0x35, 0x28, 228)));
            g2.fillRect(0, 0, w, (int) (h * 0.55));
            g2.setPaint(new GradientPaint(0, h * 0.55f, new Color(0x14, 0x35, 0x28, 228),
                    0, h, new Color(0x0F, 0x28, 0x1E, 250)));
            g2.fillRect(0, (int) (h * 0.55), w, h);

            g2.setColor(Theme.CREAM);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new java.awt.geom.Arc2D.Double(48, 52, 26, 18, 180, 180, java.awt.geom.Arc2D.OPEN));
            g2.draw(new java.awt.geom.Line2D.Double(45, 52.5, 77, 52.5));
            g2.draw(new java.awt.geom.Line2D.Double(66, 51, 75, 39));
            Theme.tracked(g2, "APOTHECA", 92, 60, Theme.bodyBold(12.5f), Theme.CREAM, 3.4f);
            Theme.tracked(g2, "PHARMACY SUITE", 92, 74, Theme.bodyBold(8.2f),
                    new Color(246, 241, 230, 150), 2.0f);

            g2.setFont(Theme.display(37));
            g2.setColor(Theme.CREAM);
            g2.drawString("Every shelf counted,", 48, h - 196);
            g2.drawString("every receipt clear.", 48, h - 150);

            g2.setFont(Theme.body(13.2f));
            g2.setColor(new Color(246, 241, 230, 195));
            g2.drawString("Stock, sales and expiry in one place for the", 48, h - 112);
            g2.drawString("pharmacy team behind the counter.", 48, h - 93);

            g2.setColor(new Color(246, 241, 230, 90));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(48, h - 74, w - 48, h - 74);
            g2.setFont(Theme.body(9.4f));
            g2.setColor(new Color(246, 241, 230, 120));
            g2.drawString("Photo: Wilfredo Rodriguez / Wikimedia Commons, CC0", 48, h - 52);
            g2.dispose();
        }
    }
}