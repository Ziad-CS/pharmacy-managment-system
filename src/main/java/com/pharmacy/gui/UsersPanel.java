package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import model.Role;
import model.User;
import service.ServiceException;
import service.Services;

public class UsersPanel extends JPanel implements Screen {

    private final MainFrame frame;
    private final User actor;
    private final UiKit.TableModel model = new UiKit.TableModel("", "Name", "Username", "Role", "Status", "ID");
    private final JTable table = new JTable(model);
    private final UiKit.SearchField search = new UiKit.SearchField("Search by name, username or role");
    private final JLabel count = new JLabel(" ");
    private final UiKit.Btn edit = new UiKit.Btn("Edit", UiKit.Kind.SECONDARY, "edit");
    private final UiKit.Btn toggle = new UiKit.Btn("Disable", UiKit.Kind.SECONDARY);
    private final UiKit.Btn delete = new UiKit.Btn("Delete", UiKit.Kind.DANGER, "trash");

    public UsersPanel(MainFrame frame) {
        this.frame = frame;
        this.actor = frame.getUser();
        setOpaque(false);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        UiKit.Btn create = new UiKit.Btn("New account", UiKit.Kind.PRIMARY, "plus");
        create.addActionListener(e -> openDialog(null));
        add(new Widgets.PageHeader("Module 01  -  Administrative", "User accounts",
                "Add, edit, disable or remove the pharmacists and employees who sign in.", create),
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
        JLabel hint = new JLabel("Select a row to edit, disable or delete an account.");
        hint.setFont(Theme.body(11.2f));
        hint.setForeground(Theme.INK_FAINT);
        actions.add(hint, BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        edit.addActionListener(e -> openDialog(selected()));
        toggle.addActionListener(e -> toggleActive());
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
        List<User> users = Services.USERS.search(actor, search.getText());
        for (User user : users) {
            model.addRow(new Object[]{
                user.getInitials(),
                user.getFullName(),
                user.getUsername(),
                roleBadge(user.getRole()),
                user.isActive()
                        ? UiKit.badge("Active", Theme.GREEN, Theme.GREEN_TINT)
                        : UiKit.badge("Disabled", Theme.INK_FAINT, Theme.SURFACE_ALT),
                user.getId()
            });
        }
        int active = 0;
        for (User user : users) {
            if (user.isActive()) {
                active++;
            }
        }
        count.setText(users.size() + " accounts  -  " + active + " active");
        syncActions();
    }

    private UiKit.Badge roleBadge(Role role) {
        if (role == Role.ADMIN) {
            return UiKit.badge(role.getLabel(), Theme.PINE, Theme.PINE_TINT);
        }
        if (role == Role.PHARMACIST) {
            return UiKit.badge(role.getLabel(), Theme.GREEN, Theme.GREEN_TINT);
        }
        return UiKit.badge(role.getLabel(), Theme.AMBER, Theme.AMBER_TINT);
    }

    private User selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String id = (String) model.getValueAt(row, 5);
        for (User user : Services.USERS.list(actor)) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    private void syncActions() {
        User user = selected();
        boolean has = user != null;
        edit.setEnabled(has);
        toggle.setEnabled(has);
        delete.setEnabled(has);
        if (has) {
            toggle.setText(user.isActive() ? "Disable" : "Enable");
            toggle.setPreferredSize(new Dimension(
                    toggle.getFontMetrics(toggle.getFont()).stringWidth(toggle.getText()) + 40, 38));
        }
    }

    private void openDialog(User user) {
        UserDialog dialog = new UserDialog(frame, user);
        dialog.setVisible(true);
        reload();
    }

    private void toggleActive() {
        User user = selected();
        if (user == null) {
            return;
        }
        try {
            Services.USERS.setActive(actor, user, !user.isActive());
            frame.flash(user.isActive() ? "Account disabled" : "Account enabled", false);
            reload();
        } catch (ServiceException e) {
            frame.flash(e.getMessage(), true);
        }
    }

    private void deleteSelected() {
        User user = selected();
        if (user == null) {
            return;
        }
        int answer = javax.swing.JOptionPane.showConfirmDialog(frame,
                "Delete the account for " + user.getFullName() + "?",
                "Delete account", javax.swing.JOptionPane.YES_NO_OPTION);
        if (answer != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Services.USERS.delete(actor, user);
            frame.flash("Account deleted", false);
            reload();
        } catch (ServiceException e) {
            frame.flash(e.getMessage(), true);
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
