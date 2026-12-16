
package com.pharmacy.gui;

import com.pharmacy.common.Session;
import com.pharmacy.supplier.SupplierModel;
import com.pharmacy.supplier.SupplierService;
import com.pharmacy.user.Role;

public class SupplierDialog extends FormDialog {

    private final MainFrame frame;
    private final SupplierModel editing;
    private final SupplierService supplierService = new SupplierService();
    private final UiKit.Field name = new UiKit.Field("e.g. Nile Pharma Distribution");
    private final UiKit.Field contact = new UiKit.Field("e.g. Yasmine Fouad");
    private final UiKit.Field phone = new UiKit.Field("e.g. 0100 234 8871");
    private final UiKit.Field email = new UiKit.Field("e.g. orders@nilepharma.com.eg");
    private final UiKit.Field address = new UiKit.Field("Street, district, city");

    public SupplierDialog(MainFrame frame, SupplierModel editing) {
        super(frame, "Suppliers",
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
        try {
            Session.requireRole(Role.ADMIN);
            String nameVal = name.getText().trim();
            String contactVal = contact.getText().trim();
            String phoneVal = phone.getText().trim();
            String emailVal = email.getText().trim();
            String addressVal = address.getText().trim();

            if (nameVal.isEmpty() || phoneVal.isEmpty()) {
                showError("Supplier name and phone are required.");
                return;
            }

            boolean ok;
            if (editing == null) {
                ok = supplierService.add(new SupplierModel("", nameVal, contactVal, phoneVal, emailVal, addressVal));
                if (!ok) {
                    showError("Supplier already exists or invalid characters used.");
                    return;
                }
            } else {
                ok = supplierService.update(new SupplierModel(editing.getId(), nameVal, contactVal, phoneVal, emailVal, addressVal));
                if (!ok) {
                    showError("Could not update supplier. Name may already exist.");
                    return;
                }
            }
            frame.flash(editing == null ? "Supplier added" : "Supplier updated", false);
            dispose();
        } catch (SecurityException e) {
            showError(e.getMessage());
        }

        return codes;
    }
}
