
package com.pharmacy.gui;

import com.pharmacy.supplier.SupplierModel;
import com.pharmacy.supplier.SupplierService;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import com.pharmacy.common.Session;
import com.pharmacy.medicine.MedicineModel;
import com.pharmacy.medicine.MedicineService;
import com.pharmacy.supplier.SupplierModel;
import com.pharmacy.supplier.SupplierService;
import com.pharmacy.user.Role;

public class SuppliersPanel extends JPanel implements Screen {

    private final MainFrame frame;
    private final SupplierService supplierService = new SupplierService();
    private final MedicineService medicineService = new MedicineService();
    private final UiKit.TableModel model = new UiKit.TableModel("Supplier", "Contact", "Phone", "Medicines");
    private final JTable table = new JTable(model);
    private final UiKit.SearchField search = new UiKit.SearchField("Search suppliers");
    private final JPanel detail = new JPanel();
    private SupplierModel current;

    private final List<SupplierModel> visibleSuppliers =
            new ArrayList<>();

    private SupplierModel current;


    // Constructor
    public SuppliersPanel(MainFrame frame) {

        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout());

        build();
    }


    // Build the main panel
    private void build() {

        UiKit.Btn create = new UiKit.Btn(
                "New supplier",
                UiKit.Kind.PRIMARY,
                "plus"
        );

        create.addActionListener(e -> {
            new SupplierDialog(
                    frame,
                    null,
                    supplierService
            ).setVisible(true);

            reload();
        });

        add(
                new Widgets.PageHeader(
                        "Module 01  -  Administrative",
                        "Suppliers",
                        "Manage supplier contacts and the medicine codes they provide.",
                        create
                ),
                BorderLayout.NORTH
        );

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;

        gbc.gridx = 0;
        gbc.weightx = 0.58;

        body.add(listCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 16, 0, 0);

        body.add(detailCard(), gbc);

        add(body, BorderLayout.CENTER);
    }


    // Suppliers table card
    private JPanel listCard() {

        UiKit.Card card = new UiKit.Card(
                16,
                22,
                16,
                Theme.SURFACE
        );

        card.setLayout(new BorderLayout());

        JPanel toolbar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        toolbar.setOpaque(false);
        toolbar.setBorder(
                new EmptyBorder(0, 0, 12, 0)
        );

        search.setPreferredSize(
                new Dimension(300, 40)
        );

        search.addCaretListener(e -> reload());

        toolbar.add(search);

        card.add(toolbar, BorderLayout.NORTH);

        UiKit.styleTable(table);

        UiKit.setWidths(table, 220, 160, 150, 100);

        table.getColumnModel().getColumn(0).setCellRenderer(
                new UiKit.CellRenderer(
                        Theme.bodyMedium(12.6f),
                        Theme.INK,
                        SwingConstants.LEFT
                )
        );

        table.getColumnModel().getColumn(1).setCellRenderer(
                new UiKit.CellRenderer(
                        Theme.body(12f),
                        Theme.INK_SOFT,
                        SwingConstants.LEFT
                )
        );

        table.getColumnModel().getColumn(2).setCellRenderer(
                new UiKit.CellRenderer(
                        Theme.body(12f),
                        Theme.INK_SOFT,
                        SwingConstants.LEFT
                )
        );

        table.getColumnModel().getColumn(3).setCellRenderer(
                new UiKit.CellRenderer(
                        Theme.bodyBold(12f),
                        Theme.PINE,
                        SwingConstants.LEFT
                )
        );

        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                showDetail();
            }
        });

        card.add(
                UiKit.scroll(table),
                BorderLayout.CENTER
        );

        return card;
    }


    // Supplier details card
    private JPanel detailCard() {

        UiKit.Card card = new UiKit.Card(
                18,
                24,
                16,
                Theme.SURFACE
        );

        card.setLayout(new BorderLayout());

        detail.setOpaque(false);

        detail.setLayout(
                new BoxLayout(detail, BoxLayout.Y_AXIS)
        );

        JScrollPane pane = new JScrollPane(detail);

        pane.setBorder(null);
        pane.setOpaque(false);

        pane.getViewport().setOpaque(false);

        pane.getVerticalScrollBar().setUI(
                new UiKit.SlimBar()
        );

        pane.getVerticalScrollBar().setPreferredSize(
                new Dimension(8, 10)
        );

        card.add(pane, BorderLayout.CENTER);

        return card;
    }


    // Refresh panel whenever it becomes visible
    @Override
    public void onShow() {
        reload();
    }


    // Load suppliers into the table
    private void reload() {
        model.setRowCount(0);
        List<SupplierModel> suppliers = supplierService.search(search.getText());
        for (SupplierModel supplier : suppliers) {
            model.addRow(new Object[]{
                supplier.getName(),
                supplier.getContactPerson(),
                supplier.getPhone(),
                medicineService.findBySupplier(supplier.getId()).size() + " items"
            });
        }

        if (!visibleSuppliers.isEmpty()) {

            table.setRowSelectionInterval(0, 0);

        } else {

            current = null;
            showDetail();
        }
    }


    // Display selected supplier details
    private void showDetail() {

        int row = table.getSelectedRow();
        if (row >= 0) {
            String name = (String) model.getValueAt(row, 0);
            for (SupplierModel supplier : supplierService.getAll()) {
                if (supplier.getName().equals(name)) {
                    current = supplier;
                }
            }
        }
        detail.removeAll();

        if (current == null) {

            detail.add(
                    Box.createRigidArea(
                            new Dimension(0, 20)
                    )
            );

            detail.add(
                    Widgets.empty(
                            "Select a supplier to see its details."
                    )
            );

            detail.revalidate();
            detail.repaint();

            return;
        }
        SupplierModel supplier = current;
        JLabel eyebrow = UiKit.eyebrow("Supplier card");
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel(
                supplier.getSupplierName()
        );

        title.setFont(
                Theme.displaySemi(20)
        );

        title.setForeground(Theme.INK);
        title.setAlignmentX(LEFT_ALIGNMENT);

        detail.add(eyebrow);

        detail.add(
                Box.createRigidArea(
                        new Dimension(0, 8)
                )
        );

        detail.add(title);

        detail.add(
                Box.createRigidArea(
                        new Dimension(0, 12)
                )
        );

        detail.add(
                infoRow(
                        "Contact",
                        supplier.getContactPerson()
                )
        );

        detail.add(
                infoRow(
                        "Phone",
                        supplier.getPhoneNumber()
                )
        );

        detail.add(
                infoRow(
                        "Email",
                        supplier.getEmail()
                )
        );

        detail.add(
                infoRow(
                        "Address",
                        supplier.getAddress()
                )
        );

        detail.add(
                Box.createRigidArea(
                        new Dimension(0, 12)
                )
        );

        detail.add(Widgets.dottedRule());

        detail.add(
                Box.createRigidArea(
                        new Dimension(0, 12)
                )
        );

        JLabel supplied = new JLabel(
                "MEDICINES SUPPLIED"
        );

        supplied.setFont(
                Theme.bodyBold(9.2f)
        );

        supplied.setForeground(Theme.INK_FAINT);
        supplied.setAlignmentX(LEFT_ALIGNMENT);

        detail.add(supplied);
        detail.add(Box.createRigidArea(new Dimension(0, 8)));
        List<MedicineModel> medicines = medicineService.findBySupplier(supplier.getId());
        if (medicines.isEmpty()) {
            detail.add(Widgets.muted("No medicines linked to this supplier yet."));
        }
        for (MedicineModel medicine : medicines) {
            detail.add(medicineRow(medicine));
        }

        detail.add(
                Box.createRigidArea(
                        new Dimension(0, 16)
                )
        );


        // Edit and delete buttons
        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        actions.setOpaque(false);
        actions.setAlignmentX(LEFT_ALIGNMENT);

        UiKit.Btn edit = new UiKit.Btn(
                "Edit",
                UiKit.Kind.SECONDARY,
                "edit"
        );

        edit.addActionListener(e -> {

            new SupplierDialog(
                    frame,
                    supplier,
                    supplierService
            ).setVisible(true);

            reload();
        });


        UiKit.Btn remove = new UiKit.Btn(
                "Delete",
                UiKit.Kind.DANGER,
                "trash"
        );

        remove.addActionListener(e -> delete(supplier));

        actions.add(edit);
        actions.add(remove);

        detail.add(actions);

        detail.revalidate();
        detail.repaint();
    }


    // Supplier information row
    private JPanel infoRow(String label, String value) {

        JPanel row = new JPanel(
                new BorderLayout()
        );

        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);

        row.setMaximumSize(
                new Dimension(2000, 26)
        );

        JLabel left = new JLabel(label);

        left.setFont(
                Theme.body(11.4f)
        );

        left.setForeground(Theme.INK_FAINT);

        JLabel right = new JLabel(
                value == null || value.isEmpty()
                        ? "-"
                        : value
        );

        right.setFont(
                Theme.body(11.8f)
        );

        right.setForeground(Theme.INK);

        right.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        left.setPreferredSize(
                new Dimension(100, 20)
        );

        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.CENTER);

    private JPanel medicineRow(MedicineModel medicine) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(2000, 46));
        row.setBorder(new EmptyBorder(4, 0, 4, 0));
        JLabel thumb = new JLabel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.image.BufferedImage image = Images.thumb(
                        Images.forCategory(medicine.getCategory()), 30, 8);
                if (image != null) {
                    g.drawImage(image, 0, (getHeight() - 30) / 2, null);
                }
            }
        };
        thumb.setPreferredSize(new Dimension(30, 30));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(medicine.getName());
        name.setFont(Theme.bodyMedium(12.2f));
        name.setForeground(Theme.INK);
        JLabel meta = new JLabel(medicine.getCode() + "  -  " + medicine.getQuantity() + " in stock");
        meta.setFont(Theme.body(10.8f));
        meta.setForeground(Theme.INK_FAINT);
        text.add(name);
        text.add(meta);
        row.add(thumb, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        return row;
    }

    private void delete(SupplierModel supplier) {
        int answer = JOptionPane.showConfirmDialog(frame,
                "Delete " + supplier.getName() + "?", "Delete supplier",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Session.requireRole(Role.ADMIN);
            boolean deleted = supplierService.delete(supplier.getId());
            if (deleted) {
                frame.flash("Supplier deleted", false);
                current = null;
                reload();
            } else {
                frame.flash("Could not delete supplier", true);
            }
        } catch (SecurityException e) {
            frame.flash(e.getMessage(), true);
        }
    }
}
