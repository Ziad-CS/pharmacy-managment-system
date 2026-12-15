package com.pharmacy.reports;

import com.pharmacy.common.DataFile;
import com.pharmacy.common.FileRepository;
import com.pharmacy.common.Repository;

import java.io.File;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReportsService {

    private final Repository repository;
    private static final int LOW_STOCK_THRESHOLD = 10;

    public ReportsService() {
        // التأكد من وجود فولدر data قبل ما FileRepository ينشئ الملفات جواه
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        this.repository = new FileRepository(DataFile.REPORTS);
    }

    /**
     * 1. تقرير المبيعات ليوم محدد (أو كل المبيعات لو التاريخ null)
     * صيغة السطر في SALES.txt:
     * InvoiceID|Date(YYYY-MM-DD)|Cashier|Customer|UnitsCount|TotalAmount
     */
    public ReportsModel generateSalesReport(LocalDate targetDate) {
        repository.changePath(DataFile.SALES);
        List<String> salesRecords = repository.findAll();

        double totalRevenue = 0.0;
        int receiptsCount = 0;
        int totalUnitsSold = 0;

        String dateLabel = (targetDate != null) ? targetDate.toString() : "All Dates";
        ReportsModel report = new ReportsModel(
                "REP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                "SALES",
                LocalDate.now(),
                ""
        );

        for (String line : salesRecords) {
            if (line == null || line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length < 6) continue;

            try {
                String invId = parts[0].trim();
                LocalDate saleDate = LocalDate.parse(parts[1].trim());
                String cashier = parts[2].trim();
                String customer = parts[3].trim();
                int units = Integer.parseInt(parts[4].trim());
                double total = Double.parseDouble(parts[5].trim());

                if (targetDate == null || saleDate.equals(targetDate)) {
                    totalRevenue += total;
                    receiptsCount++;
                    totalUnitsSold += units;
                    report.addRow(new String[]{
                            invId,
                            saleDate.toString(),
                            cashier,
                            customer,
                            String.valueOf(units),
                            String.format("EGP %.2f", total)
                    });
                }
            } catch (Exception ignored) {
                // تجاهل أي سطر غير مطابق للصيغة لمنع توقف البرنامج
            }
        }

        // تخزين الإحصائيات داخل الـ summary مفصولة بـ ; لسهولة قراءتها في بطاقات الـ UI
        report.setSummary(String.format("%.2f|%d|%d|Sales Report (%s)",
                totalRevenue, receiptsCount, totalUnitsSold, dateLabel));
        return report;
    }

    /**
     * 2. تقرير حالة المخزون (النافد والقريب من النفاد)
     * صيغة السطر في MEDICINE.txt:
     * MedCode|MedName|Category|Price|StockQuantity|ExpiryDate(YYYY-MM-DD)
     */
    public ReportsModel generateInventoryReport() {
        repository.changePath(DataFile.MEDICINE);
        List<String> medRecords = repository.findAll();

        int outOfStockCount = 0;
        int lowStockCount = 0;
        int normalStockCount = 0;

        ReportsModel report = new ReportsModel(
                "REP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                "INVENTORY",
                LocalDate.now(),
                ""
        );

        for (String line : medRecords) {
            if (line == null || line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length < 6) continue;

            try {
                String code = parts[0].trim();
                String name = parts[1].trim();
                String category = parts[2].trim();
                double price = Double.parseDouble(parts[3].trim());
                int stock = Integer.parseInt(parts[4].trim());

                String status;
                if (stock == 0) {
                    outOfStockCount++;
                    status = "OUT OF STOCK";
                } else if (stock <= LOW_STOCK_THRESHOLD) {
                    lowStockCount++;
                    status = "LOW STOCK";
                } else {
                    normalStockCount++;
                    status = "IN STOCK";
                }

                report.addRow(new String[]{
                        code,
                        name,
                        category,
                        String.format("EGP %.2f", price),
                        String.valueOf(stock),
                        status
                });
            } catch (Exception ignored) {
            }
        }

        report.setSummary(String.format("%d|%d|%d|Inventory Stock Status",
                outOfStockCount, lowStockCount, normalStockCount));
        return report;
    }

    /**
     * 3. تقرير الصلاحية (منتهي الصلاحية، وينتهي خلال 30 أو 90 يوم)
     */
    public ReportsModel generateExpiryReport() {
        repository.changePath(DataFile.MEDICINE);
        List<String> medRecords = repository.findAll();

        LocalDate today = LocalDate.now();
        int expiredCount = 0;
        int expiring30Count = 0;
        int expiring90Count = 0;

        ReportsModel report = new ReportsModel(
                "REP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                "EXPIRY",
                today,
                ""
        );

        for (String line : medRecords) {
            if (line == null || line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length < 6) continue;

            try {
                String code = parts[0].trim();
                String name = parts[1].trim();
                int stock = Integer.parseInt(parts[4].trim());
                LocalDate expiryDate = LocalDate.parse(parts[5].trim());

                long daysLeft = ChronoUnit.DAYS.between(today, expiryDate);
                String status;

                if (daysLeft < 0) {
                    expiredCount++;
                    status = "EXPIRED";
                } else if (daysLeft <= 30) {
                    expiring30Count++;
                    status = "EXPIRING <= 30 DAYS";
                } else if (daysLeft <= 90) {
                    expiring90Count++;
                    status = "EXPIRING <= 90 DAYS";
                } else {
                    status = "VALID (" + daysLeft + " days)";
                }

                report.addRow(new String[]{
                        code,
                        name,
                        String.valueOf(stock),
                        expiryDate.toString(),
                        daysLeft < 0 ? "0" : String.valueOf(daysLeft),
                        status
                });
            } catch (Exception ignored) {
            }
        }

        report.setSummary(String.format("%d|%d|%d|Medicine Expiry Report",
                expiredCount, expiring30Count, expiring90Count));
        return report;
    }

    /**
     * 4. حفظ التقرير في ملف data/REPORTS.txt
     */
    public void saveReport(ReportsModel report) {
        if (report == null) return;
        repository.changePath(DataFile.REPORTS);
        repository.save(report.toRecordString());
    }

    /**
     * 5. قراءة كل التقارير المحفوظة سابقاً من data/REPORTS.txt
     */
    public List<ReportsModel> getSavedReports() {
        repository.changePath(DataFile.REPORTS);
        List<String> lines = repository.findAll();
        List<ReportsModel> saved = new ArrayList<>();
        for (String line : lines) {
            ReportsModel model = ReportsModel.fromRecordString(line);
            if (model != null) {
                saved.add(model);
            }
        }
        return saved;
    }

    /**
     * 6. توليد بيانات تجريبية تلقائياً إذا كانت ملفات SALES و MEDICINE فارغة
     * (لتسهيل الاختبار الفوري قبل دمج باقي شغل التيم)
     */
    public void seedSampleDataIfEmpty() {
        LocalDate today = LocalDate.now();

        repository.changePath(DataFile.SALES);
        if (repository.findAll().isEmpty()) {
            repository.save("INV-0012|" + today + "|nour.pharm|Walk-in customer|2|37.00");
            repository.save("INV-0013|" + today + "|nour.pharm|Laila Fathy|2|86.50");
            repository.save("INV-0014|" + today + "|omar.pharm|Walk-in customer|2|156.00");
            repository.save("INV-0015|" + today.minusDays(1) + "|omar.pharm|Mostafa Gamal|4|183.50");
            repository.save("INV-0016|" + today.minusDays(2) + "|nour.pharm|Yara Hany|3|112.50");
        }

        repository.changePath(DataFile.MEDICINE);
        if (repository.findAll().isEmpty()) {
            repository.save("AMX-500|Amoxicillin 500mg|Antibiotic|46.00|12|" + today.minusDays(15));
            repository.save("AUG-1G|Augmentin 1g Tablets|Antibiotic|96.00|36|" + today.plusDays(13));
            repository.save("DERM-B|Bepanthen Cream 30g|Dermatology|88.00|44|" + today.plusDays(16));
            repository.save("CTR-10|Cetirizine 10mg|Antihistamine|24.00|8|" + today.plusDays(165));
            repository.save("GLC-850|Glucophage 850mg|Diabetes|52.00|0|" + today.plusDays(195));
            repository.save("CON-5|Concor 5mg Tablets|Cardiovascular|78.00|54|" + today.plusDays(65));
        }
    }
}
