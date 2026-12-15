package com.pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import com.pharmacy.user.Role;
import com.pharmacy.user.UserModel;
import com.pharmacy.user.UserService;

public class UsersPanel extends JPanel implements Screen {

    private final MainFrame frame;
    private final UserService userService = new UserService();
    private final UiKit.TableModel model = new UiKit.TableModel("", "Name", "Username", "Role", "Status", "ID");
    private final JTable table = new JTable(model);
    private final UiKit.SearchField search = new UiKit.SearchField("Search by name, username or role");
    private final JLabel count = new JLabel(" ");
    private final UiKit.Btn edit = new UiKit.Btn("Edit", UiKit.Kind.SECONDARY, "edit");
    private final UiKit.Btn toggle = new UiKit.Btn("Disable", UiKit.Kind.SECONDARY);
    private final UiKit.Btn delete = new UiKit.Btn("Delete", UiKit.Kind.DANGER, "trash");

    public UsersPanel(MainFrame frame) {
        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        UiKit.Btn create = new UiKit.Btn("New account", UiKit.Kind.PRIMARY, "plus");
        create.addActionListener(e -> openDialog(null));
        add(new Widgets.PageHeader("Module 01  -  Administrative", "User accounts",
                "Add, edit, or remove the pharmacists and employees who sign in.", create),
                BorderLayout.NORTH);

        UiKit.Card card = new UiKit.Card(16, 22, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(0, 0, 12, 0));
        search.setPreferredSize(new Dimension(320, 40));
        search.addCaretListener(e -> reload());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(search);
        toolbar.add(left, BorderLayout.WEST);
        count.setFont(Theme.body(11.4f));
        count.setForeground(Theme.INK_FAINT);
        toolbar.add(count, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        UiKit.styleTable(table);
        UiKit.setWidths(table, 54, 230, 200, 190, 150, 90);
        table.getColumnModel().getColumn(0).setPreferredWidth(54);
        table.getColumnModel().getColumn(0).setMaxWidth(54);
        table.getColumnModel().getColumn(1).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyMedium(12.6f), Theme.INK, SwingConstants.LEFT));
        table.getColumnModel().getColumn(2).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(12f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(3).setCellRenderer(new UiKit.BadgeRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new UiKit.BadgeRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.4f), Theme.INK_FAINT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(0).setCellRenderer(new InitialsRenderer());
        table.getSelectionModel().addListSelectionListener(e -> syncActions());
        card.add(UiKit.scroll(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(12, 0, 0, 0));
        JLabel hint = new JLabel("Select a row to edit or delete an account.");
        hint.setFont(Theme.body(11.2f));
        hint.setForeground(Theme.INK_FAINT);
        actions.add(hint, BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        edit.addActionListener(e -> openDialog(selected()));
        toggle.setVisible(false);
        delete.addActionListener(e -> deleteSelected());
        buttons.add(edit);
        buttons.add(toggle);
        buttons.add(delete);
        actions.add(buttons, BorderLayout.EAST);
        card.add(actions, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
        syncActions();
    }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        model.setRowCount(0);
        String query = search.getText().trim();
        List<UserModel> users = query.isEmpty() ? userService.getAll() : userService.search(query);
        for (UserModel user : users) {
            model.addRow(new Object[]{
                extractInitials(user.getFullName()),
                user.getFullName(),
                user.getUsername(),
                roleBadge(user.getRole()),
                UiKit.badge("Active", Theme.GREEN, Theme.GREEN_TINT),
                user.getId()
            });
        }
        count.setText(users.size() + " accounts");
        syncActions();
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

    private UiKit.Badge roleBadge(Role role) {
        String label = formatRole(role);
        if (role == Role.ADMIN) {
            return UiKit.badge(label, Theme.PINE, Theme.PINE_TINT);
        }
        if (role == Role.PHARMACIST) {
            return UiKit.badge(label, Theme.GREEN, Theme.GREEN_TINT);
        }
        return UiKit.badge(label, Theme.AMBER, Theme.AMBER_TINT);
    }

    private UserModel selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String id = (String) model.getValueAt(row, 5);
        for (UserModel user : userService.getAll()) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    private void syncActions() {
        UserModel user = selected();
        boolean has = user != null;
        edit.setEnabled(has);
        delete.setEnabled(has);
    }

    private void openDialog(UserModel user) {
        UserDialog dialog = new UserDialog(frame, user);
        dialog.setVisible(true);
        reload();
    }

    private void deleteSelected() {
        UserModel user = selected();
        if (user == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(frame,
                "Delete the account for " + user.getFullName() + "?",
                "Delete account", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        boolean deleted = userService.delete(user.getId());
        if (deleted) {
            frame.flash("Account deleted", false);
            reload();
        } else {
            frame.flash("Cannot delete your own active account", true);
        }
    }

    private static class InitialsRenderer implements TableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean hasFocus, int row, int column) {
            return new Initials(value == null ? "" : value.toString(), selected);
        }
    }

    private static class Initials extends JPanel {

        private final String text;

        Initials(String text, boolean selected) {
            this.text = text;
            setOpaque(true);
            setBackground(selected ? Theme.PINE_TINT : Theme.SURFACE);
            setBorder(new EmptyBorder(0, 12, 0, 0));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Theme.quality((Graphics2D) g.create());
            g2.setColor(Theme.PINE_TINT);
            g2.fill(new java.awt.geom.Ellipse2D.Double(12, (getHeight() - 30) / 2.0, 30, 30));
            g2.setColor(Theme.PINE);
            g2.setFont(Theme.bodyBold(11f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 12 + (30 - fm.stringWidth(text)) / 2.0f,
                    (getHeight() - fm.getHeight()) / 2.0f + fm.getAscent());
            g2.dispose();
        }
    }
}