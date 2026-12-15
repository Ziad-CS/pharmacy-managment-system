package service;

import com.pharmacy.common.DataFile;
import com.pharmacy.common.FileRepository;
import com.pharmacy.common.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import model.Sale;
import model.SaleItem;
import model.User;

public class SalesService {

    private static final int STOCK_COLUMN = 4;
    private static final int MEDICINE_COLUMNS = 6;
    private static final String INVOICE_PREFIX = "INV-";
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Repository sales;
    private final Repository medicines;

    public SalesService() {
        this(new FileRepository(DataFile.SALES), new FileRepository(DataFile.MEDICINE));
    }

    public SalesService(Repository sales, Repository medicines) {
        this.sales = sales;
        this.medicines = medicines;
    }

    public Sale createSale(User actor, String customerName, List<SaleItem> cart) throws ServiceException {
        if (cart == null || cart.isEmpty()) {
            throw new ServiceException("Add at least one medicine to the basket.");
        }

        List<SaleItem> items = new ArrayList<SaleItem>();
        for (int i = 0; i < cart.size(); i++) {
            SaleItem item = cart.get(i);
            if (item == null || item.getQuantity() <= 0) {
                throw new ServiceException("Every basket line needs a quantity of at least 1.");
            }
            items.add(new SaleItem(item.getMedicineId(), item.getMedicineName(),
                    item.getUnitPrice(), item.getQuantity()));
        }

        List<String> lines = medicines.findAll();
        int[] line = new int[items.size()];
        for (int i = 0; i < items.size(); i++) {
            line[i] = lineOf(lines, items.get(i).getMedicineId());
            if (line[i] < 0) {
                throw new ServiceException(items.get(i).getMedicineName() + " is not in the medicine file.");
            }
            int left = stockOf(lines.get(line[i]));
            for (int j = 0; j < i; j++) {
                if (line[j] == line[i]) {
                    left -= items.get(j).getQuantity();
                }
            }
            if (items.get(i).getQuantity() > left) {
                throw new ServiceException("Only " + Math.max(left, 0) + " of "
                        + items.get(i).getMedicineName() + " left in stock.");
            }
        }

        List<String> updated = new ArrayList<String>(lines);
        for (int i = 0; i < items.size(); i++) {
            String current = updated.get(line[i]);
            updated.set(line[i], withStock(current, stockOf(current) - items.get(i).getQuantity()));
        }

        List<String> written = new ArrayList<String>();
        try {
            for (int i = 0; i < updated.size(); i++) {
                if (!updated.get(i).equals(lines.get(i))) {
                    if (!medicines.update(keyOf(lines.get(i)), updated.get(i))) {
                        throw new ServiceException("The stock of " + items.get(0).getMedicineName()
                                + " could not be updated.");
                    }
                    written.add(lines.get(i));
                }
            }
        } catch (ServiceException failed) {
            putBack(written);
            throw failed;
        }

        Sale sale = new Sale(nextId(), LocalDateTime.now(), username(actor),
                customerName == null || customerName.trim().isEmpty() ? "Walk-in" : customerName.trim(), items);
        sales.save(sale.toLine());
        if (sales.findById(sale.getId()).trim().isEmpty()) {
            putBack(written);
            throw new ServiceException("The sale could not be saved. Check that the data folder exists.");
        }
        return sale;
    }

    public String receipt(Sale sale) {
        String rule = "------------------------------------------------------------------";
        StringBuilder text = new StringBuilder();
        text.append(rule).append('\n');
        text.append("                       PHARMACY RECEIPT\n");
        text.append(rule).append('\n');
        text.append("Invoice  : ").append(sale.getId()).append('\n');
        text.append("Date     : ").append(sale.getTimestamp().format(STAMP)).append('\n');
        text.append("Cashier  : ").append(sale.getCashier()).append('\n');
        text.append("Customer : ").append(sale.getCustomerName()).append('\n');
        text.append(rule).append('\n');
        text.append(pad("Code", 8)).append(' ')
                .append(pad("Medicine", 24)).append(' ')
                .append(lpad("Qty", 5)).append(' ')
                .append(lpad("Price", 10)).append(' ')
                .append(lpad("Total", 10)).append('\n');
        text.append(rule).append('\n');
        List<SaleItem> items = sale.getItems();
        for (int i = 0; i < items.size(); i++) {
            SaleItem item = items.get(i);
            text.append(pad(item.getMedicineId(), 8)).append(' ')
                    .append(pad(item.getMedicineName(), 24)).append(' ')
                    .append(lpad(String.valueOf(item.getQuantity()), 5)).append(' ')
                    .append(lpad(Sale.money(item.getUnitPrice()), 10)).append(' ')
                    .append(lpad(Sale.money(item.getLineTotal()), 10)).append('\n');
        }
        text.append(rule).append('\n');
        text.append("Items: ").append(sale.getItemCount())
                .append("   TOTAL EGP ").append(Sale.money(sale.getTotal())).append('\n');
        text.append(rule).append('\n');
        text.append("Thank you.\n");
        return text.toString();
    }

