package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.Medicine;
import model.Role;
import model.User;
import repository.MedicineRepository;

public class MedicineService {

    public static final String[] CATEGORIES = {
        "Analgesic", "Antibiotic", "Antihistamine", "Cardiovascular", "Dermatology",
        "Diabetes", "Gastrointestinal", "Respiratory", "Vitamin", "Other"
    };

    private final MedicineRepository repository = new MedicineRepository();

    public List<Medicine> list(User actor) {
        requireSignedIn(actor);
        List<Medicine> all = repository.findAll();
        all.sort(Comparator.comparing(Medicine::getName, String.CASE_INSENSITIVE_ORDER));
        return all;
    }

    public List<Medicine> search(User actor, String query) {
        requireSignedIn(actor);
        String needle = query == null ? "" : query.trim().toLowerCase();
        List<Medicine> result = new ArrayList<>();
        for (Medicine medicine : list(actor)) {
            if (needle.isEmpty()
                    || medicine.getName().toLowerCase().contains(needle)
                    || medicine.getCode().toLowerCase().contains(needle)
                    || medicine.getCategory().toLowerCase().contains(needle)) {
                result.add(medicine);
            }
        }
        return result;
    }

    public Medicine byId(String id) {
        return repository.findById(id);
    }

    public Medicine byCode(String code) {
        return repository.findByCode(code);
    }

    public Medicine create(User actor, String code, String name, String category, double price,
            int quantity, int reorderLevel, LocalDate expiry, String supplierId) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        validate(code, name, price, quantity, reorderLevel, expiry);
        if (repository.findByCode(code.trim()) != null) {
            throw new ServiceException("A medicine with that code already exists.");
        }
        Medicine medicine = new Medicine();
        medicine.setId(repository.nextId());
        medicine.setCode(code.trim().toUpperCase());
        medicine.setName(name.trim());
        medicine.setCategory(category);
        medicine.setPrice(price);
        medicine.setQuantity(quantity);
        medicine.setReorderLevel(reorderLevel);
        medicine.setExpiryDate(expiry);
        medicine.setSupplierId(supplierId);
        List<Medicine> all = repository.findAll();
        all.add(medicine);
        repository.saveAll(all);
        return medicine;
    }

    public void update(User actor, Medicine medicine, String code, String name, String category, double price,
            int quantity, int reorderLevel, LocalDate expiry, String supplierId) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        validate(code, name, price, quantity, reorderLevel, expiry);
        Medicine sameCode = repository.findByCode(code.trim());
        if (sameCode != null && !sameCode.getId().equals(medicine.getId())) {
            throw new ServiceException("Another medicine already uses that code.");
        }
        List<Medicine> all = repository.findAll();
        for (Medicine item : all) {
            if (item.getId().equals(medicine.getId())) {
                item.setCode(code.trim().toUpperCase());
                item.setName(name.trim());
                item.setCategory(category);
                item.setPrice(price);
                item.setQuantity(quantity);
                item.setReorderLevel(reorderLevel);
                item.setExpiryDate(expiry);
                item.setSupplierId(supplierId);
            }
        }
        repository.saveAll(all);
    }

    public void delete(User actor, Medicine medicine) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        List<Medicine> all = repository.findAll();
        all.removeIf(item -> item.getId().equals(medicine.getId()));
        repository.saveAll(all);
    }

    public List<Medicine> lowStock(User actor) {
        requireSignedIn(actor);
        List<Medicine> result = new ArrayList<>();
        for (Medicine medicine : list(actor)) {
            if (medicine.isLowStock()) {
                result.add(medicine);
            }
        }
        result.sort(Comparator.comparingInt(Medicine::getQuantity));
        return result;
    }

    public List<Medicine> expired(User actor) {
        requireSignedIn(actor);
        List<Medicine> result = new ArrayList<>();
        for (Medicine medicine : list(actor)) {
            if (medicine.isExpired()) {
                result.add(medicine);
            }
        }
        return result;
    }

    public List<Medicine> expiringSoon(User actor, int days) {
        requireSignedIn(actor);
        List<Medicine> result = new ArrayList<>();
        for (Medicine medicine : list(actor)) {
            if (medicine.isExpiringSoon(days)) {
                result.add(medicine);
            }
        }
        result.sort(Comparator.comparingLong(Medicine::getDaysToExpiry));
        return result;
    }

    public List<String> categories(User actor) {
        requireSignedIn(actor);
        List<String> result = new ArrayList<>();
        for (String category : CATEGORIES) {
            result.add(category);
        }
        return result;
    }

    public void saveAll(List<Medicine> medicines) {
        repository.saveAll(medicines);
    }

    private void requireSignedIn(User actor) {
        if (actor == null) {
            throw new AccessDeniedException("You must sign in first.");
        }
    }

    private void validate(String code, String name, double price, int quantity, int reorderLevel, LocalDate expiry)
            throws ServiceException {
        if (code == null || code.trim().isEmpty()) {
            throw new ServiceException("Medicine code is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new ServiceException("Medicine name is required.");
        }
        if (price <= 0) {
            throw new ServiceException("Price must be greater than zero.");
        }
        if (quantity < 0) {
            throw new ServiceException("Quantity cannot be negative.");
        }
        if (reorderLevel < 0) {
            throw new ServiceException("Low-stock level cannot be negative.");
        }
        if (expiry == null) {
            throw new ServiceException("Expiry date is required.");
        }
    }
}
