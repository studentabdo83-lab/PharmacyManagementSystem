package repository;

import java.util.ArrayList;
import java.util.List;
import model.Supplier;

public class SupplierRepository {

    private static final String FILE = "suppliers.txt";

    public List<Supplier> findAll() {
        List<Supplier> suppliers = new ArrayList<>();
        for (String[] row : FileStore.read(FILE)) {
            Supplier supplier = new Supplier();
            supplier.setId(FileStore.text(row, 0));
            supplier.setName(FileStore.text(row, 1));
            supplier.setContactPerson(FileStore.text(row, 2));
            supplier.setPhone(FileStore.text(row, 3));
            supplier.setEmail(FileStore.text(row, 4));
            supplier.setAddress(FileStore.text(row, 5));
            suppliers.add(supplier);
        }
        return suppliers;
    }

    public Supplier findById(String id) {
        for (Supplier supplier : findAll()) {
            if (supplier.getId().equals(id)) {
                return supplier;
            }
        }
        return null;
    }

    public void saveAll(List<Supplier> suppliers) {
        List<String[]> rows = new ArrayList<>();
        for (Supplier supplier : suppliers) {
            rows.add(new String[]{
                supplier.getId(),
                supplier.getName(),
                supplier.getContactPerson(),
                supplier.getPhone(),
                supplier.getEmail(),
                supplier.getAddress()
            });
        }
        FileStore.write(FILE, rows);
    }

    public String nextId() {
        int max = 0;
        for (Supplier supplier : findAll()) {
            max = Math.max(max, number(supplier.getId()));
        }
        return "S" + String.format("%03d", max + 1);
    }

    private int number(String id) {
        try {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
