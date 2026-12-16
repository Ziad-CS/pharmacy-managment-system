
package com.pharmacy.supplier;

import com.pharmacy.common.DataFile;
import com.pharmacy.common.FileRepository;
import com.pharmacy.common.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class SupplierService {

    // Repository for supplier data
    private final Repository repo =
            new FileRepository(DataFile.SUPPLIER);


    // New record format:
    // id|name|contactPerson|phone|email|address|medicineCodes

    // Convert SupplierModel to String
    private String toRecord(SupplierModel supplier) {

        String medicineCodes = String.join(
                ",",
                normalizeMedicineCodes(
                        supplier.getSuppliedMedicineCodes()
                )
        );

        return safeText(supplier.getId()) + "|"
                + safeText(supplier.getSupplierName()) + "|"
                + safeText(supplier.getContactPerson()) + "|"
                + safeText(supplier.getPhoneNumber()) + "|"
                + safeText(supplier.getEmail()) + "|"
                + safeText(supplier.getAddress()) + "|"
                + medicineCodes;
    }


    // Convert String record to SupplierModel
    // Supports both old and new record formats
    private SupplierModel toSupplier(String record) {

        if (record == null || record.isBlank()) {
            return null;
        }

        String[] data = record.split("\\|", -1);

        // New format: 7 fields
        if (data.length == 7 && !data[0].isBlank()) {

            return new SupplierModel(
                    data[0],
                    data[1],
                    data[2],
                    data[3],
                    data[4],
                    data[5],
                    parseMedicineCodes(data[6])
            );
        }

        // Old format: 6 fields
        if (data.length == 6 && !data[0].isBlank()) {

            return new SupplierModel(
                    data[0],
                    data[1],
                    "",
                    data[2],
                    data[3],
                    data[4],
                    parseMedicineCodes(data[5])
            );
        }

        return null;
    }


    // Get all suppliers
    public List<SupplierModel> getAll() {

        List<SupplierModel> suppliers = new ArrayList<>();
        List<String> records = repo.findAll();

        if (records == null) {
            return suppliers;
        }

        for (String record : records) {

            SupplierModel supplier = toSupplier(record);

            if (supplier != null) {
                suppliers.add(supplier);
            }
        }

        return suppliers;
    }


    // Find supplier by ID
    public SupplierModel findById(String id) {

        if (id == null || id.isBlank()
                || hasRecordSeparator(id)) {

            return null;
        }

        return toSupplier(repo.findById(id.trim()));
    }


    // Add a new supplier
    public boolean add(SupplierModel supplier) {

        if (isInvalidSupplier(supplier)) {
            return false;
        }

        // Generate a new ID
        String newId = nextId();

        if (newId == null) {
            return false;
        }

        // Create normalized supplier
        SupplierModel newSupplier = normalizeSupplier(supplier);
        newSupplier.setId(newId);

        // Convert to String
        String record = toRecord(newSupplier);

        // Save
        repo.save(record);

        // Verify saving
        boolean saved = record.equals(repo.findById(newId));

        if (saved) {
            supplier.setId(newId);
        }

        return saved;
    }


    // Update an existing supplier
    public boolean update(SupplierModel supplier) {

        if (isInvalidSupplier(supplier)
                || supplier.getId() == null
                || supplier.getId().isBlank()
                || hasRecordSeparator(supplier.getId())) {

            return false;
        }

        String supplierId = supplier.getId().trim();

        // Make sure supplier exists
        if (findById(supplierId) == null) {
            return false;
        }

        SupplierModel updatedSupplier = normalizeSupplier(supplier);
        updatedSupplier.setId(supplierId);

        String newRecord = toRecord(updatedSupplier);

        boolean updated = repo.update(supplierId, newRecord);

        return updated && newRecord.equals(
                repo.findById(supplierId)
        );
    }


    // Delete a supplier
    public boolean delete(String id) {

        if (id == null || id.isBlank()
                || hasRecordSeparator(id)) {

            return false;
        }

        String supplierId = id.trim();

        // Make sure supplier exists
        if (findById(supplierId) == null) {
            return false;
        }

        boolean deleted = repo.delete(supplierId);

        return deleted && repo.findById(supplierId) == null;
    }


    // Search suppliers
    public List<SupplierModel> search(String text) {

        List<SupplierModel> result = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return getAll();
        }

        String keyword = text.trim().toLowerCase(Locale.ROOT);

        for (SupplierModel supplier : getAll()) {

            boolean matches =
                    containsIgnoreCase(supplier.getId(), keyword)
                            || containsIgnoreCase(supplier.getSupplierName(), keyword)
                            || containsIgnoreCase(supplier.getContactPerson(), keyword)
                            || containsIgnoreCase(supplier.getPhoneNumber(), keyword)
                            || containsIgnoreCase(supplier.getEmail(), keyword)
                            || containsIgnoreCase(supplier.getAddress(), keyword);

            if (!matches) {

                for (String code : supplier.getSuppliedMedicineCodes()) {

                    if (containsIgnoreCase(code, keyword)) {
                        matches = true;
                        break;
                    }
                }
            }

            if (matches) {
                result.add(supplier);
            }
        }

        return result;
    }


    // Add a medicine code to a supplier
    public boolean addMedicineCode(
            String supplierId,
            String medicineCode) {

        if (isInvalidMedicineCode(medicineCode)) {
            return false;
        }

        SupplierModel supplier = findById(supplierId);

        if (supplier == null) {
            return false;
        }

        List<String> codes =
                supplier.getSuppliedMedicineCodes();

        String newCode = medicineCode.trim();

        if (containsMedicineCode(codes, newCode)) {
            return false;
        }

        codes.add(newCode);
        supplier.setSuppliedMedicineCodes(codes);

        return update(supplier);
    }


    // Remove a medicine code from a supplier
    public boolean removeMedicineCode(
            String supplierId,
            String medicineCode) {

        if (isInvalidMedicineCode(medicineCode)) {
            return false;
        }

        SupplierModel supplier = findById(supplierId);

        if (supplier == null) {
            return false;
        }

        List<String> codes =
                supplier.getSuppliedMedicineCodes();

        String targetCode = medicineCode.trim();
        boolean removed = false;

        for (int i = 0; i < codes.size(); i++) {

            if (codes.get(i).equalsIgnoreCase(targetCode)) {
                codes.remove(i);
                removed = true;
                break;
            }
        }

        if (!removed) {
            return false;
        }

        supplier.setSuppliedMedicineCodes(codes);

        return update(supplier);
    }


    // Generate the next available ID
    private String nextId() {

        int max = 0;

        for (SupplierModel supplier : getAll()) {

            try {
                int id = Integer.parseInt(supplier.getId());

                if (id > max) {
                    max = id;
                }

            } catch (NumberFormatException ignored) {
                // Ignore non-numeric IDs
            }
        }

        if (max == Integer.MAX_VALUE) {
            return null;
        }

        return String.valueOf(max + 1);
    }


    // Validate supplier data
    private boolean isInvalidSupplier(SupplierModel supplier) {

        if (supplier == null
                || supplier.getSupplierName() == null
                || supplier.getSupplierName().isBlank()
                || supplier.getPhoneNumber() == null
                || supplier.getPhoneNumber().isBlank()) {

            return true;
        }

        if (hasRecordSeparator(supplier.getSupplierName())
                || hasRecordSeparator(supplier.getContactPerson())
                || hasRecordSeparator(supplier.getPhoneNumber())
                || hasRecordSeparator(supplier.getEmail())
                || hasRecordSeparator(supplier.getAddress())) {

            return true;
        }

        List<String> codes =
                supplier.getSuppliedMedicineCodes();

        if (codes == null) {
            return true;
        }

        for (String code : codes) {

            if (code != null && !code.isBlank()
                    && (hasRecordSeparator(code)
                    || code.contains(","))) {

                return true;
            }
        }

        return false;
    }


    // Validate medicine code
    private boolean isInvalidMedicineCode(String code) {

        return code == null
                || code.isBlank()
                || hasRecordSeparator(code)
                || code.contains(",");
    }


    // Prevent breaking the text record format
    private boolean hasRecordSeparator(String value) {

        return value != null
                && (value.contains("|")
                || value.contains("\n")
                || value.contains("\r"));
    }


    // Create a normalized supplier
    private SupplierModel normalizeSupplier(
            SupplierModel supplier) {

        return new SupplierModel(
                supplier.getId(),
                supplier.getSupplierName().trim(),
                normalizeOptionalText(supplier.getContactPerson()),
                supplier.getPhoneNumber().trim(),
                normalizeOptionalText(supplier.getEmail()),
                normalizeOptionalText(supplier.getAddress()),
                normalizeMedicineCodes(
                        supplier.getSuppliedMedicineCodes()
                )
        );
    }


    // Normalize optional text fields
    private String normalizeOptionalText(String value) {
        return value == null ? "" : value.trim();
    }


    // Safely convert null values to empty text
    private String safeText(String value) {
        return value == null ? "" : value;
    }


    // Normalize medicine codes and remove duplicates
    private List<String> normalizeMedicineCodes(
            List<String> medicineCodes) {

        List<String> result = new ArrayList<>();

        if (medicineCodes == null) {
            return result;
        }

        for (String code : medicineCodes) {

            if (code == null || code.isBlank()) {
                continue;
            }

            String normalizedCode = code.trim();

            if (!containsMedicineCode(result, normalizedCode)) {
                result.add(normalizedCode);
            }
        }

        return result;
    }


    // Parse medicine codes from String
    private List<String> parseMedicineCodes(String codesText) {

        if (codesText == null || codesText.isBlank()) {
            return new ArrayList<>();
        }

        List<String> codes = Arrays.asList(
                codesText.split(",", -1)
        );

        return normalizeMedicineCodes(codes);
    }


    // Check whether a medicine code exists
    private boolean containsMedicineCode(
            List<String> codes,
            String medicineCode) {

        for (String code : codes) {

            if (code != null
                    && code.equalsIgnoreCase(medicineCode.trim())) {

                return true;
            }
        }

        return false;
    }


    // Case-insensitive search helper
    private boolean containsIgnoreCase(
            String value,
            String keyword) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                .contains(keyword);
    }

}
