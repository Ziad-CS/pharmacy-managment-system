package com.pharmacy.medicine;

import com.pharmacy.common.DataFile;
import com.pharmacy.common.FileRepository;
import com.pharmacy.common.Repository;
import com.pharmacy.common.Session;
import com.pharmacy.user.Role;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MedicineService {

    public static final String[] CATEGORIES = {
        "Analgesic", "Antibiotic", "Antihistamine", "Cardiovascular",
        "Dermatology", "Diabetes", "Gastrointestinal", "Respiratory",
        "Vitamin", "Other"
    };

    private final Repository repo = new FileRepository(DataFile.MEDICINE);

    public MedicineService() {
    }

    private String toRecord(MedicineModel m) {
        String exp = m.getExpiryDate() == null ? "-" : m.getExpiryDate().toString();
        String sup = (m.getSupplierId() == null || m.getSupplierId().isBlank()) ? "-" : m.getSupplierId().trim();
        return m.getId() + "|" + m.getCode().trim() + "|" + m.getName().trim() + "|"
                + m.getCategory().trim() + "|" + m.getPrice() + "|" + m.getQuantity() + "|"
                + m.getReorderLevel() + "|" + exp + "|" + sup;
    }

    private MedicineModel toMedicine(String record) {
        String[] p = record.split("\\|", -1);
        LocalDate exp = "-".equals(p[7]) ? null : LocalDate.parse(p[7]);
        String sup = "-".equals(p[8]) ? "" : p[8];
        return new MedicineModel(
                p[0],
                p[1],
                p[2],
                p[3],
                Double.parseDouble(p[4]),
                Integer.parseInt(p[5]),
                Integer.parseInt(p[6]),
                exp,
                sup
        );
    }

    public List<MedicineModel> getAll() {
        List<MedicineModel> list = new ArrayList<>();
        for (String line : repo.findAll()) {
            if (!line.trim().isEmpty()) {
                list.add(toMedicine(line));
            }
        }
        return list;
    }

    public MedicineModel findById(String id) {
        for (MedicineModel m : getAll()) {
            if (m.getId().equals(id)) {
                return m;
            }
        }
        return null;
    }

    public MedicineModel findByCode(String code) {
        if (code == null) {
            return null;
        }
        for (MedicineModel m : getAll()) {
            if (m.getCode().equalsIgnoreCase(code.trim())) {
                return m;
            }
        }
        return null;
    }

    public List<MedicineModel> findBySupplier(String supplierId) {
        List<MedicineModel> result = new ArrayList<>();
        if (supplierId == null || supplierId.isBlank()) {
            return result;
        }
        for (MedicineModel m : getAll()) {
            if (supplierId.equals(m.getSupplierId())) {
                result.add(m);
            }
        }
        return result;
    }

    public boolean add(MedicineModel m) {
        Session.requireRole(Role.ADMIN);
        if (!isValid(m) || findByCode(m.getCode()) != null) {
            return false;
        }
        m.setId(nextId());
        repo.save(toRecord(m));
        return true;
    }

    public boolean update(MedicineModel m) {
        Session.requireRole(Role.ADMIN);
        if (!isValid(m)) {
            return false;
        }
        MedicineModel same = findByCode(m.getCode());
        if (same != null && !same.getId().equals(m.getId())) {
            return false;
        }
        return repo.update(m.getId(), toRecord(m));
    }

    public boolean delete(String id) {
        Session.requireRole(Role.ADMIN);
        return repo.delete(id);
    }

    public boolean adjustStock(String medicineId, int delta) {
        MedicineModel m = findById(medicineId);
        if (m == null) {
            return false;
        }
        int updatedQty = m.getQuantity() + delta;
        if (updatedQty < 0) {
            return false;
        }
        m.setQuantity(updatedQty);
        return repo.update(m.getId(), toRecord(m));
    }

    public List<MedicineModel> search(String text) {
        if (text == null || text.isBlank()) {
            return getAll();
        }
        List<MedicineModel> result = new ArrayList<>();
        String t = text.trim().toLowerCase();
        for (MedicineModel m : getAll()) {
            if (m.getName().toLowerCase().contains(t)
                    || m.getCode().toLowerCase().contains(t)
                    || m.getCategory().toLowerCase().contains(t)) {
                result.add(m);
            }
        }
        return result;
    }

    public List<MedicineModel> lowStock() {
        List<MedicineModel> result = new ArrayList<>();
        for (MedicineModel m : getAll()) {
            if (m.isLowStock() || m.isOutOfStock()) {
                result.add(m);
            }
        }
        return result;
    }

    public List<MedicineModel> expired() {
        List<MedicineModel> result = new ArrayList<>();
        for (MedicineModel m : getAll()) {
            if (m.isExpired()) {
                result.add(m);
            }
        }
        return result;
    }

    public List<MedicineModel> expiringSoon(int days) {
        List<MedicineModel> result = new ArrayList<>();
        for (MedicineModel m : getAll()) {
            if (m.isExpiringSoon(days)) {
                result.add(m);
            }
        }
        return result;
    }

    private String nextId() {
        int max = 0;
        for (MedicineModel m : getAll()) {
            int id = Integer.parseInt(m.getId());
            if (id > max) {
                max = id;
            }
        }
        return String.valueOf(max + 1);
    }

    private boolean isValid(MedicineModel m) {
        if (m == null || m.getCode() == null || m.getCode().isBlank()
                || m.getName() == null || m.getName().isBlank()
                || m.getCategory() == null || m.getCategory().isBlank()
                || m.getPrice() < 0 || m.getQuantity() < 0 || m.getReorderLevel() < 0
                || m.getExpiryDate() == null) {
            return false;
        }
        return !(m.getCode().contains("|") || m.getName().contains("|") || m.getCategory().contains("|"));
    }
}