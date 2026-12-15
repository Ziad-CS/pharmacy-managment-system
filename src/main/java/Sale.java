package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Sale {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    private final String id;
    private final LocalDateTime timestamp;
    private final String cashier;
    private final String customerName;
    private final List<SaleItem> items;

    public Sale(String id, LocalDateTime timestamp, String cashier, String customerName, List<SaleItem> items) {
        this.id = id == null ? "" : id.trim();
        this.timestamp = timestamp == null ? LocalDateTime.now() : timestamp;
        this.cashier = cashier == null ? "" : cashier.trim();
        this.customerName = customerName == null ? "" : customerName.trim();
        this.items = items == null ? new ArrayList<SaleItem>() : new ArrayList<SaleItem>(items);
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getCashier() {
        return cashier;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<SaleItem> getItems() {
        return new ArrayList<SaleItem>(items);
    }

    public int getItemCount() {
        int units = 0;
        for (int i = 0; i < items.size(); i++) {
            units += items.get(i).getQuantity();
        }
        return units;
    }

    public double getTotal() {
        double total = 0;
        for (int i = 0; i < items.size(); i++) {
            total += items.get(i).getLineTotal();
        }
        return Math.round(total * 100) / 100.0;
    }

    public String toLine() {
        StringBuilder line = new StringBuilder();
        line.append(id).append('|')
                .append(timestamp.format(DAY)).append('|')
                .append(flat(cashier)).append('|')
                .append(flat(customerName)).append('|')
                .append(getItemCount()).append('|')
                .append(money(getTotal())).append('|')
                .append(timestamp.format(CLOCK));
        for (int i = 0; i < items.size(); i++) {
            SaleItem item = items.get(i);
            line.append(';').append(flat(item.getMedicineId()))
                    .append('~').append(flat(item.getMedicineName()))
                    .append('~').append(money(item.getUnitPrice()))
                    .append('~').append(item.getQuantity());
        }
        return line.toString();
    }

    public static Sale parse(String record) {
        if (record == null) {
            return null;
        }
        String[] parts = record.trim().split("\\|", -1);
        if (parts.length < 6) {
            return null;
        }
        try {
            LocalDate day = LocalDate.parse(parts[1].trim());
            LocalTime time = LocalTime.MIDNIGHT;
            List<SaleItem> items = new ArrayList<SaleItem>();
            if (parts.length > 6) {
                String[] extras = parts[6].split(";");
                for (int i = 0; i < extras.length; i++) {
                    String token = extras[i].trim();
                    if (token.isEmpty()) {
                        continue;
                    }
                    if (i == 0) {
                        time = LocalTime.parse(token);
                        continue;
                    }
                    String[] fields = token.split("~", -1);
                    if (fields.length == 4) {
                        items.add(new SaleItem(fields[0].trim(), fields[1].trim(),
                                Double.parseDouble(fields[2].trim()), Integer.parseInt(fields[3].trim())));
                    }
                }
            }
            return new Sale(parts[0].trim(), LocalDateTime.of(day, time),
                    parts[2].trim(), parts[3].trim(), items);
        } catch (RuntimeException broken) {
            return null;
        }
    }

    public static String money(double value) {
        long cents = Math.round(value * 100);
        String fraction = String.valueOf(cents % 100);
        if (fraction.length() < 2) {
            fraction = "0" + fraction;
        }
        return cents / 100 + "." + fraction;
    }

    private static String flat(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("|", "/").replace(";", ",").replace("~", "-").trim();
    }

    @Override
    public String toString() {
        return id + " " + timestamp.format(DAY) + " " + timestamp.format(CLOCK) + " " + money(getTotal());
    }
}
