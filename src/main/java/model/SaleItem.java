package model;

import java.util.ArrayList;
import java.util.List;

public class SaleItem {

    private final String medicineId;
    private final String medicineName;
    private final double unitPrice;
    private int quantity;

    public SaleItem(String medicineId, String medicineName, double unitPrice, int quantity) {
        this.medicineId = medicineId == null ? "" : medicineId.trim();
        this.medicineName = medicineName == null ? "" : medicineName.trim();
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getLineTotal() {
        return Math.round(unitPrice * quantity * 100) / 100.0;
    }

    @Override
    public String toString() {
        return quantity + " x " + medicineName;
    }
}
