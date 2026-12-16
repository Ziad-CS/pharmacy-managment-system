package com.pharmacy.user;

import com.pharmacy.common.DataFile;
import com.pharmacy.common.FileRepository;
import com.pharmacy.common.Repository;
import com.pharmacy.common.Session;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    private final Repository repo = new FileRepository(DataFile.USER);

    public UserService() {
        if (repo.findAll().isEmpty()) {
            add(new UserModel("", "Admin", "admin", "1234", Role.ADMIN));
        }
    }

    private String toRecord(UserModel u) {
        return u.getId() + "|" + u.getFullName() + "|" + u.getUsername()
                + "|" + u.getPassword() + "|" + u.getRole();
    }

    private UserModel toUser(String record) {
        String[] p = record.split("\\|");
        return new UserModel(p[0], p[1], p[2], p[3], Role.valueOf(p[4]));
    }

    public List<UserModel> getAll() {
        List<UserModel> users = new ArrayList<>();
        for (String line : repo.findAll()) {
            if (!line.trim().isEmpty()) {
                users.add(toUser(line));
            }
        }
        return users;
    }

    public UserModel findByUsername(String username) {
        for (UserModel u : getAll()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public boolean add(UserModel u) {
        if (!isValid(u) || findByUsername(u.getUsername()) != null) {
            return false;
        }
        u.setId(nextId());
        repo.save(toRecord(u));
        return true;
    }

    public boolean update(UserModel u) {
        if (!isValid(u)) {
            return false;
        }
        UserModel same = findByUsername(u.getUsername());
        if (same != null && !same.getId().equals(u.getId())) {
            return false;
        }
        return repo.update(u.getId(), toRecord(u));
    }

    public boolean delete(String id) {
        UserModel current = Session.getCurrentUser();
        if (current != null && current.getId().equals(id)) {
            return false;
        }
        return repo.delete(id);
    }

    public List<UserModel> search(String text) {
        List<UserModel> result = new ArrayList<>();
        String t = text.trim().toLowerCase();
        for (UserModel u : getAll()) {
            if (u.getFullName().toLowerCase().contains(t)
                    || u.getUsername().toLowerCase().contains(t)) {
                result.add(u);
            }
        }
        return result;
    }

    public UserModel login(String username, String password) {
        UserModel u = findByUsername(username);
        if (u != null && u.getPassword().equals(password)) {
            return u;
        }
        return null;
    }

    private String nextId() {
        int max = 0;
        for (UserModel u : getAll()) {
            int id = Integer.parseInt(u.getId());
            if (id > max) {
                max = id;
            }
        }
        return String.valueOf(max + 1);
    }

    private boolean isValid(UserModel u) {
        if (u.getFullName().isBlank() || u.getUsername().isBlank() || u.getPassword().isBlank()) {
            return false;
        }
        return !(u.getFullName().contains("|")
                || u.getUsername().contains("|")
                || u.getPassword().contains("|"));
    }
}