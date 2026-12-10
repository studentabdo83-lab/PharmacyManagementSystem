package repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Replenishment;

public class ReplenishmentRepository {

    private static final String FILE = "replenishments.txt";

    public List<Replenishment> findAll() {
        List<Replenishment> list = new ArrayList<>();
        for (String[] row : FileStore.read(FILE)) {
            Replenishment entry = new Replenishment();
            entry.setId(FileStore.text(row, 0));
            entry.setTimestamp(parse(FileStore.text(row, 1)));
            entry.setMedicineId(FileStore.text(row, 2));
            entry.setMedicineName(FileStore.text(row, 3));
            entry.setQuantity(FileStore.integer(row, 4));
            entry.setSupplierId(FileStore.text(row, 5));
            entry.setRecordedBy(FileStore.text(row, 6));
            list.add(entry);
        }
        return list;
    }

    public void append(Replenishment entry) {
        List<String[]> rows = FileStore.read(FILE);
        rows.add(new String[]{
            entry.getId(),
            entry.getTimestamp().toString(),
            entry.getMedicineId(),
            entry.getMedicineName(),
            String.valueOf(entry.getQuantity()),
            entry.getSupplierId() == null ? "" : entry.getSupplierId(),
            entry.getRecordedBy() == null ? "" : entry.getRecordedBy()
        });
        FileStore.write(FILE, rows);
    }

    public String nextId() {
        int max = 0;
        for (Replenishment entry : findAll()) {
            try {
                max = Math.max(max, Integer.parseInt(entry.getId().replaceAll("[^0-9]", "")));
            } catch (NumberFormatException e) {
                max = max;
            }
        }
        return "RC-" + String.format("%04d", max + 1);
    }

    private LocalDateTime parse(String text) {
        try {
            return LocalDateTime.parse(text.trim());
        } catch (RuntimeException e) {
            return LocalDateTime.now();
        }
    }
}
