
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


    // Convert SupplierModel to a String record
    private String toRecord(SupplierModel supplier) {

        String medicineCodes = String.join(
                ",",
                normalizeMedicineCodes(
                        supplier.getSuppliedMedicineCodes()
                )
        );

        return supplier.getId() + "|"
                + supplier.getSupplierName() + "|"
                + supplier.getPhoneNumber() + "|"
                + supplier.getEmail() + "|"
                + supplier.getAddress() + "|"
                + medicineCodes;
    }


    // Convert a String record to SupplierModel
    private SupplierModel toSupplier(String record) {

        if (record == null || record.isBlank()) {
            return null;
        }

        String[] data = record.split("\\|", -1);

        if (data.length != 6 || data[0].isBlank()) {
            return null;
        }

        return new SupplierModel(
                data[0],
                data[1],
                data[2],
                data[3],
                data[4],
                parseMedicineCodes(data[5])
        );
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

        String record = repo.findById(id.trim());

        return toSupplier(record);
    }


    // Add a new supplier
    public boolean add(SupplierModel supplier) {

        // 1. Validate supplier data
        if (isInvalidSupplier(supplier)) {
            return false;
        }

        // 2. Generate a new ID
        String newId = nextId();

        if (newId == null) {
            return false;
        }

        // 3. Create a normalized supplier
        SupplierModel newSupplier = normalizeSupplier(supplier);

        newSupplier.setId(newId);

        // 4. Convert supplier to String
        String record = toRecord(newSupplier);

        // 5. Save supplier
        repo.save(record);

        // 6. Verify that supplier was saved
        boolean saved = record.equals(repo.findById(newId));

        if (saved) {
            supplier.setId(newId);
        }

        return saved;
    }


    // Update an existing supplier
    public boolean update(SupplierModel supplier) {

        // 1. Validate supplier data
        if (isInvalidSupplier(supplier)
                || supplier.getId() == null
                || supplier.getId().isBlank()
                || hasRecordSeparator(supplier.getId())) {

            return false;
        }

        String supplierId = supplier.getId().trim();

        // 2. Check if supplier exists
        if (findById(supplierId) == null) {
            return false;
        }

        // 3. Create normalized supplier
        SupplierModel updatedSupplier =
                normalizeSupplier(supplier);

        updatedSupplier.setId(supplierId);

        // 4. Convert supplier to String
        String newRecord = toRecord(updatedSupplier);

        // 5. Update supplier in repository
        boolean updated = repo.update(supplierId, newRecord);

        // 6. Verify update
        return updated && newRecord.equals(
                repo.findById(supplierId)
        );
    }


    // Delete a supplier
    public boolean delete(String id) {

        // 1. Validate ID
        if (id == null || id.isBlank()
                || hasRecordSeparator(id)) {

            return false;
        }

        String supplierId = id.trim();

        // 2. Check if supplier exists
        if (findById(supplierId) == null) {
            return false;
        }

        // 3. Delete supplier
        boolean deleted = repo.delete(supplierId);

        // 4. Verify deletion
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

            boolean matchesName = containsIgnoreCase(
                    supplier.getSupplierName(), keyword
            );

            boolean matchesPhone = containsIgnoreCase(
                    supplier.getPhoneNumber(), keyword
            );

            boolean matchesEmail = containsIgnoreCase(
                    supplier.getEmail(), keyword
            );

            boolean matchesAddress = containsIgnoreCase(
                    supplier.getAddress(), keyword
            );

            boolean matchesId =
                    supplier.getId() != null
                            && supplier.getId()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword);

            boolean matchesMedicine = false;

            for (String code : supplier.getSuppliedMedicineCodes()) {

                if (containsIgnoreCase(code, keyword)) {
                    matchesMedicine = true;
                    break;
                }
            }

            if (matchesName || matchesPhone ||
                    matchesEmail || matchesAddress ||
                    matchesId || matchesMedicine) {

                result.add(supplier);
            }
        }

        return result;
    }


    // Add a medicine code to a supplier
    public boolean addMedicineCode(
            String supplierId,
            String medicineCode) {

        // 1. Validate medicine code
        if (isInvalidMedicineCode(medicineCode)) {
            return false;
        }

        // 2. Find supplier
        SupplierModel supplier = findById(supplierId);

        if (supplier == null) {
            return false;
        }

        // 3. Get current medicine codes
        List<String> codes =
                supplier.getSuppliedMedicineCodes();

        String newCode = medicineCode.trim();

        // 4. Prevent duplicate medicine codes
        if (containsMedicineCode(codes, newCode)) {
            return false;
        }

        // 5. Add new medicine code
        codes.add(newCode);

        supplier.setSuppliedMedicineCodes(codes);

        // 6. Save the updated supplier
        return update(supplier);
    }


    // Remove a medicine code from a supplier
    public boolean removeMedicineCode(
            String supplierId,
            String medicineCode) {

        // 1. Validate medicine code
        if (isInvalidMedicineCode(medicineCode)) {
            return false;
        }

        // 2. Find supplier
        SupplierModel supplier = findById(supplierId);

        if (supplier == null) {
            return false;
        }

        // 3. Get current medicine codes
        List<String> codes =
                supplier.getSuppliedMedicineCodes();

        // 4. Find and remove medicine code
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

        // 5. Save the updated supplier
        supplier.setSuppliedMedicineCodes(codes);

        return update(supplier);
    }


    // Generate the next available supplier ID
    private String nextId() {

        int max = 0;

        for (SupplierModel supplier : getAll()) {

            try {

                int id = Integer.parseInt(supplier.getId());

                if (id > max) {
                    max = id;
                }

            } catch (NumberFormatException e) {
                // Ignore non-numeric IDs
            }
        }

        if (max == Integer.MAX_VALUE) {
            return null;
        }

        return String.valueOf(max + 1);
    }


    // Check invalid supplier data
    private boolean isInvalidSupplier(SupplierModel supplier) {

        if (supplier == null) {
            return true;
        }

        if (supplier.getSupplierName() == null
                || supplier.getSupplierName().isBlank()) {

            return true;
        }

        if (supplier.getPhoneNumber() == null
                || supplier.getPhoneNumber().isBlank()) {

            return true;
        }

        // Prevent record separator characters
        if (hasRecordSeparator(supplier.getSupplierName())
                || hasRecordSeparator(supplier.getPhoneNumber())
                || hasRecordSeparator(supplier.getEmail())
                || hasRecordSeparator(supplier.getAddress())) {

            return true;
        }

        // Validate medicine codes
        List<String> codes =
                supplier.getSuppliedMedicineCodes();

        if (codes == null) {
            return true;
        }

        for (String code : codes) {

            if (code != null && !code.isBlank()) {

                if (hasRecordSeparator(code)
                        || code.contains(",")) {

                    return true;
                }
            }
        }

        return false;
    }


    // Check invalid medicine code
    private boolean isInvalidMedicineCode(String code) {

        return code == null
                || code.isBlank()
                || hasRecordSeparator(code)
                || code.contains(",");
    }


    // Check record separator characters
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


    // Remove empty and duplicate medicine codes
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


    // Check if medicine code already exists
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


    // Search helper
    private boolean containsIgnoreCase(
            String value,
            String keyword) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                .contains(keyword);
    }

}
