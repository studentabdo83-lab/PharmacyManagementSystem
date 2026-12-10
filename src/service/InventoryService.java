package service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Medicine;
import model.Replenishment;
import model.Role;
import model.User;
import repository.MedicineRepository;
import repository.ReplenishmentRepository;

public class InventoryService {

    private final MedicineRepository medicines = new MedicineRepository();
    private final ReplenishmentRepository replenishments = new ReplenishmentRepository();

    public Replenishment recordSupply(User actor, Medicine medicine, int quantity, String supplierId) throws ServiceException {
        AuthService.require(actor, Role.INVENTORY, Role.ADMIN);
        if (medicine == null) {
            throw new ServiceException("Choose a medicine first.");
        }
        if (quantity <= 0) {
            throw new ServiceException("Quantity must be at least 1.");
        }
        List<Medicine> all = medicines.findAll();
        Medicine target = null;
        for (Medicine item : all) {
            if (item.getId().equals(medicine.getId())) {
                target = item;
            }
        }
        if (target == null) {
            throw new ServiceException("That medicine is no longer in the catalogue.");
        }
        target.setQuantity(target.getQuantity() + quantity);
        if (supplierId != null && !supplierId.isEmpty()) {
            target.setSupplierId(supplierId);
        }
        medicines.saveAll(all);

        Replenishment entry = new Replenishment();
        entry.setId(replenishments.nextId());
        entry.setTimestamp(LocalDateTime.now());
        entry.setMedicineId(target.getId());
        entry.setMedicineName(target.getName());
        entry.setQuantity(quantity);
        entry.setSupplierId(target.getSupplierId());
        entry.setRecordedBy(actor.getUsername());
        replenishments.append(entry);
        return entry;
    }

    public List<Replenishment> recent(User actor, int limit) {
        requireSignedIn(actor);
        List<Replenishment> all = replenishments.findAll();
        all.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
        if (all.size() > limit) {
            return new ArrayList<>(all.subList(0, limit));
        }
        return all;
    }

    public int recordedToday(User actor) {
        requireSignedIn(actor);
        int count = 0;
        for (Replenishment entry : replenishments.findAll()) {
            if (entry.getTimestamp().toLocalDate().equals(LocalDate.now())) {
                count++;
            }
        }
        return count;
    }

    public List<Medicine> expiringSoon(User actor, int days) {
        requireSignedIn(actor);
        List<Medicine> result = new ArrayList<>();
        for (Medicine medicine : medicines.findAll()) {
            if (medicine.isExpiringSoon(days)) {
                result.add(medicine);
            }
        }
        result.sort((a, b) -> Long.compare(a.getDaysToExpiry(), b.getDaysToExpiry()));
        return result;
    }

    public List<Medicine> expired(User actor) {
        requireSignedIn(actor);
        List<Medicine> result = new ArrayList<>();
        for (Medicine medicine : medicines.findAll()) {
            if (medicine.isExpired()) {
                result.add(medicine);
            }
        }
        return result;
    }

    private void requireSignedIn(User actor) {
        if (actor == null) {
            throw new AccessDeniedException("You must sign in first.");
        }
    }
}
