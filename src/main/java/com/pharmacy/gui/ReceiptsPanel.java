package com.pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import com.pharmacy.sales.SalesModel;
import com.pharmacy.sales.SalesService;
import com.pharmacy.user.UserModel;

public class ReceiptsPanel extends JPanel implements Screen {

    private final MainFrame frame;
    private final UserModel actor;
    private final SalesService salesService = new SalesService();
    private final UiKit.TableModel model = new UiKit.TableModel("Invoice", "When", "Customer", "Items", "Total");
    private final JTable table = new JTable(model);
    private final JLabel todayTotal = new JLabel(" ");
    private final JPanel preview = new JPanel();
    private SalesModel current;

    public ReceiptsPanel(MainFrame frame) {
        this.frame = frame;
        this.actor = frame.getUser();
        setOpaque(false);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        UiKit.Btn view = new UiKit.Btn("View receipt", UiKit.Kind.PRIMARY, "receipt");
        view.addActionListener(e -> openReceipt());
        add(new Widgets.PageHeader("Module 02  -  Pharmacist", "Receipts",
                "Every sale you issued, newest first. Open any receipt to print or copy it.", view),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.6;
        body.add(listCard(), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.4;
        gbc.insets = new Insets(0, 16, 0, 0);
        body.add(previewCard(), gbc);
        add(body, BorderLayout.CENTER);
    }

    private JPanel listCard() {
        UiKit.Card card = new UiKit.Card(16, 22, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(0, 0, 10, 0));
        head.add(new Widgets.CardTitle("My sales", null), BorderLayout.NORTH);
        todayTotal.setFont(Theme.body(11.4f));
        todayTotal.setForeground(Theme.INK_SOFT);
        head.add(todayTotal, BorderLayout.SOUTH);
        card.add(head, BorderLayout.NORTH);

        UiKit.styleTable(table);
        UiKit.setWidths(table, 110, 150, 220, 70, 140);
        table.getColumnModel().getColumn(0).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyBold(12.2f), Theme.PINE, SwingConstants.LEFT));
        table.getColumnModel().getColumn(1).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.8f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(2).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(12f), Theme.INK, SwingConstants.LEFT));
        table.getColumnModel().getColumn(3).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.8f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(4).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyBold(12.2f), Theme.INK, SwingConstants.RIGHT));
        table.getSelectionModel().addListSelectionListener(e -> showPreview());
        card.add(UiKit.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel previewCard() {
        UiKit.Card card = new UiKit.Card(18, 24, 16, Theme.SURFACE_ALT);
        card.setLayout(new BorderLayout());
        card.add(new Widgets.CardTitle("Receipt preview", null), BorderLayout.NORTH);
        preview.setOpaque(false);
        preview.setLayout(new BoxLayout(preview, BoxLayout.Y_AXIS));
        card.add(preview, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        model.setRowCount(0);
        List<SalesModel> sales = salesService.byCashier(actor.getUsername());
        for (SalesModel sale : sales) {
            model.addRow(new Object[]{
                sale.getId(),
                sale.getTimestamp().format(DateTimeFormatter.ofPattern("dd MMM, HH:mm")),
                sale.getCustomerName(),
                String.valueOf(sale.getItemCount()),
                "EGP " + Theme.money(sale.getTotal())
            });
        }
        double total = 0;
        for (SalesModel sale : sales) {
            total += sale.getTotal();
        }
        todayTotal.setText(sales.size() + " receipts  -  EGP " + Theme.money(total));
        if (!sales.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
        }
        showPreview();
    }

    private SalesModel selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String id = (String) model.getValueAt(row, 0);
        for (SalesModel sale : salesService.byCashier(actor.getUsername())) {
            if (sale.getId().equals(id)) {
                return sale;
            }
        }
        return null;
    }

    private void showPreview() {
        current = selected();
        preview.removeAll();
        if (current == null) {
            preview.add(Widgets.empty("Select a receipt to preview it."));
        } else {
            JLabel invoice = new JLabel(current.getId());
            invoice.setFont(Theme.displaySemi(19));
            invoice.setForeground(Theme.INK);
            invoice.setAlignmentX(LEFT_ALIGNMENT);
            preview.add(invoice);
            JLabel when = new JLabel(current.getTimestamp()
                    .format(DateTimeFormatter.ofPattern("EEEE d MMMM, HH:mm")));
            when.setFont(Theme.body(11.6f));
            when.setForeground(Theme.INK_SOFT);
            when.setAlignmentX(LEFT_ALIGNMENT);
            preview.add(when);
            preview.add(Box.createRigidArea(new Dimension(0, 12)));
            preview.add(Widgets.dottedRule());
            preview.add(Box.createRigidArea(new Dimension(0, 10)));
            for (SalesModel.SaleItem item : current.getItems()) {
                JPanel row = new JPanel(new BorderLayout());
                row.setOpaque(false);
                row.setAlignmentX(LEFT_ALIGNMENT);
                row.setMaximumSize(new Dimension(2000, 24));
                JLabel name = new JLabel(item.getQuantity() + " x " + item.getMedicineName());
                name.setFont(Theme.body(11.8f));
                name.setForeground(Theme.INK);
                JLabel amount = new JLabel("EGP " + Theme.money(item.getLineTotal()));
                amount.setFont(Theme.bodyMedium(11.8f));
                amount.setForeground(Theme.INK);
                row.add(name, BorderLayout.WEST);
                row.add(amount, BorderLayout.EAST);
                preview.add(row);
            }
            preview.add(Box.createRigidArea(new Dimension(0, 10)));
            preview.add(Widgets.dottedRule());
            preview.add(Box.createRigidArea(new Dimension(0, 10)));
            JPanel totalRow = new JPanel(new BorderLayout());
            totalRow.setOpaque(false);
            totalRow.setAlignmentX(LEFT_ALIGNMENT);
            totalRow.setMaximumSize(new Dimension(2000, 30));
            JLabel label = new JLabel("Total");
            label.setFont(Theme.bodyBold(11.4f));
            label.setForeground(Theme.INK_SOFT);
            JLabel value = new JLabel("EGP " + Theme.money(current.getTotal()));
            value.setFont(Theme.displaySemi(19));
            value.setForeground(Theme.PINE);
            totalRow.add(label, BorderLayout.WEST);
            totalRow.add(value, BorderLayout.EAST);
            preview.add(totalRow);
            preview.add(Box.createRigidArea(new Dimension(0, 14)));
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            actions.setOpaque(false);
            actions.setAlignmentX(LEFT_ALIGNMENT);
            UiKit.Btn open = new UiKit.Btn("Open full receipt", UiKit.Kind.SECONDARY, "receipt");
            open.addActionListener(e -> openReceipt());
            actions.add(open);
            preview.add(actions);
        }
        preview.revalidate();
        preview.repaint();
    }

    private void openReceipt() {
        SalesModel sale = selected();
        if (sale == null) {
            frame.flash("Pick a receipt first", true);
            return;
        }
        new ReceiptDialog(frame, salesService.receipt(sale), sale.getId()).setVisible(true);
    }
}