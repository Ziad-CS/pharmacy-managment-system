package com.pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import com.pharmacy.medicine.MedicineModel;
import com.pharmacy.reports.ReportsService;
import com.pharmacy.sales.SalesModel;
import com.pharmacy.sales.SalesService;

public class ReportsPanel extends JPanel implements Screen {

    private final MainFrame frame;
    private final ReportsService reportsService = new ReportsService();
    private final SalesService salesService = new SalesService();
    private final UiKit.Field dateField = new UiKit.Field("yyyy-mm-dd");
    private final JPanel views = new JPanel(new CardLayout());
    private final UiKit.Segmented tabs = new UiKit.Segmented(
            new String[]{"Sales report", "Inventory report"}, 0, this::switchView);

    private final JLabel totalValue = new JLabel("EGP 0.00");
    private final JLabel receiptsValue = new JLabel("0");
    private final JLabel unitsValue = new JLabel("0");
    private final Widgets.Bars bars = new Widgets.Bars(Theme.PINE);
    private final UiKit.TableModel salesModel = new UiKit.TableModel("Invoice", "Time", "Cashier", "Customer", "Items", "Total");
    private final JTable salesTable = new JTable(salesModel);
    private final JPanel detail = new JPanel();

    private final JLabel stockValue = new JLabel("EGP 0.00");
    private final JLabel lowValue = new JLabel("0");
    private final JLabel expiryValue = new JLabel("0");
    private final UiKit.TableModel stockModel = new UiKit.TableModel("", "Medicine", "On hand", "Reorder", "Value", "Expires", "Status");
    private final JTable stockTable = new JTable(stockModel);

    public ReportsPanel(MainFrame frame) {
        this.frame = frame;
        dateField.setText(LocalDate.now().toString());
        dateField.setPreferredSize(new Dimension(150, 38));
        setOpaque(false);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        UiKit.Btn run = new UiKit.Btn("Run report", UiKit.Kind.SECONDARY, "refresh");
        run.addActionListener(e -> refreshAll());
        dateField.setPreferredSize(new Dimension(150, 38));
        JPanel dateHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        dateHolder.setOpaque(false);
        dateHolder.add(dateField);
        dateHolder.add(run);
        add(new Widgets.PageHeader("Module 04  -  Reports", "Reports",
                "Daily takings with transaction detail, plus the stock and expiry picture.", dateHolder),
                BorderLayout.NORTH);

        JPanel tabRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabRow.setOpaque(false);
        tabRow.setBorder(new EmptyBorder(0, 0, 14, 0));
        tabRow.add(tabs);

        views.setOpaque(false);
        views.add(salesView(), "sales");
        views.add(stockView(), "stock");

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(tabRow, BorderLayout.NORTH);
        body.add(views, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private void switchView() {
        showView(tabs.getActive() == 0 ? "sales" : "stock");
    }

    private void showView(String name) {
        CardLayout layout = (CardLayout) views.getLayout();
        layout.show(views, name);
    }

    private JPanel salesView() {
        JPanel view = new JPanel(new GridBagLayout());
        view.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;
        view.add(tiles(), gbc);

        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0;
        gbc.insets = new Insets(16, 0, 0, 0);
        JPanel chart = chartCard();
        chart.setPreferredSize(new Dimension(600, 178));
        chart.setMinimumSize(new Dimension(400, 172));
        view.add(chart, gbc);

        gbc.gridy = 2;
        gbc.weighty = 1;
        view.add(transactionsCard(), gbc);
        return view;
    }

    private JPanel tiles() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(600, 96));
        row.setMinimumSize(new Dimension(400, 96));
        row.add(tile("Takings", totalValue, "for the chosen day", Theme.PINE, "chart"));
        row.add(tile("Receipts", receiptsValue, "transactions issued", Theme.PINE, "receipt"));
        row.add(tile("Units sold", unitsValue, "items handed over", Theme.AMBER, "pill"));
        return row;
    }

