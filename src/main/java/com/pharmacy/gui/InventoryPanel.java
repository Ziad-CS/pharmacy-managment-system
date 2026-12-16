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
import com.pharmacy.inventory.InventoryModel;
import com.pharmacy.inventory.InventoryService;
import com.pharmacy.medicine.MedicineModel;
import com.pharmacy.medicine.MedicineService;
import com.pharmacy.supplier.SupplierModel;
import com.pharmacy.supplier.SupplierService;

public class InventoryPanel extends JPanel implements Screen {

    private final MainFrame frame;
    private final MedicineService medicineService = new MedicineService();
    private final SupplierService supplierService = new SupplierService();
    private final InventoryService inventoryService = new InventoryService();
    private final UiKit.Select<MedicineModel> medicineSelect;
    private final UiKit.Select<SupplierModel> supplierSelect;
    private final UiKit.Field quantity = new UiKit.Field("e.g. 100");
    private final JLabel stockInfo = new JLabel(" ");
    private final JLabel outcome = new JLabel(" ");
    private final UiKit.TableModel model = new UiKit.TableModel("Reference", "Recorded", "Medicine", "Qty", "Supplier", "By");
    private final JTable table = new JTable(model);

    public InventoryPanel(MainFrame frame) {
        this.frame = frame;
        List<MedicineModel> medicines = medicineService.getAll();
        List<SupplierModel> suppliers = supplierService.getAll();
        medicineSelect = new UiKit.Select<>(medicines, "Choose a medicine", this::syncStock);
        medicineSelect.setPreferredSize(new Dimension(200, 42));
        supplierSelect = new UiKit.Select<>(suppliers, "Choose a supplier", null);
        supplierSelect.setPreferredSize(new Dimension(200, 42));
        setOpaque(false);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        add(new Widgets.PageHeader("Module 03  -  Inventory", "Stock replenishment",
                "Record a delivery from a supplier and the shelf count goes up straight away."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.4;
        body.add(formCard(), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.6;
        gbc.insets = new Insets(0, 16, 0, 0);
        body.add(listCard(), gbc);
        add(body, BorderLayout.CENTER);
    }

    private JPanel formCard() {
        UiKit.Card card = new UiKit.Card(18, 24, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        card.add(new Widgets.CardTitle("Record a delivery", "stock in"), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(label("Medicine"));
        form.add(Box.createRigidArea(new Dimension(0, 6)));
        medicineSelect.setAlignmentX(LEFT_ALIGNMENT);
        medicineSelect.setMaximumSize(new Dimension(2000, 42));
        form.add(medicineSelect);
        form.add(Box.createRigidArea(new Dimension(0, 8)));
        stockInfo.setFont(Theme.body(11.4f));
        stockInfo.setForeground(Theme.INK_SOFT);
        stockInfo.setAlignmentX(LEFT_ALIGNMENT);
        form.add(stockInfo);
        form.add(Box.createRigidArea(new Dimension(0, 14)));
        form.add(label("Quantity received"));
        form.add(Box.createRigidArea(new Dimension(0, 6)));
        quantity.setAlignmentX(LEFT_ALIGNMENT);
        quantity.setMaximumSize(new Dimension(2000, 42));
        quantity.setPreferredSize(new Dimension(200, 42));
        form.add(quantity);
        form.add(Box.createRigidArea(new Dimension(0, 14)));
        form.add(label("Supplier"));
        form.add(Box.createRigidArea(new Dimension(0, 6)));
        supplierSelect.setAlignmentX(LEFT_ALIGNMENT);
        supplierSelect.setMaximumSize(new Dimension(2000, 42));
        form.add(supplierSelect);
        form.add(Box.createRigidArea(new Dimension(0, 18)));
        UiKit.Btn record = new UiKit.Btn("Record delivery", UiKit.Kind.PRIMARY, "check");
        record.setAlignmentX(LEFT_ALIGNMENT);
        record.setMaximumSize(new Dimension(2000, 44));
        record.setPreferredSize(new Dimension(200, 44));
        record.addActionListener(e -> recordDelivery());
        form.add(record);
        form.add(Box.createRigidArea(new Dimension(0, 12)));
        outcome.setFont(Theme.body(11.4f));
        outcome.setForeground(Theme.INK_FAINT);
        outcome.setAlignmentX(LEFT_ALIGNMENT);
        form.add(outcome);
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JLabel label(String text) {
        JLabel label = new Widgets.FieldLabel(text);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JPanel listCard() {
        UiKit.Card card = new UiKit.Card(18, 24, 16, Theme.SURFACE);
        card.setLayout(new BorderLayout());
        card.add(new Widgets.CardTitle("Recent deliveries", "newest first"), BorderLayout.NORTH);
        UiKit.styleTable(table);
        UiKit.setWidths(table, 118, 140, 250, 80, 210, 120);
        table.getColumnModel().getColumn(0).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyBold(11.8f), Theme.PINE, SwingConstants.LEFT));
        table.getColumnModel().getColumn(1).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.6f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(2).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyMedium(12.2f), Theme.INK, SwingConstants.LEFT));
        table.getColumnModel().getColumn(3).setCellRenderer(
                new UiKit.CellRenderer(Theme.bodyBold(12f), Theme.GREEN, SwingConstants.LEFT));
        table.getColumnModel().getColumn(4).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.6f), Theme.INK_SOFT, SwingConstants.LEFT));
        table.getColumnModel().getColumn(5).setCellRenderer(
                new UiKit.CellRenderer(Theme.body(11.4f), Theme.INK_FAINT, SwingConstants.LEFT));
        card.add(UiKit.scroll(table), BorderLayout.CENTER);
        return card;
    }

