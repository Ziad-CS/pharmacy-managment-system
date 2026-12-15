package com.pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import model.Medicine;
import model.Role;
import model.User;
import service.ServiceException;
import service.Services;

public class MedicinesPanel extends JPanel implements Screen {

    private final MainFrame frame;
    private final User actor;
    private final UiKit.TableModel model = new UiKit.TableModel("", "Medicine", "Code", "Category", "Price", "Stock", "Expiry", "Status");
    private final JTable table = new JTable(model);
    private final UiKit.SearchField search = new UiKit.SearchField("Search by name or code");
    private final JLabel count = new JLabel(" ");
    private final UiKit.Select<String> filter;
    private final UiKit.Btn edit = new UiKit.Btn("Edit", UiKit.Kind.SECONDARY, "edit");
    private final UiKit.Btn delete = new UiKit.Btn("Delete", UiKit.Kind.DANGER, "trash");

    public MedicinesPanel(MainFrame frame) {
        this.frame = frame;
        this.actor = frame.getUser();
        List<String> categories = new ArrayList<>();
        categories.add("All categories");
        for (String category : service.MedicineService.CATEGORIES) {
            categories.add(category);
        }
        filter = new UiKit.Select<>(categories, "All categories", this::reload);
        filter.setPreferredSize(new Dimension(190, 40));
        setOpaque(false);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        boolean admin = actor.getRole() == Role.ADMIN;
        List<javax.swing.JComponent> actions = new ArrayList<>();
        if (admin) {
            UiKit.Btn create = new UiKit.Btn("New medicine", UiKit.Kind.PRIMARY, "plus");
            create.addActionListener(e -> {
                new MedicineDialog(frame, null).setVisible(true);
                reload();
            });
            actions.add(create);
        }
        String subtitle = admin
                ? "The catalogue behind every sale: prices, categories, stock and expiry dates."
                : "Read-only view of the catalogue, prices and stock on the shelf.";
        add(new Widgets.PageHeader("Catalogue", "Medicines", subtitle,
                actions.toArray(new javax.swing.JComponent[0])), BorderLayout.NORTH);

        UiKit.Card card = new UiKit.Card(16, 22, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(0, 0, 12, 0));
        search.setPreferredSize(new Dimension(300, 40));
        search.addCaretListener(e -> reload());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(search);
        left.add(filter);
        toolbar.add(left, BorderLayout.WEST);
        count.setFont(Theme.body(11.4f));
        count.setForeground(Theme.INK_FAINT);
        toolbar.add(count, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        UiKit.styleTable(table);
        table.setRowHeight(56);
        UiKit.setWidths(table, 56, 270, 120, 160, 120, 90, 130, 130);
        table.getColumnModel().getColumn(0).setPreferredWidth(56);
        table.getColumnModel().getColumn(0).setMaxWidth(56);
        table.getColumnModel().getColumn(0).setCellRenderer(new UiKit.ImageRenderer(36));
        table.getColumnModel().getColumn(1).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyMedium(12.6f), Theme.INK, SwingConstants.LEFT));
        table.getColumnModel().getColumn(2).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.6f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(3).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.8f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(4).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyBold(12.2f), Theme.INK, SwingConstants.LEFT));
        table.getColumnModel().getColumn(5).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(12f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(6).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.8f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(7).setCellRenderer(new UiKit.BadgeRenderer());
        table.getSelectionModel().addListSelectionListener(e -> syncActions());
        card.add(UiKit.scroll(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 0, 0, 0));
        JLabel hint = new JLabel(admin
                ? "Expired stock is blocked at the till. Low stock is flagged at the reorder level."
                : "Ask an administrator to change a price or add a medicine.");
        hint.setFont(Theme.body(11.2f));
        hint.setForeground(Theme.INK_FAINT);
        footer.add(hint, BorderLayout.WEST);
        if (admin) {
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            buttons.setOpaque(false);
            edit.addActionListener(e -> {
                Medicine medicine = selected();
                if (medicine != null) {
                    new MedicineDialog(frame, medicine).setVisible(true);
                    reload();
                }
            });
            delete.addActionListener(e -> deleteSelected());
            buttons.add(edit);
            buttons.add(delete);
            footer.add(buttons, BorderLayout.EAST);
        }
        card.add(footer, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
        syncActions();
    }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        model.setRowCount(0);
        String chosen = filter.getValue();
        List<Medicine> medicines = Services.MEDICINES.search(actor, search.getText());
        int shown = 0;
        for (Medicine medicine : medicines) {
            if (chosen != null && !"All categories".equals(chosen)
                    && !chosen.equals(medicine.getCategory())) {
                continue;
            }
            shown++;
            model.addRow(new Object[]{
                Images.forCategory(medicine.getCategory()),
                medicine.getName(),
                medicine.getCode(),
                medicine.getCategory(),
                "EGP " + Theme.money(medicine.getPrice()),
                String.valueOf(medicine.getQuantity()),
                Theme.date(medicine.getExpiryDate()),
                statusOf(medicine)
            });
        }
        count.setText(shown + " medicines  -  "
                + Services.MEDICINES.lowStock(actor).size() + " below reorder level");
        syncActions();
    }

    private UiKit.Badge statusOf(Medicine medicine) {
        if (medicine.isExpired()) {
            return UiKit.badge("Expired", Theme.TERRACOTTA, Theme.TERRACOTTA_TINT);
        }
        if (medicine.isOutOfStock()) {
            return UiKit.badge("Out of stock", Theme.TERRACOTTA, Theme.TERRACOTTA_TINT);
        }
        if (medicine.isLowStock()) {
            return UiKit.badge("Low stock", Theme.AMBER, Theme.AMBER_TINT);
        }
        if (medicine.isExpiringSoon(30)) {
            return UiKit.badge("Expiring", Theme.AMBER, Theme.AMBER_TINT);
        }
        return UiKit.badge("In stock", Theme.GREEN, Theme.GREEN_TINT);
    }

    private Medicine selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String code = (String) model.getValueAt(row, 2);
        return Services.MEDICINES.byCode(code);
    }

    private void syncActions() {
        boolean has = selected() != null;
        edit.setEnabled(has);
        delete.setEnabled(has);
    }

    private void deleteSelected() {
        Medicine medicine = selected();
        if (medicine == null) {
            return;
        }
        int answer = javax.swing.JOptionPane.showConfirmDialog(frame,
                "Remove " + medicine.getName() + " from the catalogue?",
                "Delete medicine", javax.swing.JOptionPane.YES_NO_OPTION);
        if (answer != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Services.MEDICINES.delete(actor, medicine);
            frame.flash("Medicine removed", false);
            reload();
        } catch (ServiceException e) {
            frame.flash(e.getMessage(), true);
        }
    }
}
