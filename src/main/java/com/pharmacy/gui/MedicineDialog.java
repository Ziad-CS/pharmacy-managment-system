package com.pharmacy.gui;

import java.awt.Dimension;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.Medicine;
import model.Supplier;
import service.ServiceException;
import service.Services;

public class MedicineDialog extends FormDialog {

    private final MainFrame frame;
    private final Medicine editing;
    private final UiKit.Field code = new UiKit.Field("e.g. PCM-500");
    private final UiKit.Field name = new UiKit.Field("e.g. Panadol 500mg Tablets");
    private final UiKit.Field price = new UiKit.Field("e.g. 18.50");
    private final UiKit.Field quantity = new UiKit.Field("e.g. 240");
    private final UiKit.Field reorder = new UiKit.Field("e.g. 40");
    private final UiKit.Field expiry = new UiKit.Field("yyyy-mm-dd");
    private final UiKit.Select<String> category = new UiKit.Select<>(Arrays.asList(MedicineServiceCategories.values()), "Choose a category", null);
    private final UiKit.Select<Supplier> supplier;

    public MedicineDialog(MainFrame frame, Medicine editing) {
        super(frame, editing == null ? "Catalogue" : "Catalogue",
                editing == null ? "Add a medicine" : "Edit this medicine",
                editing == null ? "Prices are in EGP and stock is counted in units."
                        : "Changes are saved to the catalogue immediately.",
                520);
        this.frame = frame;
        this.editing = editing;

        List<Supplier> suppliers = Services.SUPPLIERS.list(frame.getUser());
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
            for (Supplier item : suppliers) {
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
            double priceValue = parseDouble(price.getText(), "Price must be a number, for example 18.50.");
            int quantityValue = parseInt(quantity.getText(), "Quantity must be a whole number.");
            int reorderValue = parseInt(reorder.getText(), "Low-stock level must be a whole number.");
            LocalDate expiryValue = parseDate(expiry.getText());
            Supplier chosen = supplier.getValue();
            String supplierId = chosen == null ? "" : chosen.getId();
            if (editing == null) {
                Services.MEDICINES.create(frame.getUser(), code.getText(), name.getText(),
                        category.getValue(), priceValue, quantityValue, reorderValue, expiryValue, supplierId);
            } else {
                Services.MEDICINES.update(frame.getUser(), editing, code.getText(), name.getText(),
                        category.getValue(), priceValue, quantityValue, reorderValue, expiryValue, supplierId);
            }
            frame.flash(editing == null ? "Medicine added to the catalogue" : "Medicine updated", false);
            dispose();
        } catch (ServiceException e) {
            showError(e.getMessage());
        } catch (IllegalArgumentException e) {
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

    private static final class MedicineServiceCategories {

        static String[] values() {
            return service.MedicineService.CATEGORIES;
        }
    }
}
