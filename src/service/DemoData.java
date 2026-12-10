package service;

import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Medicine;
import model.Replenishment;
import model.Role;
import model.Sale;
import model.SaleItem;
import model.Supplier;
import model.User;
import repository.FileStore;
import repository.MedicineRepository;
import repository.ReplenishmentRepository;
import repository.SaleRepository;
import repository.SupplierRepository;
import repository.UserRepository;

public final class DemoData {

    private DemoData() {
    }

    public static void seedIfEmpty() {
        FileStore.ensureBase();
        if (Files.exists(FileStore.file("users.txt"))) {
            return;
        }
        seedUsers();
        seedSuppliers();
        seedMedicines();
        seedReplenishments();
        seedSales();
    }

    private static void seedUsers() {
        List<User> users = new ArrayList<>();
        users.add(new User("U001", "Abdelrahman Zayan", "admin", "admin123", Role.ADMIN, true));
        users.add(new User("U002", "Nour Hassan", "nour.pharm", "pass123", Role.PHARMACIST, true));
        users.add(new User("U003", "Salma Ibrahim", "salma.stock", "pass123", Role.INVENTORY, true));
        users.add(new User("U004", "Omar Khaled", "omar.pharm", "pass123", Role.PHARMACIST, true));
        users.add(new User("U005", "Dina Farouk", "dina.admin", "pass123", Role.ADMIN, true));
        users.add(new User("U006", "Youssef Adel", "youssef.pharm", "pass123", Role.PHARMACIST, false));
        new UserRepository().saveAll(users);
    }

    private static void seedSuppliers() {
        List<Supplier> suppliers = new ArrayList<>();
        suppliers.add(new Supplier("S001", "Nile Pharma Distribution", "Yasmine Fouad",
                "0100 234 8871", "orders@nilepharma.com.eg", "14 El-Salam Road, Nasr City, Cairo"));
        suppliers.add(new Supplier("S002", "Cairo Medical Supply", "Karim Adel",
                "0111 907 5520", "sales@cairomed.com.eg", "3 Giza Street, Dokki, Giza"));
        suppliers.add(new Supplier("S003", "Delta Wholesale Drugs", "Mona Serag",
                "0122 445 9013", "hello@deltadrugs.com.eg", "27 Corniche El-Nil, Mansoura"));
        new SupplierRepository().saveAll(suppliers);
    }

    private static void seedMedicines() {
        List<Medicine> list = new ArrayList<>();
        list.add(medicine("M001", "PCM-500", "Panadol 500mg Tablets", "Analgesic", 18.50, 240, 40, 430, "S001"));
        list.add(medicine("M002", "AUG-1G", "Augmentin 1g Tablets", "Antibiotic", 96.00, 36, 20, 18, "S002"));
        list.add(medicine("M003", "CTR-10", "Cetirizine 10mg Tablets", "Antihistamine", 24.00, 8, 15, 170, "S001"));
        list.add(medicine("M004", "OMP-20", "Omeprazole 20mg Capsules", "Gastrointestinal", 41.75, 96, 25, 80, "S003"));
        list.add(medicine("M005", "VITC-500", "Vitamin C 500mg Effervescent", "Vitamin", 62.50, 130, 30, 340, "S003"));
        list.add(medicine("M006", "CON-5", "Concor 5mg Tablets", "Cardiovascular", 78.00, 54, 20, 41, "S002"));
        list.add(medicine("M007", "VENT-100", "Ventolin Inhaler 100mcg", "Respiratory", 55.00, 22, 12, 110, "S001"));
        list.add(medicine("M008", "DERM-B", "Bepanthen Cream 30g", "Dermatology", 88.00, 44, 15, 21, "S002"));
        list.add(medicine("M009", "GLC-850", "Glucophage 850mg Tablets", "Diabetes", 52.00, 0, 20, 200, "S003"));
        list.add(medicine("M010", "EYE-T", "Tears Naturale Eye Drops", "Other", 34.50, 61, 20, 290, "S001"));
        list.add(medicine("M011", "AMX-500", "Amoxicillin 500mg Capsules", "Antibiotic", 46.00, 12, 18, -14, "S002"));
        list.add(medicine("M012", "IBP-400", "Ibuprofen 400mg Tablets", "Analgesic", 29.00, 150, 35, 320, "S003"));
        new MedicineRepository().saveAll(list);
    }

    private static Medicine medicine(String id, String code, String name, String category, double price,
            int quantity, int reorder, int daysToExpiry, String supplierId) {
        Medicine medicine = new Medicine();
        medicine.setId(id);
        medicine.setCode(code);
        medicine.setName(name);
        medicine.setCategory(category);
        medicine.setPrice(price);
        medicine.setQuantity(quantity);
        medicine.setReorderLevel(reorder);
        medicine.setExpiryDate(LocalDate.now().plusDays(daysToExpiry));
        medicine.setSupplierId(supplierId);
        return medicine;
    }

    private static void seedReplenishments() {
        ReplenishmentRepository repository = new ReplenishmentRepository();
        repository.append(replenishment("RC-0001", LocalDateTime.now().minusDays(4).withHour(9).withMinute(20),
                "M001", "Panadol 500mg Tablets", 200, "S001", "salma.stock"));
        repository.append(replenishment("RC-0002", LocalDateTime.now().minusDays(3).withHour(11).withMinute(5),
                "M005", "Vitamin C 500mg Effervescent", 100, "S003", "salma.stock"));
        repository.append(replenishment("RC-0003", LocalDateTime.now().minusDays(1).withHour(16).withMinute(42),
                "M004", "Omeprazole 20mg Capsules", 60, "S003", "admin"));
        repository.append(replenishment("RC-0004", LocalDateTime.now().withHour(8).withMinute(55),
                "M012", "Ibuprofen 400mg Tablets", 120, "S003", "salma.stock"));
    }

