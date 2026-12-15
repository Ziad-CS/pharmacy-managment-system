
package com.pharmacy.supplier;

import java.util.ArrayList;
import java.util.List;

public class SupplierModel {

    // Supplier attributes
    private String id;
    private String supplierName;
    private String phoneNumber;
    private String email;
    private String address;
    private List<String> suppliedMedicineCodes;


    // Default constructor
    public SupplierModel() {
        this.suppliedMedicineCodes = new ArrayList<>();
    }


    // Parameterized constructor
    public SupplierModel(
            String id,
            String supplierName,
            String phoneNumber,
            String email,
            String address,
            List<String> suppliedMedicineCodes) {

        this.id = id;
        this.supplierName = supplierName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;

        this.suppliedMedicineCodes = suppliedMedicineCodes == null
                ? new ArrayList<>()
                : new ArrayList<>(suppliedMedicineCodes);
    }


    // Getters and Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }


    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }


    public List<String> getSuppliedMedicineCodes() {
        return new ArrayList<>(suppliedMedicineCodes);
    }

    public void setSuppliedMedicineCodes(
            List<String> suppliedMedicineCodes) {

        this.suppliedMedicineCodes = suppliedMedicineCodes == null
                ? new ArrayList<>()
                : new ArrayList<>(suppliedMedicineCodes);
    }

}
