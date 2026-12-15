package com.pharmacy.gui;

import model.Supplier;
import service.ServiceException;
import service.Services;

public class SupplierDialog extends FormDialog {

    private final MainFrame frame;
    private final Supplier editing;
    private final UiKit.Field name = new UiKit.Field("e.g. Nile Pharma Distribution");
    private final UiKit.Field contact = new UiKit.Field("e.g. Yasmine Fouad");
    private final UiKit.Field phone = new UiKit.Field("e.g. 0100 234 8871");
    private final UiKit.Field email = new UiKit.Field("e.g. orders@nilepharma.com.eg");
    private final UiKit.Field address = new UiKit.Field("Street, district, city");

    public SupplierDialog(MainFrame frame, Supplier editing) {
        super(frame, "Suppliers",
                editing == null ? "Add a supplier" : "Edit this supplier",
                editing == null ? "Record who delivers which medicines to the pharmacy."
                        : "Contact details appear on the supplier card.",
                480);
        this.frame = frame;
        this.editing = editing;
        if (editing != null) {
            name.setText(editing.getName());
            contact.setText(editing.getContactPerson());
            phone.setText(editing.getPhone());
            email.setText(editing.getEmail());
            address.setText(editing.getAddress());
        }
        addRow("Supplier name", name);
        addPair("Contact person", contact, "Phone", phone);
        addRow("Email", email);
        addRow("Address", address);
        setSaveText(editing == null ? "Add supplier" : "Save changes");
        setOnSave(this::save);
        finish();
    }

    private void save() {
        try {
            if (editing == null) {
                Services.SUPPLIERS.create(frame.getUser(), name.getText(), contact.getText(),
                        phone.getText(), email.getText(), address.getText());
            } else {
                Services.SUPPLIERS.update(frame.getUser(), editing, name.getText(), contact.getText(),
                        phone.getText(), email.getText(), address.getText());
            }
            frame.flash(editing == null ? "Supplier added" : "Supplier updated", false);
            dispose();
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }
}
