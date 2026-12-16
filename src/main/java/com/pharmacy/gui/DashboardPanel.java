package com.pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import com.pharmacy.inventory.InventoryModel;
import com.pharmacy.inventory.InventoryService;
import com.pharmacy.medicine.MedicineModel;
import com.pharmacy.medicine.MedicineService;
import com.pharmacy.sales.SalesModel;
import com.pharmacy.sales.SalesService;
import com.pharmacy.user.Role;
import com.pharmacy.user.UserModel;
import com.pharmacy.user.UserService;

public class DashboardPanel extends JPanel implements Screen {

    private final UserModel actor;
    private final UserService userService = new UserService();
    private final MedicineService medicineService = new MedicineService();
    private final SalesService salesService = new SalesService();
    private final InventoryService inventoryService = new InventoryService();

    public DashboardPanel(MainFrame frame) {
        this.actor = frame.getUser();
        setOpaque(false);
        setLayout(new BorderLayout());
    }

    @Override
    public void onShow() {
        removeAll();
        add(build(), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JPanel build() {
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;
        body.add(header(), gbc);

        gbc.gridy = 1;
        body.add(tiles(), gbc);

        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.46;
        gbc.insets = new Insets(16, 0, 0, 0);
        body.add(middleRow(), gbc);

        gbc.gridy = 3;
        gbc.weighty = 0.54;
        body.add(bottomCard(), gbc);
        return body;
    }

    private JPanel header() {
        String title = Widgets.greeting() + ", " + Widgets.firstName(actor.getFullName());
        String subtitle = Theme.longDate(LocalDate.now()) + "  -  counter, shelf and ledger at a glance";
        return new Widgets.PageHeader("Overview", title, subtitle);
    }

    private JPanel tiles() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(600, 96));
        row.setMinimumSize(new Dimension(400, 96));
        if (actor.getRole() == Role.Inventory) {
            int deliveries = inventoryService.recordedToday();
            int low = medicineService.lowStock().size();
            int expiring = medicineService.expiringSoon(30).size();
            row.add(new Widgets.StatTile("Deliveries today", String.valueOf(deliveries),
                    "supplies added to the shelves", Theme.PINE, "truck"));
            row.add(new Widgets.StatTile("Below reorder level", String.valueOf(low),
                    "medicines that need a delivery", Theme.AMBER, "alert"));
            row.add(new Widgets.StatTile("Expiring within 30 days", String.valueOf(expiring),
                    "pull these from the shelf", Theme.TERRACOTTA, "clock"));
        } else {
            List<SalesModel> today = salesService.on(LocalDate.now());
            double total = 0;
            int units = 0;
            for (SalesModel sale : today) {
                total += sale.getTotal();
                units += sale.getItemCount();
            }
            int low = medicineService.lowStock().size();
            row.add(new Widgets.StatTile("Today's takings", "EGP " + Theme.money(total),
                    today.size() + " receipts so far", Theme.PINE, "chart"));
            row.add(new Widgets.StatTile("Units sold today", String.valueOf(units),
                    "across " + distinctMedicines(today) + " medicines", Theme.PINE, "pill"));
            row.add(new Widgets.StatTile("Below reorder level", String.valueOf(low),
                    "restock before the shelf empties", Theme.AMBER, "alert"));
        }
        return row;
    }

    private int distinctMedicines(List<SalesModel> sales) {
        List<String> ids = new ArrayList<>();
        for (SalesModel sale : sales) {
            sale.getItems().forEach(item -> {
                if (!ids.contains(item.getMedicineId())) {
                    ids.add(item.getMedicineId());
                }
            });
        }
        return ids.size();
    }

