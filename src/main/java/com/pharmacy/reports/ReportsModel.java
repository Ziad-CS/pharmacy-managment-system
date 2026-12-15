package com.pharmacy.reports;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportsModel {
    private String reportId;
    private String reportType;      // SALES, INVENTORY, EXPIRY
    private LocalDate generatedDate;
    private String summary;
    private List<String[]> tableRows; // صفوف الجدول للعرض في الـ UI

    public ReportsModel() {
        this.tableRows = new ArrayList<>();
    }

    public ReportsModel(String reportId, String reportType, LocalDate generatedDate, String summary) {
        this.reportId = reportId;
        this.reportType = reportType;
        this.generatedDate = generatedDate;
        this.summary = summary;
        this.tableRows = new ArrayList<>();
    }

    // تحويل التقرير لسطر نصي مفصول بـ | عشان يتخزن في data/REPORTS.txt
    public String toRecordString() {
        String cleanSummary = summary != null ? summary.replace("|", "-") : "";
        return reportId + "|" + reportType + "|" + generatedDate + "|" + cleanSummary;
    }

    // استرجاع التقرير من سطر نصي جاي من FileRepository
    public static ReportsModel fromRecordString(String record) {
        if (record == null || record.trim().isEmpty()) return null;
        String[] parts = record.split("\\|");
        if (parts.length < 4) return null;

        return new ReportsModel(
                parts[0].trim(),
                parts[1].trim(),
                LocalDate.parse(parts[2].trim()),
                parts[3].trim()
        );
    }

    public void addRow(String[] row) {
        this.tableRows.add(row);
    }

    // Getters and Setters (Encapsulation)
    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public LocalDate getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(LocalDate generatedDate) { this.generatedDate = generatedDate; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public List<String[]> getTableRows() { return tableRows; }
    public void setTableRows(List<String[]> tableRows) { this.tableRows = tableRows; }
}