    private JPanel tile(String label, JLabel value, String note, Color accent, String icon) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = Theme.quality((java.awt.Graphics2D) g.create());
                Theme.card(g2, 0, 0, getWidth(), getHeight() - 2, 16, Theme.SURFACE, Theme.LINE);
                Theme.tracked(g2, label.toUpperCase(), 22, 27, Theme.bodyBold(9.2f), Theme.INK_FAINT, 1.4f);
                g2.setFont(Theme.body(11f));
                g2.setColor(Theme.INK_SOFT);
                g2.drawString(note, 22, 82);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 26));
                g2.fill(new java.awt.geom.Ellipse2D.Double(getWidth() - 52, 16, 32, 32));
                g2.translate(getWidth() - 44, 24);
                Icons.paint(g2, icon, 16, accent);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setLayout(null);
        value.setFont(Theme.display(25));
        value.setForeground(Theme.INK);
        value.setBounds(20, 36, 260, 34);
        panel.add(value);
        return panel;
    }

    private JPanel chartCard() {
        UiKit.Card card = new UiKit.Card(18, 22, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        card.add(new Widgets.CardTitle("Last 7 days", "EGP per day"), BorderLayout.NORTH);
        card.add(bars, BorderLayout.CENTER);
        return card;
    }

    private JPanel transactionsCard() {
        UiKit.Card card = new UiKit.Card(18, 22, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        card.add(new Widgets.CardTitle("Transactions", "selected day"), BorderLayout.NORTH);

        UiKit.styleTable(salesTable);
        salesTable.setRowHeight(44);
        UiKit.setWidths(salesTable, 110, 80, 130, 200, 70, 130);
        salesTable.getColumnModel().getColumn(0).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyBold(11.8f), Theme.PINE, SwingConstants.LEFT));
        for (int i = 1; i < 5; i++) {
            salesTable.getColumnModel().getColumn(i).setCellRenderer(
                    new UiKit.CellRenderer(Theme.body(11.6f), Theme.INK_SOFT, SwingConstants.LEFT));
        }
        salesTable.getColumnModel().getColumn(5).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyBold(11.8f), Theme.INK, SwingConstants.RIGHT));
        salesTable.getSelectionModel().addListSelectionListener(e -> showDetail());

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.setMinimumSize(new Dimension(200, 120));
        holder.add(UiKit.scroll(salesTable), BorderLayout.CENTER);
        card.add(holder, BorderLayout.CENTER);

        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(260, 100));
        side.setBorder(new EmptyBorder(0, 16, 0, 0));
        detail.setOpaque(false);
        detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
        side.add(detail);
        card.add(side, BorderLayout.EAST);
        return card;
    }

    private JPanel stockView() {
        JPanel view = new JPanel(new GridBagLayout());
        view.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(600, 96));
        row.setMinimumSize(new Dimension(400, 96));
        row.add(tile("Stock value", stockValue, "at selling price", Theme.PINE, "box"));
        row.add(tile("Below reorder", lowValue, "medicines to restock", Theme.AMBER, "alert"));
        row.add(tile("Expiring in 90 days", expiryValue, "including expired", Theme.TERRACOTTA, "clock"));
        view.add(row, gbc);

        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.insets = new Insets(16, 0, 0, 0);
        UiKit.Card card = new UiKit.Card(18, 22, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        card.add(new Widgets.CardTitle("Available quantities", "all medicines"), BorderLayout.NORTH);
        UiKit.styleTable(stockTable);
        stockTable.setRowHeight(50);
        UiKit.setWidths(stockTable, 52, 240, 90, 90, 120, 130, 130);
        stockTable.getColumnModel().getColumn(0).setPreferredWidth(52);
        stockTable.getColumnModel().getColumn(0).setMaxWidth(52);
        stockTable.getColumnModel().getColumn(0).setCellRenderer(new UiKit.ImageRenderer(34));
        stockTable.getColumnModel().getColumn(1).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyMedium(12.2f), Theme.INK, SwingConstants.LEFT));
        for (int i = 2; i < 6; i++) {
            stockTable.getColumnModel().getColumn(i).setCellRenderer(
                    new UiKit.CellRenderer(Theme.body(11.6f), Theme.INK_SOFT, SwingConstants.LEFT));
        }
        stockTable.getColumnModel().getColumn(6).setCellRenderer(new UiKit.BadgeRenderer());
        card.add(UiKit.scroll(stockTable), BorderLayout.CENTER);
        view.add(card, gbc);
        return view;
    }

    @Override
    public void onShow() {
        showView("sales");
        refreshAll();
    }

    private LocalDate chosenDate() {
        try {
            return LocalDate.parse(dateField.getText().trim());
        } catch (RuntimeException e) {
            return LocalDate.now();
        }
    }

    private void refreshAll() {
        try {
            LocalDate date = chosenDate();
            List<SalesModel> sales = reportsService.salesOn(date);
            double total = 0;
            int units = 0;
            salesModel.setRowCount(0);
            for (SalesModel sale : sales) {
                total += sale.getTotal();
                units += sale.getItemCount();
                salesModel.addRow(new Object[]{
                    sale.getId(),
                    sale.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm")),
                    sale.getCashier(),
                    sale.getCustomerName(),
                    String.valueOf(sale.getItemCount()),
                    "EGP " + Theme.money(sale.getTotal())
                });
            }
            totalValue.setText("EGP " + Theme.money(total));
            receiptsValue.setText(String.valueOf(sales.size()));
            unitsValue.setText(String.valueOf(units));

            List<Double> values = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            Map<LocalDate, Double> totals = reportsService.totalsForLastDays(7);
            for (int i = 6; i >= 0; i--) {
                LocalDate day = LocalDate.now().minusDays(i);
                values.add(totals.getOrDefault(day, 0.0));
                labels.add(day.format(DateTimeFormatter.ofPattern("EEE")));
            }
            bars.setData(values, labels);

            stockModel.setRowCount(0);
            List<MedicineModel> medicines = reportsService.stockReport();
            for (MedicineModel medicine : medicines) {
                stockModel.addRow(new Object[]{
                    Images.forCategory(medicine.getCategory()),
                    medicine.getName(),
                    String.valueOf(medicine.getQuantity()),
                    String.valueOf(medicine.getReorderLevel()),
                    "EGP " + Theme.money(medicine.getPrice() * medicine.getQuantity()),
                    Theme.date(medicine.getExpiryDate()),
                    statusOf(medicine)
                });
            }
            stockValue.setText("EGP " + Theme.money(reportsService.stockValue()));
            lowValue.setText(String.valueOf(reportsService.lowStock().size()));
            expiryValue.setText(String.valueOf(reportsService.expiryRisk(90).size()));
            showDetail();
        } catch (SecurityException e) {
            frame.flash(e.getMessage(), true);
        }
    }

    private UiKit.Badge statusOf(MedicineModel medicine) {
        if (medicine.isExpired()) {
            return UiKit.badge("Expired", Theme.TERRACOTTA, Theme.TERRACOTTA_TINT);
        }
        if (medicine.isOutOfStock()) {
            return UiKit.badge("Out of stock", Theme.TERRACOTTA, Theme.TERRACOTTA_TINT);
        }
        if (medicine.isLowStock()) {
            return UiKit.badge("Low stock", Theme.AMBER, Theme.AMBER_TINT);
        }
        return UiKit.badge("In stock", Theme.GREEN, Theme.GREEN_TINT);
    }

    private void showDetail() {
        detail.removeAll();
        int row = salesTable.getSelectedRow();
        if (row < 0) {
            detail.add(Widgets.muted("Select a transaction to see its items."));
        } else {
            String id = (String) salesModel.getValueAt(row, 0);
            SalesModel sale = salesService.findById(id);
            if (sale != null) {
                JLabel eyebrow = UiKit.eyebrow("Transaction");
                eyebrow.setAlignmentX(LEFT_ALIGNMENT);
                JLabel invoice = new JLabel(sale.getId());
                invoice.setFont(Theme.displaySemi(17));
                invoice.setForeground(Theme.INK);
                invoice.setAlignmentX(LEFT_ALIGNMENT);
                detail.add(eyebrow);
                detail.add(Box.createRigidArea(new Dimension(0, 6)));
                detail.add(invoice);
                detail.add(Box.createRigidArea(new Dimension(0, 10)));
                for (SalesModel.SaleItem item : sale.getItems()) {
                    JLabel line = new JLabel(item.getQuantity() + " x " + item.getMedicineName());
                    line.setFont(Theme.body(11.4f));
                    line.setForeground(Theme.INK_SOFT);
                    line.setAlignmentX(LEFT_ALIGNMENT);
                    detail.add(line);
                }
                detail.add(Box.createRigidArea(new Dimension(0, 10)));
                JLabel total = new JLabel("EGP " + Theme.money(sale.getTotal()));
                total.setFont(Theme.displaySemi(16));
                total.setForeground(Theme.PINE);
                total.setAlignmentX(LEFT_ALIGNMENT);
                detail.add(total);
            }
        }
        detail.revalidate();
        detail.repaint();
    }
}