    private JPanel middleRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setMinimumSize(new Dimension(400, 150));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.62;
        row.add(leftCard(), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 16, 0, 0);
        row.add(rightCard(), gbc);
        return row;
    }

    private JPanel leftCard() {
        UiKit.Card card = new UiKit.Card(20, 24, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        if (actor.getRole() == Role.Inventory) {
            card.add(new Widgets.CardTitle("Expiring soon", "next 30 days"), BorderLayout.NORTH);
            card.add(expiryList(), BorderLayout.CENTER);
        } else {
            card.add(new Widgets.CardTitle("Sales, last 7 days", "EGP"), BorderLayout.NORTH);
            Widgets.Bars bars = new Widgets.Bars(Theme.PINE);
            List<Double> values = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            DateTimeFormatter day = DateTimeFormatter.ofPattern("EEE");
            List<SalesModel> all = salesService.getAll();
            double best = 0;
            String bestDay = "-";
            for (int i = 6; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                double total = 0;
                for (SalesModel sale : all) {
                    if (sale.getTimestamp().toLocalDate().equals(date)) {
                        total += sale.getTotal();
                    }
                }
                values.add(total);
                labels.add(date.format(day));
                if (total > best) {
                    best = total;
                    bestDay = date.format(DateTimeFormatter.ofPattern("EEEE"));
                }
            }
            bars.setData(values, labels);
            card.add(bars, BorderLayout.CENTER);
            JLabel footer = new JLabel("Best day: " + bestDay + "  -  EGP " + Theme.money(best));
            footer.setFont(Theme.body(11f));
            footer.setForeground(Theme.INK_FAINT);
            footer.setBorder(new EmptyBorder(8, 0, 0, 0));
            card.add(footer, BorderLayout.SOUTH);
        }
        return card;
    }

    private JPanel expiryList() {
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        List<MedicineModel> soon = medicineService.expiringSoon(30);
        List<MedicineModel> expired = medicineService.expired();
        List<MedicineModel> all = new ArrayList<>(expired);
        all.addAll(soon);
        if (all.isEmpty()) {
            list.add(Widgets.empty("Nothing expires in the next 30 days."));
            return list;
        }
        for (int i = 0; i < Math.min(4, all.size()); i++) {
            MedicineModel medicine = all.get(i);
            list.add(expiryRow(medicine));
            list.add(Widgets.dottedRule());
        }
        return list;
    }

    private JPanel expiryRow(MedicineModel medicine) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(8, 0, 8, 0));
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(medicine.getName());
        name.setFont(Theme.bodyMedium(12.4f));
        name.setForeground(Theme.INK);
        JLabel meta = new JLabel(Theme.date(medicine.getExpiryDate()) + "  -  " + medicine.getQuantity() + " in stock");
        meta.setFont(Theme.body(10.8f));
        meta.setForeground(Theme.INK_FAINT);
        left.add(name);
        left.add(meta);
        row.add(left, BorderLayout.WEST);
        long days = medicine.getDaysToExpiry();
        String text = days < 0 ? "expired" : days + " days";
        row.add(UiKit.tag(text, days < 0 ? Theme.TERRACOTTA : Theme.AMBER,
                days < 0 ? Theme.TERRACOTTA_TINT : Theme.AMBER_TINT), BorderLayout.EAST);
        return row;
    }

    private JPanel rightCard() {
        UiKit.Card card = new UiKit.Card(20, 24, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        card.add(new Widgets.CardTitle("Needs attention", null), BorderLayout.NORTH);
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        int expired = medicineService.expired().size();
        int expiring = medicineService.expiringSoon(30).size();
        int out = 0;
        for (MedicineModel medicine : medicineService.getAll()) {
            if (medicine.isOutOfStock()) {
                out++;
            }
        }
        list.add(new Widgets.AttentionRow(Theme.TERRACOTTA, "Expired stock", "remove from the shelf", String.valueOf(expired)));
        list.add(new Widgets.AttentionRow(Theme.AMBER, "Expiring in 30 days", "sell or return soon", String.valueOf(expiring)));
        list.add(new Widgets.AttentionRow(Theme.TERRACOTTA, "Out of stock", "customers cannot buy", String.valueOf(out)));
        if (actor.getRole() == Role.ADMIN) {
            int totalUsers = userService.getAll().size();
            list.add(new Widgets.AttentionRow(Theme.INK_FAINT, "Active accounts", "staff registered", String.valueOf(totalUsers)));
        } else {
            int low = medicineService.lowStock().size();
            list.add(new Widgets.AttentionRow(Theme.AMBER, "Low stock", "at or below reorder level", String.valueOf(low)));
        }
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private JPanel bottomCard() {
        UiKit.Card card = new UiKit.Card(18, 22, 16, Theme.SURFACE);
        card.setMinimumSize(new Dimension(400, 200));
        card.setLayout(new BorderLayout());
        if (actor.getRole() == Role.Inventory) {
            card.add(new Widgets.CardTitle("Recent deliveries", "last 4"), BorderLayout.NORTH);
            UiKit.TableModel model = new UiKit.TableModel("Reference", "Recorded", "Medicine", "Qty", "By");
            List<InventoryModel> recent = inventoryService.recent(4);
            for (InventoryModel entry : recent) {
                model.addRow(new Object[]{entry.getId(),
                    entry.getTimestamp().format(DateTimeFormatter.ofPattern("dd MMM, HH:mm")),
                    entry.getMedicineName(), "+" + entry.getQuantity(), entry.getRecordedBy()});
            }
            card.add(table(model), BorderLayout.CENTER);
            return card;
        }
        card.add(new Widgets.CardTitle("Latest receipts", "today"), BorderLayout.NORTH);
        UiKit.TableModel model = new UiKit.TableModel("Invoice", "Time", "Cashier", "Customer", "Items", "Total");
        List<SalesModel> all = salesService.getAll();
        for (int i = 0; i < Math.min(4, all.size()); i++) {
            SalesModel sale = all.get(i);
            model.addRow(new Object[]{sale.getId(),
                sale.getTimestamp().format(DateTimeFormatter.ofPattern("dd MMM, HH:mm")),
                sale.getCashier(), sale.getCustomerName(), sale.getItemCount(),
                "EGP " + Theme.money(sale.getTotal())});
        }
        card.add(table(model), BorderLayout.CENTER);
        return card;
    }

    private JScrollPane table(UiKit.TableModel model) {
        JTable table = new JTable(model);
        UiKit.styleTable(table);
        table.setRowHeight(38);
        UiKit.setWidths(table, 110, 150, 130, 210, 70, 140);
        table.getColumnModel().getColumn(0).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyBold(12.2f), Theme.PINE, SwingConstants.LEFT));
        for (int i = 1; i < table.getColumnCount(); i++) {
            Font font = i == table.getColumnCount() - 1 ? Theme.bodyBold(12.2f) : Theme.body(12f);
            int align = i == table.getColumnCount() - 1 ? SwingConstants.RIGHT : SwingConstants.LEFT;
            table.getColumnModel().getColumn(i).setCellRenderer(
                    new UiKit.CellRenderer(font, i == table.getColumnCount() - 1 ? Theme.INK : Theme.INK_SOFT, align));
        }
        return UiKit.scroll(table);
    }
}