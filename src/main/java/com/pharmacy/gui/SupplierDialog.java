
package com.pharmacy.gui;

import com.pharmacy.supplier.SupplierModel;
import com.pharmacy.supplier.SupplierService;

import java.util.ArrayList;
import java.util.List;

public class SupplierDialog extends FormDialog {

    private final MainFrame frame;
    private final SupplierModel editing;
    private final SupplierService supplierService;

    private final UiKit.Field name =
            new UiKit.Field("e.g. Nile Pharma Distribution");

    private final UiKit.Field contact =
            new UiKit.Field("e.g. Yasmine Fouad");

    private final UiKit.Field phone =
            new UiKit.Field("e.g. 0100 234 8871");

    private final UiKit.Field email =
            new UiKit.Field("e.g. orders@nilepharma.com.eg");

    private final UiKit.Field address =
            new UiKit.Field("Street, district, city");

    private final UiKit.Field medicineCodes =
            new UiKit.Field("e.g. MED001, MED002");


    public SupplierDialog(
            MainFrame frame,
            SupplierModel editing,
            SupplierService supplierService) {

        super(frame,
                "Suppliers",
                editing == null ? "Add a supplier" : "Edit this supplier",
                editing == null
                        ? "Record supplier contact details and supplied medicine codes."
                        : "Update the supplier's contact details and medicine codes.",
                500);

        this.frame = frame;
        this.editing = editing;
        this.supplierService = supplierService;

        // Fill fields when editing an existing supplier
        if (editing != null) {

            name.setText(editing.getSupplierName());
            contact.setText(editing.getContactPerson());
            phone.setText(editing.getPhoneNumber());
            email.setText(editing.getEmail());
            address.setText(editing.getAddress());

            medicineCodes.setText(
                    String.join(", ", editing.getSuppliedMedicineCodes())
            );
        }

        // Add fields to the form
        addRow("Supplier name", name);
        addPair("Contact person", contact, "Phone", phone);
        addRow("Email", email);
        addRow("Address", address);
        addRow("Medicine codes (comma-separated)", medicineCodes);

        setSaveText(
                editing == null ? "Add supplier" : "Save changes"
        );

        setOnSave(this::save);

        finish();
    }


    // Save supplier
    private void save() {

        // Validate required fields
        if (name.getText() == null || name.getText().isBlank()) {
            showError("Supplier name is required.");
            return;
        }

        if (phone.getText() == null || phone.getText().isBlank()) {
            showError("Phone number is required.");
            return;
        }

        // Create SupplierModel
        SupplierModel supplier = new SupplierModel(
                editing == null ? null : editing.getId(),
                name.getText().trim(),
                contact.getText().trim(),
                phone.getText().trim(),
                email.getText().trim(),
                address.getText().trim(),
                parseMedicineCodes(medicineCodes.getText())
        );

        // Add or update
        boolean saved;

        if (editing == null) {
            saved = supplierService.add(supplier);
        } else {
            saved = supplierService.update(supplier);
        }

        if (!saved) {
            showError(
                    "Could not save supplier. Check the fields and data folder."
            );
            return;
        }

        frame.flash(
                editing == null
                        ? "Supplier added"
                        : "Supplier updated",
                false
        );

        dispose();
    }


    // Convert comma-separated text into a List
    private List<String> parseMedicineCodes(String text) {

        List<String> codes = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return codes;
        }

        for (String part : text.split(",")) {

            String code = part.trim();

            if (!code.isEmpty()) {
                codes.add(code);
            }
        }

        return codes;
    }

}
