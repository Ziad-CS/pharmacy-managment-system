package com.pharmacy.gui;

import java.awt.Dimension;
import java.util.Arrays;
import java.util.List;
import com.pharmacy.user.Role;
import com.pharmacy.user.UserModel;
import com.pharmacy.user.UserService;

public class UserDialog extends FormDialog {

    private final UserModel editing;
    private final UserService userService = new UserService();
    private final UiKit.Field fullName;
    private final UiKit.Field username;
    private final UiKit.Field password;
    private final UiKit.Select<Role> role;

    public UserDialog(MainFrame frame, UserModel editing) {
        super(frame, editing == null ? "New account" : "Edit account",
                editing == null ? "Add a staff account" : "Update this account",
                editing == null ? "The new member can sign in straight away."
                        : "Changes apply the next time this person signs in.",
                470);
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
        String nameVal = fullName.getText().trim();
        String userVal = username.getText().trim();
        String passVal = password.getText().trim();
        Role roleVal = role.getValue();

        if (nameVal.isEmpty() || userVal.isEmpty() || passVal.isEmpty() || roleVal == null) {
            showError("All fields are required.");
            return;
        }
        if (passVal.length() < 4) {
            showError("Password must be at least 4 characters.");
            return;
        }

        boolean ok;
        if (editing == null) {
            ok = userService.add(new UserModel("", nameVal, userVal, passVal, roleVal));
            if (!ok) {
                showError("Username already exists or invalid characters used.");
                return;
            }
        } else {
            ok = userService.update(new UserModel(editing.getId(), nameVal, userVal, passVal, roleVal));
            if (!ok) {
                showError("Could not update account. Username may already exist.");
                return;
            }
        }
        dispose();
    }
}