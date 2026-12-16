package com.pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import com.pharmacy.medicine.MedicineModel;
import com.pharmacy.medicine.MedicineService;
import com.pharmacy.sales.SalesModel;
import com.pharmacy.sales.SalesService;

public class SalesPanel extends JPanel implements Screen {

    private final MainFrame frame;
    private final MedicineService medicineService = new MedicineService();
    private final SalesService salesService = new SalesService();
    private final UiKit.TableModel model = new UiKit.TableModel("", "Medicine", "Code", "Price", "Stock");
    private final JTable table = new JTable(model);
    private final UiKit.SearchField search = new UiKit.SearchField("Search by name or code");
    private final JLabel count = new JLabel(" ");
    private final UiKit.Field customer = new UiKit.Field("Walk-in customer");
    private final JPanel basket = new JPanel();
    private final JLabel totalValue = new JLabel("EGP 0.00");
    private final JLabel itemsValue = new JLabel("0 items");
    private final List<SalesModel.SaleItem> cart = new ArrayList<>();

    public SalesPanel(MainFrame frame) {
        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        UiKit.Btn clear = new UiKit.Btn("Clear basket", UiKit.Kind.SECONDARY, "close");
        clear.addActionListener(e -> {
            cart.clear();
            refreshBasket();
        });
        add(new Widgets.PageHeader("Module 02  -  Pharmacist", "Point of sale",
                "Pick medicines, set the quantities, then issue the receipt. Stock drops on completion.",
                clear), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.58;
        body.add(catalogueCard(), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 16, 0, 0);
        body.add(basketCard(), gbc);
        add(body, BorderLayout.CENTER);
    }

    private JPanel catalogueCard() {
        UiKit.Card card = new UiKit.Card(16, 22, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        card.add(new Widgets.CardTitle("Catalogue", "double-click a row to add it"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(0, 0, 10, 0));
        search.setPreferredSize(new Dimension(280, 40));
        search.addCaretListener(e -> reloadCatalogue());
        toolbar.add(search, BorderLayout.WEST);
        count.setFont(Theme.body(11.2f));
        count.setForeground(Theme.INK_FAINT);
        toolbar.add(count, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        UiKit.styleTable(table);
        table.setRowHeight(52);
        UiKit.setWidths(table, 52, 250, 110, 110, 130);
        table.getColumnModel().getColumn(0).setPreferredWidth(52);
        table.getColumnModel().getColumn(0).setMaxWidth(52);
        table.getColumnModel().getColumn(0).setCellRenderer(new UiKit.ImageRenderer(34));
        table.getColumnModel().getColumn(1).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyMedium(12.4f), Theme.INK, SwingConstants.LEFT));
        table.getColumnModel().getColumn(2).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.4f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(3).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyBold(12f), Theme.INK, SwingConstants.LEFT));
        table.getColumnModel().getColumn(4).setCellRenderer(new UiKit.BadgeRenderer());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addSelected();
                }
            }
        });

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(UiKit.scroll(table), BorderLayout.CENTER);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 0, 0, 0));
        UiKit.Btn add = new UiKit.Btn("Add selected to basket", UiKit.Kind.SECONDARY, "plus");
        add.addActionListener(e -> addSelected());
        footer.add(add);
        holder.add(footer, BorderLayout.SOUTH);
        card.add(holder, BorderLayout.CENTER);
        return card;
    }

    private JPanel basketCard() {
        UiKit.Card card = new UiKit.Card(16, 22, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        card.add(new Widgets.CardTitle("Basket", "this sale"), BorderLayout.NORTH);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(0, 0, 12, 0));
        Widgets.FieldLabel label = new Widgets.FieldLabel("Customer");
        top.add(label, BorderLayout.NORTH);
        customer.setPreferredSize(new Dimension(200, 40));
        JPanel fieldHolder = new JPanel(new BorderLayout());
        fieldHolder.setOpaque(false);
        fieldHolder.setBorder(new EmptyBorder(6, 0, 0, 0));
        fieldHolder.add(customer, BorderLayout.CENTER);
        top.add(fieldHolder, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        basket.setOpaque(false);
        basket.setLayout(new BoxLayout(basket, BoxLayout.Y_AXIS));
        JScrollPane pane = new JScrollPane(basket);
        pane.setBorder(null);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.getVerticalScrollBar().setUI(new UiKit.SlimBar());
        pane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 10));
        card.add(pane, BorderLayout.CENTER);

        JPanel summary = new JPanel();
        summary.setOpaque(false);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.add(Widgets.dottedRule());
        summary.add(Box.createRigidArea(new Dimension(0, 12)));
        JPanel line = new JPanel(new BorderLayout());
        line.setOpaque(false);
        line.setAlignmentX(LEFT_ALIGNMENT);
        line.setMaximumSize(new Dimension(2000, 26));
        itemsValue.setFont(Theme.body(11.6f));
        itemsValue.setForeground(Theme.INK_SOFT);
        JLabel totalCaption = new JLabel("TOTAL");
        totalCaption.setFont(Theme.bodyBold(9.4f));
        totalCaption.setForeground(Theme.INK_FAINT);
        line.add(itemsValue, BorderLayout.WEST);
        line.add(totalCaption, BorderLayout.EAST);
        summary.add(line);
        summary.add(Box.createRigidArea(new Dimension(0, 2)));
        totalValue.setFont(Theme.display(30));
        totalValue.setForeground(Theme.INK);
        totalValue.setAlignmentX(LEFT_ALIGNMENT);
        summary.add(totalValue);
        summary.add(Box.createRigidArea(new Dimension(0, 14)));
        UiKit.Btn complete = new UiKit.Btn("Complete sale", UiKit.Kind.PRIMARY, "check");
        complete.setAlignmentX(LEFT_ALIGNMENT);
        complete.setMaximumSize(new Dimension(2000, 44));
        complete.setPreferredSize(new Dimension(200, 44));
        complete.addActionListener(e -> completeSale());
        summary.add(complete);
        card.add(summary, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void onShow() {
        reloadCatalogue();
        refreshBasket();
    }

    private void reloadCatalogue() {
        model.setRowCount(0);
        List<MedicineModel> medicines = medicineService.search(search.getText());
        for (MedicineModel medicine : medicines) {
            String stock;
            if (medicine.isOutOfStock()) {
                stock = "Out of stock";
            } else if (medicine.isLowStock()) {
                stock = medicine.getQuantity() + " left";
            } else {
                stock = medicine.getQuantity() + " in stock";
            }
            model.addRow(new Object[]{
                Images.forCategory(medicine.getCategory()),
                medicine.getName(),
                medicine.getCode(),
                "EGP " + Theme.money(medicine.getPrice()),
                medicine.isExpired()
                        ? UiKit.badge("Expired", Theme.TERRACOTTA, Theme.TERRACOTTA_TINT)
                        : medicine.isOutOfStock()
                                ? UiKit.badge(stock, Theme.TERRACOTTA, Theme.TERRACOTTA_TINT)
                                : medicine.isLowStock()
                                        ? UiKit.badge(stock, Theme.AMBER, Theme.AMBER_TINT)
                                        : UiKit.badge(stock, Theme.GREEN, Theme.GREEN_TINT)
            });
        }
        count.setText(medicines.size() + " medicines");
    }

    private void addSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            frame.flash("Pick a medicine from the catalogue first", true);
            return;
        }
        String code = (String) model.getValueAt(row, 2);
        MedicineModel medicine = medicineService.findByCode(code);
        if (medicine == null) {
            return;
        }
        if (medicine.isExpired()) {
            frame.flash(medicine.getName() + " is expired and cannot be sold", true);
            return;
        }
        SalesModel.SaleItem existing = null;
        for (SalesModel.SaleItem item : cart) {
            if (item.getMedicineId().equals(medicine.getId())) {
                existing = item;
            }
        }
        int inCart = existing == null ? 0 : existing.getQuantity();
        if (inCart + 1 > medicine.getQuantity()) {
            frame.flash("Only " + medicine.getQuantity() + " of " + medicine.getName() + " in stock", true);
            return;
        }
        if (existing == null) {
            cart.add(new SalesModel.SaleItem(medicine.getId(), medicine.getName(), medicine.getPrice(), 1));
        } else {
            existing.setQuantity(existing.getQuantity() + 1);
        }
        refreshBasket();
    }

    private void changeQuantity(SalesModel.SaleItem item, int delta) {
        MedicineModel medicine = medicineService.findById(item.getMedicineId());
        int stock = medicine == null ? 0 : medicine.getQuantity();
        int next = item.getQuantity() + delta;
        if (next <= 0) {
            cart.remove(item);
        } else if (next > stock) {
            frame.flash("Only " + stock + " of " + item.getMedicineName() + " in stock", true);
            return;
        } else {
            item.setQuantity(next);
        }
        refreshBasket();
    }

    private void refreshBasket() {
        basket.removeAll();
        if (cart.isEmpty()) {
            basket.add(Box.createRigidArea(new Dimension(0, 20)));
            JLabel hint = new JLabel("The basket is empty.");
            hint.setFont(Theme.body(12f));
            hint.setForeground(Theme.INK_FAINT);
            hint.setAlignmentX(LEFT_ALIGNMENT);
            basket.add(hint);
            JLabel hint2 = new JLabel("Add medicines from the catalogue on the left.");
            hint2.setFont(Theme.body(11.4f));
            hint2.setForeground(Theme.INK_FAINT);
            hint2.setAlignmentX(LEFT_ALIGNMENT);
            basket.add(hint2);
        } else {
            for (SalesModel.SaleItem item : new ArrayList<>(cart)) {
                basket.add(basketRow(item));
                basket.add(Box.createRigidArea(new Dimension(0, 6)));
            }
        }
        int units = 0;
        double total = 0;
        for (SalesModel.SaleItem item : cart) {
            units += item.getQuantity();
            total += item.getLineTotal();
        }
        itemsValue.setText(units + (units == 1 ? " item" : " items"));
        totalValue.setText("EGP " + Theme.money(total));
        basket.revalidate();
        basket.repaint();
    }

    private JPanel basketRow(SalesModel.SaleItem item) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(2000, 56));
        row.setBorder(new EmptyBorder(4, 0, 4, 0));

        JLabel thumb = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                MedicineModel medicine = medicineService.findById(item.getMedicineId());
                java.awt.image.BufferedImage image = Images.thumb(
                        Images.forCategory(medicine == null ? "Other" : medicine.getCategory()), 36, 9);
                if (image != null) {
                    g.drawImage(image, 0, (getHeight() - 36) / 2, null);
                }
            }
        };
        thumb.setPreferredSize(new Dimension(36, 36));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(item.getMedicineName());
        name.setFont(Theme.bodyMedium(12f));
        name.setForeground(Theme.INK);
        JLabel price = new JLabel("EGP " + Theme.money(item.getUnitPrice()) + " each");
        price.setFont(Theme.body(10.8f));
        price.setForeground(Theme.INK_FAINT);
        text.add(name);
        text.add(price);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        StepButton minus = new StepButton("-");
        minus.addActionListener(e -> changeQuantity(item, -1));
        JLabel qty = new JLabel(String.valueOf(item.getQuantity()));
        qty.setFont(Theme.bodyBold(12.2f));
        qty.setForeground(Theme.INK);
        qty.setPreferredSize(new Dimension(18, 24));
        qty.setHorizontalAlignment(SwingConstants.CENTER);
        StepButton plus = new StepButton("+");
        plus.addActionListener(e -> changeQuantity(item, 1));
        JLabel line = new JLabel("EGP " + Theme.money(item.getLineTotal()));
        line.setFont(Theme.bodyBold(12f));
        line.setForeground(Theme.INK);
        line.setPreferredSize(new Dimension(72, 24));
        line.setHorizontalAlignment(SwingConstants.RIGHT);
        UiKit.IconBtn remove = new UiKit.IconBtn("close", Theme.INK_FAINT);
        remove.setPreferredSize(new Dimension(24, 24));
        remove.addActionListener(e -> {
            cart.remove(item);
            refreshBasket();
        });
        right.add(minus);
        right.add(qty);
        right.add(plus);
        right.add(line);
        right.add(remove);

        row.add(thumb, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private void completeSale() {
        if (cart.isEmpty()) {
            frame.flash("Add at least one medicine to the basket", true);
            return;
        }
        try {
            SalesModel sale = salesService.createSale(customer.getText(), new ArrayList<>(cart));
            cart.clear();
            customer.setText("");
            refreshBasket();
            reloadCatalogue();
            frame.flash("Sale " + sale.getId() + " completed", false);
            new ReceiptDialog(frame, salesService.receipt(sale), sale.getId()).setVisible(true);
        } catch (SecurityException | IllegalArgumentException | IllegalStateException e) {
            frame.flash(e.getMessage(), true);
        }
    }

    private static class StepButton extends javax.swing.JButton {

        private boolean hover;

        StepButton(String text) {
            super(text);
            setPreferredSize(new Dimension(24, 24));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(Theme.bodyBold(13f));
            setForeground(Theme.INK_SOFT);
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
            g2.setColor(hover ? Theme.SURFACE_ALT : Theme.SURFACE);
            g2.fill(Theme.round(0.5, 0.5, getWidth() - 1, getHeight() - 1, 7));
            g2.setColor(Theme.LINE);
            g2.draw(Theme.round(0.5, 0.5, getWidth() - 1, getHeight() - 1, 7));
            g2.setFont(getFont());
            g2.setColor(Theme.INK);
            FontMetrics fm = g2.getFontMetrics();
            String text = getText();
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}