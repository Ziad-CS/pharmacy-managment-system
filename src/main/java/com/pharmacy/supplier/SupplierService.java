
package com.pharmacy.supplier;

import com.pharmacy.common.DataFile;
import com.pharmacy.common.FileRepository;
import com.pharmacy.common.Repository;
import com.pharmacy.common.Session;
import com.pharmacy.user.Role;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SupplierService {

    private final Repository repo = new FileRepository(DataFile.SUPPLIER);

    public SupplierService() {
    }

    private String toRecord(SupplierModel s) {
        return s.getId().trim() + "|"
                + s.getName().trim() + "|"
                + safeText(s.getContactPerson()) + "|"
                + s.getPhone().trim() + "|"
                + safeText(s.getEmail()) + "|"
                + safeText(s.getAddress());
    }

    private SupplierModel toSupplier(String record) {
        if (record == null || record.isBlank()) {
            return null;
        }
        String[] p = record.split("\\|", -1);
        if (p.length < 6 || p[0].isBlank()) {
            return null;
        }
        return new SupplierModel(p[0], p[1], p[2], p[3], p[4], p[5]);
    }

    public List<SupplierModel> getAll() {
        List<SupplierModel> list = new ArrayList<>();
        List<String> records = repo.findAll();
        if (records == null) {
            return list;
        }
        for (String line : records) {
            SupplierModel supplier = toSupplier(line);
            if (supplier != null) {
                list.add(supplier);
            }
        }
        return list;
    }

    public SupplierModel findById(String id) {
        if (id == null || id.isBlank() || hasInvalidChars(id)) {
            return null;
        }
        return toSupplier(repo.findById(id.trim()));
    }

    public SupplierModel findByName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        for (SupplierModel s : getAll()) {
            if (s.getName().equalsIgnoreCase(name.trim())) {
                return s;
            }
        }
        return null;
    }

    public boolean add(SupplierModel s) {
        Session.requireRole(Role.ADMIN);
        if (!isValid(s) || findByName(s.getName()) != null) {
            return false;
        }
        String newId = nextId();
        if (newId == null) {
            return false;
        }
        s.setId(newId);
        repo.save(toRecord(s));
        return true;
    }

    public boolean update(SupplierModel s) {
        Session.requireRole(Role.ADMIN);
        if (!isValid(s) || s.getId() == null || s.getId().isBlank() || hasInvalidChars(s.getId())) {
            return false;
        }
        String id = s.getId().trim();
        if (findById(id) == null) {
            return false;
        }
        SupplierModel same = findByName(s.getName());
        if (same != null && !same.getId().equals(id)) {
            return false;
        }
        return repo.update(id, toRecord(s));
    }

    public boolean delete(String id) {
        Session.requireRole(Role.ADMIN);
        if (id == null || id.isBlank() || hasInvalidChars(id)) {
            return false;
        }
        String cleanId = id.trim();
        if (findById(cleanId) == null) {
            return false;
        }
        return repo.delete(cleanId);
    }

    public List<SupplierModel> search(String text) {
        if (text == null || text.isBlank()) {
            return getAll();
        }
        List<SupplierModel> result = new ArrayList<>();
        String t = text.trim().toLowerCase(Locale.ROOT);
        for (SupplierModel s : getAll()) {
            if (containsIgnoreCase(s.getName(), t)
                    || containsIgnoreCase(s.getContactPerson(), t)
                    || containsIgnoreCase(s.getPhone(), t)
                    || containsIgnoreCase(s.getEmail(), t)
                    || containsIgnoreCase(s.getAddress(), t)) {
                result.add(s);
            }
        }
        return result;
    }

    private String nextId() {
        int max = 0;
        for (SupplierModel s : getAll()) {
            try {
                int id = Integer.parseInt(s.getId().trim());
                if (id > max) {
                    max = id;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        if (max == Integer.MAX_VALUE) {
            return null;
        }
        return String.valueOf(max + 1);
    }

    private boolean isValid(SupplierModel s) {
        if (s == null || s.getName() == null || s.getName().isBlank()
                || s.getPhone() == null || s.getPhone().isBlank()) {
            return false;
        }
        return !(hasInvalidChars(s.getName())
                || hasInvalidChars(s.getContactPerson())
                || hasInvalidChars(s.getPhone())
                || hasInvalidChars(s.getEmail())
                || hasInvalidChars(s.getAddress()));
    }

    private boolean hasInvalidChars(String value) {
        return value != null && (value.contains("|") || value.contains("\n") || value.contains("\r"));
    }

    private String safeText(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean containsIgnoreCase(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }
}
