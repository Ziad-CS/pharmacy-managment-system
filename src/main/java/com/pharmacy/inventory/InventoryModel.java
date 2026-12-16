package com.pharmacy.inventory;

import java.time.LocalDateTime;

public class InventoryModel {

    private String id;
    private LocalDateTime timestamp;
    private String medicineId;
    private String medicineName;
    private int quantity;
    private String supplierId;
    private String recordedBy;

    public InventoryModel() {
    }

    public InventoryModel(String id, LocalDateTime timestamp, String medicineId, String medicineName,
            int quantity, String supplierId, String recordedBy) {
        this.id = id;
        this.timestamp = timestamp;
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.supplierId = supplierId;
        this.recordedBy = recordedBy;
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }
}