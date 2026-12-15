package gui;

import java.awt.Dimension;
import java.util.Arrays;
import java.util.List;
import model.Role;
import model.User;
import service.ServiceException;
import service.Services;

public class UserDialog extends FormDialog {

    private final User actor;
    private final User editing;
    private final UiKit.Field fullName;
    private final UiKit.Field username;
    private final UiKit.Field password;
    private final UiKit.Select<Role> role;

    public UserDialog(MainFrame frame, User editing) {
        super(frame, editing == null ? "New account" : "Edit account",
                editing == null ? "Add a staff account" : "Update this account",
                editing == null ? "The new member can sign in straight away."
                        : "Changes apply the next time this person signs in.",
                470);
        this.actor = frame.getUser();
        this.editing = editing;

        fullName = new UiKit.Field("e.g. Nour Hassan");
        username = new UiKit.Field("e.g. nour.pharm");
        password = new UiKit.Field("at least 4 characters");
        List<Role> roles = Arrays.asList(Role.values());
        role = new UiKit.Select<>(roles, "Choose a role", null);
        role.setPreferredSize(new Dimension(200, 42));

        if (editing != null) {
            fullName.setText(editing.getFullName());
            username.setText(editing.getUsername());
            password.setText(editing.getPassword());
            role.setValue(editing.getRole());
        } else {
            role.setValue(Role.PHARMACIST);
        }

        addRow("Full name", fullName);
        addPair("Username", username, "Password", password);
        addRow("Role", role);
        setSaveText(editing == null ? "Create account" : "Save changes");
        setOnSave(this::save);
        finish();
    }

    private void save() {
        try {
            if (editing == null) {
                Services.USERS.create(actor, fullName.getText(), username.getText(),
                        password.getText(), role.getValue());
            } else {
                Services.USERS.update(actor, editing, fullName.getText(), username.getText(),
                        password.getText(), role.getValue());
            }
            dispose();
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }
}