    public List<Sale> on(LocalDate date) {
        List<Sale> found = new ArrayList<Sale>();
        List<Sale> all = getAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getTimestamp().toLocalDate().equals(date)) {
                found.add(all.get(i));
            }
        }
        return found;
    }

    public List<Sale> getAll() {
        List<Sale> all = new ArrayList<Sale>();
        List<String> records = sales.findAll();
        for (int i = 0; i < records.size(); i++) {
            Sale sale = Sale.parse(records.get(i));
            if (sale != null) {
                all.add(sale);
            }
        }
        all.sort(new Comparator<Sale>() {
            @Override
            public int compare(Sale first, Sale second) {
                return second.getTimestamp().compareTo(first.getTimestamp());
            }
        });
        return all;
    }

    public List<Sale> byCashier(User actor, String username) {
        String who = username == null ? "" : username.trim();
        List<Sale> mine = new ArrayList<Sale>();
        List<Sale> all = getAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getCashier().equalsIgnoreCase(who)) {
                mine.add(all.get(i));
            }
        }
        return mine;
    }

    public Sale byId(User actor, String id) {
        String wanted = id == null ? "" : id.trim();
        List<Sale> all = getAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(wanted)) {
                return all.get(i);
            }
        }
        return null;
    }

    private String nextId() {
        int highest = 0;
        List<String> records = sales.findAll();
        for (int i = 0; i < records.size(); i++) {
            String[] parts = records.get(i).trim().split("\\|", -1);
            String id = parts[0].trim();
            if (id.startsWith(INVOICE_PREFIX)) {
                try {
                    highest = Math.max(highest, Integer.parseInt(id.substring(INVOICE_PREFIX.length()).trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        String number = String.valueOf(highest + 1);
        while (number.length() < 4) {
            number = "0" + number;
        }
        return INVOICE_PREFIX + number;
    }

    private int lineOf(List<String> lines, String medicineId) {
        String wanted = medicineId == null ? "" : medicineId.trim();
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).trim().split("\\|", -1);
            if (parts.length > 0 && parts[0].trim().equalsIgnoreCase(wanted)) {
                return i;
            }
            if (parts.length > 1 && parts[1].trim().equalsIgnoreCase(wanted)) {
                return i;
            }
        }
        return -1;
    }

    private int stockOf(String line) throws ServiceException {
        String[] parts = line.trim().split("\\|", -1);
        if (parts.length != MEDICINE_COLUMNS) {
            throw new ServiceException("The medicine file line for " + parts[0]
                    + " is not in the Code|Name|Category|Price|Stock|Expiry format.");
        }
        try {
            return Integer.parseInt(parts[STOCK_COLUMN].trim());
        } catch (NumberFormatException notANumber) {
            throw new ServiceException("The stock of " + parts[0] + " is not a whole number.");
        }
    }

    private String withStock(String line, int stock) {
        String[] parts = line.trim().split("\\|", -1);
        parts[STOCK_COLUMN] = String.valueOf(Math.max(stock, 0));
        StringBuilder rebuilt = new StringBuilder(parts[0]);
        for (int i = 1; i < parts.length; i++) {
            rebuilt.append('|').append(parts[i]);
        }
        return rebuilt.toString();
    }

    private String keyOf(String line) {
        return line.trim().split("\\|", -1)[0].trim();
    }

    private void putBack(List<String> originals) {
        for (int i = 0; i < originals.size(); i++) {
            medicines.update(keyOf(originals.get(i)), originals.get(i));
        }
    }

    private String username(User actor) {
        if (actor == null) {
            return "unknown";
        }
        String name = actor.getUsername();
        return name == null || name.trim().isEmpty() ? "unknown" : name.trim();
    }

    private static String pad(String text, int width) {
        String value = text == null ? "" : text;
        if (value.length() > width) {
            value = value.substring(0, width);
        }
        while (value.length() < width) {
            value = value + " ";
        }
        return value;
    }

    private static String lpad(String text, int width) {
        String value = text == null ? "" : text;
        while (value.length() < width) {
            value = " " + value;
        }
        return value;
    }
}
