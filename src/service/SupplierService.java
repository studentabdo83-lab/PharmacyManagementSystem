package service;

import java.util.ArrayList;
import java.util.List;
import model.Medicine;
import model.Role;
import model.Supplier;
import model.User;
import repository.MedicineRepository;
import repository.SupplierRepository;

public class SupplierService {

    private final SupplierRepository repository = new SupplierRepository();
    private final MedicineRepository medicines = new MedicineRepository();

    public List<Supplier> list(User actor) {
        requireSignedIn(actor);
        return repository.findAll();
    }

    public List<Supplier> search(User actor, String query) {
        requireSignedIn(actor);
        List<Supplier> result = new ArrayList<>();
        String needle = query == null ? "" : query.trim().toLowerCase();
        for (Supplier supplier : repository.findAll()) {
            if (needle.isEmpty()
                    || supplier.getName().toLowerCase().contains(needle)
                    || supplier.getContactPerson().toLowerCase().contains(needle)
                    || supplier.getPhone().toLowerCase().contains(needle)
                    || supplier.getEmail().toLowerCase().contains(needle)
                    || supplier.getId().toLowerCase().contains(needle)) {
                result.add(supplier);
            }
        }
        return result;
    }

    public Supplier byId(String id) {
        return repository.findById(id);
    }

    public List<Medicine> medicinesSupplied(String supplierId) {
        List<Medicine> result = new ArrayList<>();
        for (Medicine medicine : medicines.findAll()) {
            if (supplierId != null && supplierId.equals(medicine.getSupplierId())) {
                result.add(medicine);
            }
        }
        return result;
    }

    public Supplier create(User actor, String name, String contactPerson, String phone, String email, String address) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        validate(name, email);
        for (Supplier supplier : repository.findAll()) {
            if (supplier.getName().equalsIgnoreCase(name.trim())) {
                throw new ServiceException("A supplier with that name already exists.");
            }
        }
        Supplier supplier = new Supplier();
        supplier.setId(repository.nextId());
        supplier.setName(name.trim());
        supplier.setContactPerson(clean(contactPerson));
        supplier.setPhone(clean(phone));
        supplier.setEmail(clean(email));
        supplier.setAddress(clean(address));
        List<Supplier> all = repository.findAll();
        all.add(supplier);
        repository.saveAll(all);
        return supplier;
    }

    public void update(User actor, Supplier supplier, String name, String contactPerson, String phone, String email, String address) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        validate(name, email);
        List<Supplier> all = repository.findAll();
        for (Supplier item : all) {
            if (item.getId().equals(supplier.getId())) {
                item.setName(name.trim());
                item.setContactPerson(clean(contactPerson));
                item.setPhone(clean(phone));
                item.setEmail(clean(email));
                item.setAddress(clean(address));
            }
        }
        repository.saveAll(all);
    }

    public void delete(User actor, Supplier supplier) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        int linked = medicinesSupplied(supplier.getId()).size();
        if (linked > 0) {
            throw new ServiceException("This supplier still supplies " + linked
                    + " medicine(s). Move them to another supplier first.");
        }
        List<Supplier> all = repository.findAll();
        all.removeIf(item -> item.getId().equals(supplier.getId()));
        repository.saveAll(all);
    }

    private void requireSignedIn(User actor) {
        if (actor == null) {
            throw new AccessDeniedException("You must sign in first.");
        }
    }

    private void validate(String name, String email) throws ServiceException {
        if (name == null || name.trim().isEmpty()) {
            throw new ServiceException("Supplier name is required.");
        }
        if (email != null && !email.trim().isEmpty() && !email.contains("@")) {
            throw new ServiceException("That email address does not look right.");
        }
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
