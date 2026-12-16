package com.pharmacy.sales;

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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SalesService {

    private final Repository repo = new FileRepository(DataFile.SALES);
    private final MedicineService medicineService = new MedicineService();

    public SalesService() {
    }

    private String toRecord(SalesModel sale) {
        StringBuilder itemsBuilder = new StringBuilder();
        for (int i = 0; i < sale.getItems().size(); i++) {
            SalesModel.SaleItem item = sale.getItems().get(i);
            if (i > 0) {
                itemsBuilder.append(";");
            }
            String cleanName = item.getMedicineName().replace("|", " ").replace(":", " ").replace(";", " ");
            itemsBuilder.append(item.getMedicineId())
                    .append(":").append(cleanName)
                    .append(":").append(item.getUnitPrice())
                    .append(":").append(item.getQuantity());
        }
        String customer = (sale.getCustomerName() == null || sale.getCustomerName().isBlank())
                ? "Walk-in customer" : sale.getCustomerName().replace("|", " ").trim();
        return sale.getId() + "|" + sale.getTimestamp().toString() + "|" + sale.getCashier()
                + "|" + customer + "|" + sale.getTotal() + "|" + itemsBuilder;
    }

    private SalesModel toSale(String record) {
        String[] p = record.split("\\|", -1);
        List<SalesModel.SaleItem> items = new ArrayList<>();
        if (p.length > 5 && !p[5].isBlank()) {
            for (String rawItem : p[5].split(";")) {
                String[] parts = rawItem.split(":");
                if (parts.length == 4) {
                    items.add(new SalesModel.SaleItem(
                            parts[0],
                            parts[1],
                            Double.parseDouble(parts[2]),
                            Integer.parseInt(parts[3])
                    ));
                }
            }
        }
        return new SalesModel(
                p[0],
                LocalDateTime.parse(p[1]),
                p[2],
                p[3],
                items,
                Double.parseDouble(p[4])
        );
    }

    public List<SalesModel> getAll() {
        List<SalesModel> list = new ArrayList<>();
        for (String line : repo.findAll()) {
            if (!line.trim().isEmpty()) {
                list.add(toSale(line));
            }
        }
        Collections.reverse(list);
        return list;
    }

    public List<SalesModel> on(LocalDate date) {
        List<SalesModel> result = new ArrayList<>();
        for (SalesModel sale : getAll()) {
            if (sale.getTimestamp().toLocalDate().equals(date)) {
                result.add(sale);
            }
        }
        return result;
    }

    public List<SalesModel> byCashier(String username) {
        List<SalesModel> result = new ArrayList<>();
        if (username == null) {
            return result;
        }
        for (SalesModel sale : getAll()) {
            if (sale.getCashier().equalsIgnoreCase(username.trim())) {
                result.add(sale);
            }
        }
        return result;
    }

    public SalesModel createSale(String customerName, List<SalesModel.SaleItem> items) {
        Session.requireRole(Role.PHARMACIST);
        UserModel actor = Session.getCurrentUser();
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Basket cannot be empty.");
        }

        double total = 0;
        List<SalesModel.SaleItem> cleanItems = new ArrayList<>();
        for (SalesModel.SaleItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Item quantity must be at least 1.");
            }
            MedicineModel med = medicineService.findById(item.getMedicineId());
            if (med == null) {
                throw new IllegalArgumentException("Medicine not found: " + item.getMedicineName());
            }
            if (med.isExpired()) {
                throw new IllegalArgumentException(med.getName() + " is expired and cannot be sold.");
            }
            if (item.getQuantity() > med.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for " + med.getName() + ". Available: " + med.getQuantity());
            }
            SalesModel.SaleItem snapshot = new SalesModel.SaleItem(
                    med.getId(), med.getName(), med.getPrice(), item.getQuantity());
            cleanItems.add(snapshot);
            total += snapshot.getLineTotal();
        }

        for (SalesModel.SaleItem item : cleanItems) {
            boolean deducted = medicineService.adjustStock(item.getMedicineId(), -item.getQuantity());
            if (!deducted) {
                throw new IllegalStateException("Failed to update stock for " + item.getMedicineName());
            }
        }

        String customer = (customerName == null || customerName.isBlank())
                ? "Walk-in customer" : customerName.trim();
        SalesModel sale = new SalesModel(
                nextId(),
                LocalDateTime.now(),
                actor.getUsername(),
                customer,
                cleanItems,
                total
        );
        repo.save(toRecord(sale));
        return sale;
    }

    public String receipt(SalesModel sale) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("        APOTHECA PHARMACY SUITE         \n");
        sb.append("========================================\n");
        sb.append("Invoice  : ").append(sale.getId()).append("\n");
        sb.append("Date     : ").append(sale.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
        sb.append("Cashier  : ").append(sale.getCashier()).append("\n");
        sb.append("Customer : ").append(sale.getCustomerName()).append("\n");
        sb.append("----------------------------------------\n");
        for (SalesModel.SaleItem item : sale.getItems()) {
            sb.append(String.format("%-22s x%-3d %10.2f\n",
                    trimName(item.getMedicineName(), 22),
                    item.getQuantity(),
                    item.getLineTotal()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL (EGP)                 %11.2f\n", sale.getTotal()));
        sb.append("========================================\n");
        sb.append("       Thank you for your visit!        \n");
        return sb.toString();
    }

    private String trimName(String name, int max) {
        if (name.length() <= max) {
            return name;
        }
        return name.substring(0, max - 1) + ".";
    }

    private String nextId() {
        int max = 0;
        for (SalesModel sale : getAll()) {
            String raw = sale.getId().replaceAll("\\D+", "");
            if (!raw.isEmpty()) {
                int id = Integer.parseInt(raw);
                if (id > max) {
                    max = id;
                }
            }
        }
        return "INV-" + String.format("%04d", max + 1);
    }
    
    public SalesModel findById(String id) {
      if (id == null) {
          return null;
      }
      for (SalesModel sale : getAll()) {
          if (sale.getId().equals(id)) {
              return sale;
          }
      }
      return null;
    }
}