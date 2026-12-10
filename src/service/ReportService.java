package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Medicine;
import model.Role;
import model.Sale;
import model.User;
import repository.MedicineRepository;
import repository.SaleRepository;

public class ReportService {

    private final SaleRepository sales = new SaleRepository();
    private final MedicineRepository medicines = new MedicineRepository();

    public List<Sale> salesOn(User actor, LocalDate date) {
        AuthService.require(actor, Role.ADMIN);
        List<Sale> result = new ArrayList<>();
        for (Sale sale : sales.findAll()) {
            if (sale.getTimestamp().toLocalDate().equals(date)) {
                result.add(sale);
            }
        }
        result.sort((a, b) -> a.getTimestamp().compareTo(b.getTimestamp()));
        return result;
    }

    public double totalOn(User actor, LocalDate date) {
        double total = 0;
        for (Sale sale : salesOn(actor, date)) {
            total += sale.getTotal();
        }
        return SalesService.round(total);
    }

    public int unitsOn(User actor, LocalDate date) {
        int units = 0;
        for (Sale sale : salesOn(actor, date)) {
            units += sale.getItemCount();
        }
        return units;
    }

    public Map<LocalDate, Double> totalsForLastDays(User actor, int days) {
        AuthService.require(actor, Role.ADMIN);
        Map<LocalDate, Double> totals = new HashMap<>();
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        for (Sale sale : sales.findAll()) {
            LocalDate day = sale.getTimestamp().toLocalDate();
            if (!day.isBefore(start)) {
                Double current = totals.get(day);
                totals.put(day, (current == null ? 0 : current) + sale.getTotal());
            }
        }
        return totals;
    }

    public List<Medicine> stockReport(User actor) {
        AuthService.require(actor, Role.ADMIN);
        List<Medicine> all = medicines.findAll();
        all.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return all;
    }

    public double stockValue(User actor) {
        double value = 0;
        for (Medicine medicine : stockReport(actor)) {
            value += medicine.getPrice() * medicine.getQuantity();
        }
        return SalesService.round(value);
    }

    public List<Medicine> lowStock(User actor) {
        List<Medicine> result = new ArrayList<>();
        for (Medicine medicine : stockReport(actor)) {
            if (medicine.isLowStock()) {
                result.add(medicine);
            }
        }
        return result;
    }

    public List<Medicine> expiryRisk(User actor, int days) {
        List<Medicine> result = new ArrayList<>();
        for (Medicine medicine : stockReport(actor)) {
            if (medicine.isExpired() || medicine.isExpiringSoon(days)) {
                result.add(medicine);
            }
        }
        result.sort((a, b) -> Long.compare(a.getDaysToExpiry(), b.getDaysToExpiry()));
        return result;
    }
}
