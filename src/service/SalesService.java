package service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.Medicine;
import model.Role;
import model.Sale;
import model.SaleItem;
import model.User;
import repository.MedicineRepository;
import repository.SaleRepository;

public class SalesService {

    public static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private final SaleRepository sales = new SaleRepository();
    private final MedicineRepository medicines = new MedicineRepository();

    public Sale createSale(User actor, String customerName, List<SaleItem> items) throws ServiceException {
        AuthService.require(actor, Role.PHARMACIST, Role.ADMIN);
        if (items == null || items.isEmpty()) {
            throw new ServiceException("Add at least one medicine to the sale.");
        }
        List<Medicine> stock = medicines.findAll();
        for (SaleItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new ServiceException("Quantity for " + item.getMedicineName() + " must be at least 1.");
            }
            Medicine medicine = find(stock, item.getMedicineId());
            if (medicine == null) {
                throw new ServiceException(item.getMedicineName() + " is no longer in the catalogue.");
            }
            if (medicine.isExpired()) {
                throw new ServiceException(medicine.getName() + " is expired and cannot be sold.");
            }
            if (item.getQuantity() > medicine.getQuantity()) {
                throw new ServiceException("Only " + medicine.getQuantity() + " of " + medicine.getName()
                        + " in stock. Reduce the quantity to continue.");
            }
        }
        for (SaleItem item : items) {
            Medicine medicine = find(stock, item.getMedicineId());
            medicine.setQuantity(medicine.getQuantity() - item.getQuantity());
        }
        medicines.saveAll(stock);

        Sale sale = new Sale();
        sale.setId(sales.nextId());
        sale.setTimestamp(LocalDateTime.now());
        sale.setCashier(actor.getUsername());
        sale.setCustomerName(customerName == null || customerName.trim().isEmpty()
                ? "Walk-in customer" : customerName.trim());
        for (SaleItem item : items) {
            sale.addItem(new SaleItem(item.getMedicineId(), item.getMedicineName(),
                    item.getUnitPrice(), item.getQuantity()));
        }
        sales.append(sale);
        return sale;
    }

    public List<Sale> all(User actor) {
        AuthService.require(actor, Role.PHARMACIST, Role.ADMIN);
        List<Sale> list = sales.findAll();
        list.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
        return list;
    }

    public List<Sale> byCashier(User actor, String username) {
        List<Sale> result = new ArrayList<>();
        for (Sale sale : all(actor)) {
            if (sale.getCashier().equalsIgnoreCase(username)) {
                result.add(sale);
            }
        }
        return result;
    }

    public List<Sale> on(User actor, LocalDate date) {
        List<Sale> result = new ArrayList<>();
        for (Sale sale : all(actor)) {
            if (sale.getTimestamp().toLocalDate().equals(date)) {
                result.add(sale);
            }
        }
        return result;
    }

    public Sale byId(User actor, String id) {
        AuthService.require(actor, Role.PHARMACIST, Role.ADMIN);
        return sales.findById(id);
    }

    public double totalOf(List<Sale> list) {
        double total = 0;
        for (Sale sale : list) {
            total += sale.getTotal();
        }
        return round(total);
    }

    public String receipt(Sale sale) {
        StringBuilder sb = new StringBuilder();
        sb.append("APOTHECA PHARMACY\n");
        sb.append("12 Nile Corniche, Maadi, Cairo\n");
        sb.append("Tax ID 512-884-091\n");
        sb.append("--------------------------------\n");
        sb.append("Receipt   ").append(sale.getId()).append('\n');
        sb.append("Date      ").append(sale.getTimestamp().format(STAMP)).append('\n');
        sb.append("Cashier   ").append(sale.getCashier()).append('\n');
        sb.append("Customer  ").append(sale.getCustomerName()).append('\n');
        sb.append("--------------------------------\n");
        for (SaleItem item : sale.getItems()) {
            sb.append(item.getMedicineName()).append('\n');
            sb.append(String.format("  %d x %.2f", item.getQuantity(), item.getUnitPrice()));
            sb.append(String.format("%24s", String.format("%.2f", item.getLineTotal()))).append('\n');
        }
        sb.append("--------------------------------\n");
        sb.append(String.format("Items%29d%n", sale.getItemCount()));
        sb.append(String.format("TOTAL EGP%24.2f%n", sale.getTotal()));
        sb.append("--------------------------------\n");
        sb.append("Keep this receipt for returns\n");
        sb.append("within 14 days.\n");
        return sb.toString();
    }

    public static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private Medicine find(List<Medicine> list, String id) {
        for (Medicine medicine : list) {
            if (medicine.getId().equals(id)) {
                return medicine;
            }
        }
        return null;
    }
}
