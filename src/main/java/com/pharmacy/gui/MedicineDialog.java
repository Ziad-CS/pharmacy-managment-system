package com.pharmacy.gui;

import java.awt.Dimension;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import com.pharmacy.common.Session;
import com.pharmacy.medicine.MedicineModel;
import com.pharmacy.medicine.MedicineService;
import com.pharmacy.supplier.SupplierModel;
import com.pharmacy.supplier.SupplierService;
import com.pharmacy.user.Role;

public class MedicineDialog extends FormDialog {

    private final MainFrame frame;
    private final MedicineModel editing;
    private final MedicineService medicineService = new MedicineService();
    private final SupplierService supplierService = new SupplierService();
    private final UiKit.Field code = new UiKit.Field("e.g. PCM-500");
    private final UiKit.Field name = new UiKit.Field("e.g. Panadol 500mg Tablets");
    private final UiKit.Field price = new UiKit.Field("e.g. 18.50");
    private final UiKit.Field quantity = new UiKit.Field("e.g. 240");
    private final UiKit.Field reorder = new UiKit.Field("e.g. 40");
    private final UiKit.Field expiry = new UiKit.Field("yyyy-mm-dd");
    private final UiKit.Select<String> category = new UiKit.Select<>(Arrays.asList(MedicineService.CATEGORIES), "Choose a category", null);
    private final UiKit.Select<SupplierModel> supplier;

    public MedicineDialog(MainFrame frame, MedicineModel editing) {
        super(frame, "Catalogue",
                editing == null ? "Add a medicine" : "Edit this medicine",
                editing == null ? "Prices are in EGP and stock is counted in units."
                        : "Changes are saved to the catalogue immediately.",
                520);
        this.frame = frame;
        this.editing = editing;

        List<SupplierModel> suppliers = supplierService.getAll();
        supplier = new UiKit.Select<>(suppliers, "Choose a supplier", null);
        supplier.setPreferredSize(new Dimension(200, 42));

        if (editing != null) {
            code.setText(editing.getCode());
            name.setText(editing.getName());
            price.setText(String.format("%.2f", editing.getPrice()));
            quantity.setText(String.valueOf(editing.getQuantity()));
            reorder.setText(String.valueOf(editing.getReorderLevel()));
            expiry.setText(editing.getExpiryDate() == null ? "" : editing.getExpiryDate().toString());
            category.setValue(editing.getCategory());
            for (SupplierModel item : suppliers) {
                if (item.getId().equals(editing.getSupplierId())) {
                    supplier.setValue(item);
                }
            }
        } else {
            category.setValue("Analgesic");
            if (!suppliers.isEmpty()) {
                supplier.setValue(suppliers.get(0));
            }
        }

        addRow("Medicine name", name);
        addPair("Code", code, "Category", category);
        addPair("Price (EGP)", price, "Quantity in stock", quantity);
        addPair("Low-stock level", reorder, "Expiry date", expiry);
        addRow("Supplier", supplier);
        setSaveText(editing == null ? "Add to catalogue" : "Save changes");
        setOnSave(this::save);
        finish();
    }

    private void save() {
        try {
            Session.requireRole(Role.ADMIN);
            String codeVal = code.getText().trim();
            String nameVal = name.getText().trim();
            String categoryVal = category.getValue();
            if (codeVal.isEmpty() || nameVal.isEmpty() || categoryVal == null) {
                showError("Code, medicine name, and category are required.");
                return;
            }
            double priceValue = parseDouble(price.getText(), "Price must be a number, for example 18.50.");
            int quantityValue = parseInt(quantity.getText(), "Quantity must be a whole number.");
            int reorderValue = parseInt(reorder.getText(), "Low-stock level must be a whole number.");
            if (priceValue < 0 || quantityValue < 0 || reorderValue < 0) {
                showError("Price, quantity, and low-stock level cannot be negative.");
                return;
            }
            LocalDate expiryValue = parseDate(expiry.getText());
            SupplierModel chosen = supplier.getValue();
            String supplierId = chosen == null ? "" : chosen.getId();

            boolean ok;
            if (editing == null) {
                ok = medicineService.add(new MedicineModel("", codeVal, nameVal, categoryVal,
                        priceValue, quantityValue, reorderValue, expiryValue, supplierId));
                if (!ok) {
                    showError("Medicine code already exists or invalid characters used.");
                    return;
                }
            } else {
                ok = medicineService.update(new MedicineModel(editing.getId(), codeVal, nameVal, categoryVal,
                        priceValue, quantityValue, reorderValue, expiryValue, supplierId));
                if (!ok) {
                    showError("Could not update medicine. Code may already exist.");
                    return;
                }
            }
            frame.flash(editing == null ? "Medicine added to the catalogue" : "Medicine updated", false);
            dispose();
        } catch (SecurityException | IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private double parseDouble(String text, String message) {
        try {
            return Double.parseDouble(text.trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(message);
        }
    }

    private int parseInt(String text, String message) {
        try {
            return Integer.parseInt(text.trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(message);
        }
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Expiry date must look like 2027-05-30.");
        }
    }
}