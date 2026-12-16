package com.pharmacy.sales;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SalesModel {

    private String id;
    private LocalDateTime timestamp;
    private String cashier;
    private String customerName;
    private List<SaleItem> items;
    private double total;

    public SalesModel() {
        this.items = new ArrayList<>();
    }

    public SalesModel(String id, LocalDateTime timestamp, String cashier, String customerName,
            List<SaleItem> items, double total) {
        this.id = id;
        this.timestamp = timestamp;
        this.cashier = cashier;
        this.customerName = customerName;
        this.items = items == null ? new ArrayList<>() : items;
        this.total = total;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getCashier() {
        return cashier;
    }

    public void setCashier(String cashier) {
        this.cashier = cashier;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public int getItemCount() {
        int count = 0;
        for (SaleItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    public static class SaleItem {

        private String medicineId;
        private String medicineName;
        private double unitPrice;
        private int quantity;

        public SaleItem() {
        }

        public SaleItem(String medicineId, String medicineName, double unitPrice, int quantity) {
            this.medicineId = medicineId;
            this.medicineName = medicineName;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }

        public String getMedicineId() {
            return medicineId;
        }

        public void setMedicineId(String medicineId) {
            this.medicineId = medicineId;
        }

        public String getMedicineName() {
            return medicineName;
        }

        public void setMedicineName(String medicineName) {
            this.medicineName = medicineName;
        }

        public double getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(double unitPrice) {
            this.unitPrice = unitPrice;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getLineTotal() {
            return unitPrice * quantity;
        }
    }
}