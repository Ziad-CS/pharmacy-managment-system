package com.pharmacy.reports;

import java.time.LocalDate;

public class ReportsModel {

    private LocalDate reportDate;
    private double dailySalesTotal;
    private int receiptsCount;
    private int unitsSold;
    private double totalStockValue;
    private int lowStockCount;
    private int expiryRiskCount;

    public ReportsModel() {
    }

    public ReportsModel(LocalDate reportDate, double dailySalesTotal, int receiptsCount, int unitsSold,
            double totalStockValue, int lowStockCount, int expiryRiskCount) {
        this.reportDate = reportDate;
        this.dailySalesTotal = dailySalesTotal;
        this.receiptsCount = receiptsCount;
        this.unitsSold = unitsSold;
        this.totalStockValue = totalStockValue;
        this.lowStockCount = lowStockCount;
        this.expiryRiskCount = expiryRiskCount;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public double getDailySalesTotal() {
        return dailySalesTotal;
    }

    public void setDailySalesTotal(double dailySalesTotal) {
        this.dailySalesTotal = dailySalesTotal;
    }

    public int getReceiptsCount() {
        return receiptsCount;
    }

    public void setReceiptsCount(int receiptsCount) {
        this.receiptsCount = receiptsCount;
    }

    public int getUnitsSold() {
        return unitsSold;
    }

    public void setUnitsSold(int unitsSold) {
        this.unitsSold = unitsSold;
    }

    public double getTotalStockValue() {
        return totalStockValue;
    }

    public void setTotalStockValue(double totalStockValue) {
        this.totalStockValue = totalStockValue;
    }

    public int getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(int lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public int getExpiryRiskCount() {
        return expiryRiskCount;
    }

    public void setExpiryRiskCount(int expiryRiskCount) {
        this.expiryRiskCount = expiryRiskCount;
    }
}