    private static Replenishment replenishment(String id, LocalDateTime when, String medicineId, String name,
            int quantity, String supplierId, String by) {
        Replenishment entry = new Replenishment();
        entry.setId(id);
        entry.setTimestamp(when);
        entry.setMedicineId(medicineId);
        entry.setMedicineName(name);
        entry.setQuantity(quantity);
        entry.setSupplierId(supplierId);
        entry.setRecordedBy(by);
        return entry;
    }

    private static void seedSales() {
        SaleRepository repository = new SaleRepository();
        int counter = 1;
        counter = sale(repository, counter, LocalDateTime.now().minusDays(5).withHour(10).withMinute(12),
                "nour.pharm", "Mariam Said", item("M001", "Panadol 500mg Tablets", 18.50, 2),
                item("M005", "Vitamin C 500mg Effervescent", 62.50, 1));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(5).withHour(15).withMinute(40),
                "omar.pharm", "Walk-in customer", item("M004", "Omeprazole 20mg Capsules", 41.75, 1));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(4).withHour(9).withMinute(35),
                "nour.pharm", "Hassan Ali", item("M002", "Augmentin 1g Tablets", 96.00, 2),
                item("M012", "Ibuprofen 400mg Tablets", 29.00, 1));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(4).withHour(17).withMinute(2),
                "nour.pharm", "Walk-in customer", item("M010", "Tears Naturale Eye Drops", 34.50, 1));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(3).withHour(11).withMinute(18),
                "omar.pharm", "Sara Mostafa", item("M006", "Concor 5mg Tablets", 78.00, 1),
                item("M001", "Panadol 500mg Tablets", 18.50, 3));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(3).withHour(19).withMinute(45),
                "nour.pharm", "Walk-in customer", item("M007", "Ventolin Inhaler 100mcg", 55.00, 1));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(2).withHour(10).withMinute(5),
                "nour.pharm", "Ahmed Zaki", item("M008", "Bepanthen Cream 30g", 88.00, 1),
                item("M003", "Cetirizine 10mg Tablets", 24.00, 2));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(2).withHour(14).withMinute(28),
                "omar.pharm", "Walk-in customer", item("M005", "Vitamin C 500mg Effervescent", 62.50, 2));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(1).withHour(11).withMinute(50),
                "nour.pharm", "Nada Kamal", item("M001", "Panadol 500mg Tablets", 18.50, 4),
                item("M004", "Omeprazole 20mg Capsules", 41.75, 1));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(1).withHour(16).withMinute(12),
                "nour.pharm", "Walk-in customer", item("M002", "Augmentin 1g Tablets", 96.00, 1));
        counter = sale(repository, counter, LocalDateTime.now().minusDays(1).withHour(18).withMinute(33),
                "omar.pharm", "Kareem Samir", item("M012", "Ibuprofen 400mg Tablets", 29.00, 2),
                item("M010", "Tears Naturale Eye Drops", 34.50, 1));
        counter = sale(repository, counter, LocalDateTime.now().withHour(9).withMinute(12),
                "nour.pharm", "Walk-in customer", item("M001", "Panadol 500mg Tablets", 18.50, 2));
        counter = sale(repository, counter, LocalDateTime.now().withHour(10).withMinute(41),
                "nour.pharm", "Laila Fathy", item("M005", "Vitamin C 500mg Effervescent", 62.50, 1),
                item("M003", "Cetirizine 10mg Tablets", 24.00, 1));
        counter = sale(repository, counter, LocalDateTime.now().withHour(12).withMinute(6),
                "omar.pharm", "Walk-in customer", item("M006", "Concor 5mg Tablets", 78.00, 2));
        counter = sale(repository, counter, LocalDateTime.now().withHour(14).withMinute(23),
                "nour.pharm", "Mostafa Gamal", item("M002", "Augmentin 1g Tablets", 96.00, 1),
                item("M001", "Panadol 500mg Tablets", 18.50, 1),
                item("M010", "Tears Naturale Eye Drops", 34.50, 2));
        counter = sale(repository, counter, LocalDateTime.now().withHour(16).withMinute(48),
                "nour.pharm", "Walk-in customer", item("M008", "Bepanthen Cream 30g", 88.00, 1));
        sale(repository, counter, LocalDateTime.now().withHour(18).withMinute(9),
                "omar.pharm", "Yara Hany", item("M004", "Omeprazole 20mg Capsules", 41.75, 2),
                item("M012", "Ibuprofen 400mg Tablets", 29.00, 1));
    }

    private static int sale(SaleRepository repository, int counter, LocalDateTime when, String cashier,
            String customer, SaleItem... items) {
        Sale sale = new Sale();
        sale.setId("INV-" + String.format("%04d", counter));
        sale.setTimestamp(when);
        sale.setCashier(cashier);
        sale.setCustomerName(customer);
        for (SaleItem item : items) {
            sale.addItem(item);
        }
        repository.append(sale);
        return counter + 1;
    }

    private static SaleItem item(String id, String name, double price, int quantity) {
        return new SaleItem(id, name, price, quantity);
    }
}
