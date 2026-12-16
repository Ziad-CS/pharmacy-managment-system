package com.pharmacy.inventory;

import com.pharmacy.common.DataFile;
import com.pharmacy.common.FileRepository;
import com.pharmacy.common.Repository;
import com.pharmacy.common.Session;
import com.pharmacy.medicine.MedicineModel;
import com.pharmacy.medicine.MedicineService;
import com.pharmacy.user.Role;
import com.pharmacy.user.UserModel;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InventoryService {

    private final Repository repo = new FileRepository(DataFile.INVENTORY);
    private final MedicineService medicineService = new MedicineService();

    public InventoryService() {
    }

    private String toRecord(InventoryModel entry) {
        String sup = (entry.getSupplierId() == null || entry.getSupplierId().isBlank()) ? "-" : entry.getSupplierId().trim();
        return entry.getId() + "|" + entry.getTimestamp().toString() + "|" + entry.getMedicineId() + "|"
                + entry.getMedicineName().trim() + "|" + entry.getQuantity() + "|" + sup + "|"
                + entry.getRecordedBy().trim();
    }

    private InventoryModel toEntry(String record) {
        String[] p = record.split("\\|", -1);
        String sup = "-".equals(p[5]) ? "" : p[5];
        return new InventoryModel(
                p[0],
                LocalDateTime.parse(p[1]),
                p[2],
                p[3],
                Integer.parseInt(p[4]),
                sup,
                p[6]
        );
    }

    public List<InventoryModel> getAll() {
        List<InventoryModel> list = new ArrayList<>();
        for (String line : repo.findAll()) {
            if (!line.trim().isEmpty()) {
                list.add(toEntry(line));
            }
        }
        return list;
    }

    public List<InventoryModel> recent(int limit) {
        List<InventoryModel> all = getAll();
        Collections.reverse(all);
        if (all.size() <= limit) {
            return all;
        }
        return new ArrayList<>(all.subList(0, limit));
    }

    public int recordedToday() {
        LocalDate today = LocalDate.now();
        int count = 0;
        for (InventoryModel entry : getAll()) {
            if (entry.getTimestamp().toLocalDate().equals(today)) {
                count++;
            }
        }
        return count;
    }

    public InventoryModel recordSupply(MedicineModel medicine, int quantity, String supplierId) {
        UserModel actor = Session.getCurrentUser();
        if (actor == null || (actor.getRole() != Role.ADMIN && actor.getRole() != Role.Inventory)) {
            throw new SecurityException("Only administrators and inventory staff can record stock deliveries.");
        }
        if (medicine == null) {
            throw new IllegalArgumentException("Please select a valid medicine.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Delivered quantity must be greater than zero.");
        }
        boolean adjusted = medicineService.adjustStock(medicine.getId(), quantity);
        if (!adjusted) {
            throw new IllegalArgumentException("Could not update stock for the selected medicine.");
        }
        InventoryModel entry = new InventoryModel(
                nextId(),
                LocalDateTime.now(),
                medicine.getId(),
                medicine.getName(),
                quantity,
                supplierId == null ? "" : supplierId,
                actor.getFullName()
        );
        repo.save(toRecord(entry));
        return entry;
    }

    private String nextId() {
        int max = 0;
        for (InventoryModel entry : getAll()) {
            String raw = entry.getId().replaceAll("\\D+", "");
            if (!raw.isEmpty()) {
                int id = Integer.parseInt(raw);
                if (id > max) {
                    max = id;
                }
            }
        }
        return "DEL-" + String.format("%04d", max + 1);
    }
}