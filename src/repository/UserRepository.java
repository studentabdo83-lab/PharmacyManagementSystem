package repository;

import java.util.ArrayList;
import java.util.List;
import model.Role;
import model.User;

public class UserRepository {

    private static final String FILE = "users.txt";

    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        for (String[] row : FileStore.read(FILE)) {
            users.add(map(row));
        }
        return users;
    }

    public User findById(String id) {
        for (User user : findAll()) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    public User findByUsername(String username) {
        for (User user : findAll()) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    public void saveAll(List<User> users) {
        List<String[]> rows = new ArrayList<>();
        for (User user : users) {
            rows.add(new String[]{
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getPassword(),
                user.getRole().name(),
                String.valueOf(user.isActive())
            });
        }
        FileStore.write(FILE, rows);
    }

    public String nextId() {
        int max = 0;
        for (User user : findAll()) {
            max = Math.max(max, number(user.getId()));
        }
        return "U" + String.format("%03d", max + 1);
    }

    private int number(String id) {
        try {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private User map(String[] row) {
        User user = new User();
        user.setId(FileStore.text(row, 0));
        user.setFullName(FileStore.text(row, 1));
        user.setUsername(FileStore.text(row, 2));
        user.setPassword(FileStore.text(row, 3));
        user.setRole(Role.fromLabel(FileStore.text(row, 4)));
        user.setActive(!"false".equalsIgnoreCase(FileStore.text(row, 5)));
        return user;
    }
}
