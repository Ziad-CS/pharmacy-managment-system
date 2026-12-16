package com.pharmacy.reports;

import com.pharmacy.common.Session;
import com.pharmacy.medicine.MedicineModel;
import com.pharmacy.medicine.MedicineService;
import com.pharmacy.sales.SalesModel;
import com.pharmacy.sales.SalesService;
import com.pharmacy.user.Role;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportsService {

    private final SalesService salesService = new SalesService();
    private final MedicineService medicineService = new MedicineService();

    public ReportsService() {
    }

    public ReportsModel generateSummary(LocalDate date) {
        Session.requireRole(Role.ADMIN);
        List<SalesModel> sales = salesOn(date);
        double total = 0;
        int units = 0;
        for (SalesModel s : sales) {
            total += s.getTotal();
            units += s.getItemCount();
        }
        return new ReportsModel(
                date,
                total,
                sales.size(),
                units,
                stockValue(),
                lowStock().size(),
                expiryRisk(90).size()
        );
    }

    public List<SalesModel> salesOn(LocalDate date) {
        Session.requireRole(Role.ADMIN);
        return salesService.on(date);
    }

    public Map<LocalDate, Double> totalsForLastDays(int days) {
        Session.requireRole(Role.ADMIN);
        Map<LocalDate, Double> map = new LinkedHashMap<>();
        List<SalesModel> all = salesService.getAll();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            double sum = 0;
            for (SalesModel sale : all) {
                if (sale.getTimestamp().toLocalDate().equals(day)) {
                    sum += sale.getTotal();
                }
            }
            map.put(day, sum);
        }
        return map;
    }

    public List<MedicineModel> stockReport() {
        Session.requireRole(Role.ADMIN);
        return medicineService.getAll();
    }

    public double stockValue() {
        Session.requireRole(Role.ADMIN);
        double sum = 0;
        for (MedicineModel m : medicineService.getAll()) {
            sum += m.getPrice() * m.getQuantity();
        }
        return sum;
    }

    public List<MedicineModel> lowStock() {
        Session.requireRole(Role.ADMIN);
        return medicineService.lowStock();
    }

    public List<MedicineModel> expiryRisk(int days) {
        Session.requireRole(Role.ADMIN);
        List<MedicineModel> risk = new ArrayList<>(medicineService.expired());
        risk.addAll(medicineService.expiringSoon(days));
        return risk;
    }
}