    @Override
    public void onShow() {
        medicineSelect.setItems(medicineService.getAll());
        supplierSelect.setItems(supplierService.getAll());
        reload();
        syncStock();
    }

    private void syncStock() {
        MedicineModel medicine = medicineSelect.getValue();
        if (medicine == null) {
            stockInfo.setText("Pick a medicine to see what is on the shelf.");
            return;
        }
        MedicineModel fresh = medicineService.findById(medicine.getId());
        if (fresh == null) {
            return;
        }
        stockInfo.setText("On the shelf now: " + fresh.getQuantity() + " units  -  reorder level "
                + fresh.getReorderLevel() + "  -  expires " + Theme.date(fresh.getExpiryDate()));
        SupplierModel supplier = supplierService.findById(fresh.getSupplierId());
        if (supplier != null) {
            supplierSelect.setValue(supplier);
        }
    }

    private void reload() {
        model.setRowCount(0);
        for (InventoryModel entry : inventoryService.recent(40)) {
            SupplierModel supplier = supplierService.findById(entry.getSupplierId());
            model.addRow(new Object[]{
                entry.getId(),
                entry.getTimestamp().format(DateTimeFormatter.ofPattern("dd MMM, HH:mm")),
                entry.getMedicineName(),
                "+" + entry.getQuantity(),
                supplier == null ? "-" : supplier.getName(),
                entry.getRecordedBy()
            });
        }
    }

    private void recordDelivery() {
        MedicineModel medicine = medicineSelect.getValue();
        if (medicine == null) {
            frame.flash("Choose the medicine that arrived", true);
            return;
        }
        int amount;
        try {
            amount = Integer.parseInt(quantity.getText().trim());
        } catch (RuntimeException e) {
            frame.flash("Quantity must be a whole number", true);
            return;
        }
        SupplierModel supplier = supplierSelect.getValue();
        try {
            InventoryModel entry = inventoryService.recordSupply(medicine, amount,
                    supplier == null ? "" : supplier.getId());
            frame.flash("Delivery " + entry.getId() + " recorded", false);
            quantity.setText("");
            outcome.setText("Added " + amount + " units of " + entry.getMedicineName() + ".");
            reload();
            syncStock();
        } catch (SecurityException | IllegalArgumentException e) {
            frame.flash(e.getMessage(), true);
        }
    }
}