package repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Sale;
import model.SaleItem;

public class SaleRepository {

    private static final String SALES = "sales.txt";
    private static final String ITEMS = "sale_items.txt";

    public List<Sale> findAll() {
        List<Sale> sales = new ArrayList<>();
        for (String[] row : FileStore.read(SALES)) {
            Sale sale = new Sale();
            sale.setId(FileStore.text(row, 0));
            sale.setTimestamp(parse(FileStore.text(row, 1)));
            sale.setCashier(FileStore.text(row, 2));
            sale.setCustomerName(FileStore.text(row, 3));
            sales.add(sale);
        }
        for (String[] row : FileStore.read(ITEMS)) {
            Sale sale = byId(sales, FileStore.text(row, 0));
            if (sale != null) {
                sale.addItem(new SaleItem(
                        FileStore.text(row, 1),
                        FileStore.text(row, 2),
                        FileStore.number(row, 3),
                        FileStore.integer(row, 4)));
            }
        }
        return sales;
    }

    public Sale findById(String id) {
        return byId(findAll(), id);
    }

    public void append(Sale sale) {
        List<String[]> sales = FileStore.read(SALES);
        sales.add(new String[]{
            sale.getId(),
            sale.getTimestamp().toString(),
            sale.getCashier(),
            sale.getCustomerName() == null ? "" : sale.getCustomerName()
        });
        FileStore.write(SALES, sales);

        List<String[]> items = FileStore.read(ITEMS);
        for (SaleItem item : sale.getItems()) {
            items.add(new String[]{
                sale.getId(),
                item.getMedicineId(),
                item.getMedicineName(),
                String.valueOf(item.getUnitPrice()),
                String.valueOf(item.getQuantity())
            });
        }
        FileStore.write(ITEMS, items);
    }

    public String nextId() {
        int max = 0;
        for (Sale sale : findAll()) {
            String digits = sale.getId().replaceAll("[^0-9]", "");
            try {
                max = Math.max(max, Integer.parseInt(digits));
            } catch (NumberFormatException e) {
                max = max;
            }
        }
        return "INV-" + String.format("%04d", max + 1);
    }

    private Sale byId(List<Sale> sales, String id) {
        for (Sale sale : sales) {
            if (sale.getId().equals(id)) {
                return sale;
            }
        }
        return null;
    }

    private LocalDateTime parse(String text) {
        try {
            return LocalDateTime.parse(text.trim());
        } catch (RuntimeException e) {
            return LocalDateTime.now();
        }
    }
}
