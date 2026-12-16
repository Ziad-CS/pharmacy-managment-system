package com.pharmacy.medicine;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class MedicineModel {

    private String id;
    private String code;
    private String name;
    private String category;
    private double price;
    private int quantity;
    private int reorderLevel;
    private LocalDate expiryDate;
    private String supplierId;

    public MedicineModel() {
    }

    public MedicineModel(String id, String code, String name, String category, double price,
            int quantity, int reorderLevel, LocalDate expiryDate, String supplierId) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.expiryDate = expiryDate;
        this.supplierId = supplierId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public long getDaysToExpiry() {
        if (expiryDate == null) {
            return Long.MAX_VALUE;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    public boolean isExpiringSoon(int days) {
        if (expiryDate == null || isExpired()) {
            return false;
        }
        return getDaysToExpiry() <= days;
    }

    public boolean isOutOfStock() {
        return quantity <= 0;
    }

    public boolean isLowStock() {
        return quantity > 0 && quantity <= reorderLevel;
    }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}