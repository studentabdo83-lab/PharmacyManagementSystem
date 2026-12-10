package repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Medicine;

public class MedicineRepository {

    private static final String FILE = "medicines.txt";

    public List<Medicine> findAll() {
        List<Medicine> medicines = new ArrayList<>();
        for (String[] row : FileStore.read(FILE)) {
            Medicine medicine = new Medicine();
            medicine.setId(FileStore.text(row, 0));
            medicine.setCode(FileStore.text(row, 1));
            medicine.setName(FileStore.text(row, 2));
            medicine.setCategory(FileStore.text(row, 3));
            medicine.setPrice(FileStore.number(row, 4));
            medicine.setQuantity(FileStore.integer(row, 5));
            medicine.setReorderLevel(FileStore.integer(row, 6));
            medicine.setExpiryDate(parseDate(FileStore.text(row, 7)));
            medicine.setSupplierId(FileStore.text(row, 8));
            medicines.add(medicine);
        }
        return medicines;
    }

    public Medicine findById(String id) {
        for (Medicine medicine : findAll()) {
            if (medicine.getId().equals(id)) {
                return medicine;
            }
        }
        return null;
    }

    public Medicine findByCode(String code) {
        for (Medicine medicine : findAll()) {
            if (medicine.getCode().equalsIgnoreCase(code)) {
                return medicine;
            }
        }
        return null;
    }

    public void saveAll(List<Medicine> medicines) {
        List<String[]> rows = new ArrayList<>();
        for (Medicine medicine : medicines) {
            rows.add(new String[]{
                medicine.getId(),
                medicine.getCode(),
                medicine.getName(),
                medicine.getCategory(),
                String.valueOf(medicine.getPrice()),
                String.valueOf(medicine.getQuantity()),
                String.valueOf(medicine.getReorderLevel()),
                medicine.getExpiryDate() == null ? "" : medicine.getExpiryDate().toString(),
                medicine.getSupplierId() == null ? "" : medicine.getSupplierId()
            });
        }
        FileStore.write(FILE, rows);
    }

    public String nextId() {
        int max = 0;
        for (Medicine medicine : findAll()) {
            max = Math.max(max, number(medicine.getId()));
        }
        return "M" + String.format("%03d", max + 1);
    }

    private int number(String id) {
        try {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private LocalDate parseDate(String text) {
        try {
            return text == null || text.isEmpty() ? null : LocalDate.parse(text.trim());
        } catch (RuntimeException e) {
            return null;
        }
    }
}
