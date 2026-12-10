package service;

import java.util.ArrayList;
import java.util.List;
import model.Role;
import model.User;
import repository.UserRepository;

public class UserService {

    private final UserRepository repository = new UserRepository();

    public List<User> list(User actor) {
        AuthService.require(actor, Role.ADMIN);
        return repository.findAll();
    }

    public List<User> search(User actor, String query) {
        AuthService.require(actor, Role.ADMIN);
        List<User> result = new ArrayList<>();
        String needle = query == null ? "" : query.trim().toLowerCase();
        for (User user : repository.findAll()) {
            if (needle.isEmpty()
                    || user.getFullName().toLowerCase().contains(needle)
                    || user.getUsername().toLowerCase().contains(needle)
                    || user.getRole().getLabel().toLowerCase().contains(needle)
                    || user.getId().toLowerCase().contains(needle)) {
                result.add(user);
            }
        }
        return result;
    }

    public User create(User actor, String fullName, String username, String password, Role role) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        validate(fullName, username, password);
        if (repository.findByUsername(username.trim()) != null) {
            throw new ServiceException("That username is already taken.");
        }
        User user = new User();
        user.setId(repository.nextId());
        user.setFullName(fullName.trim());
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setRole(role == null ? Role.PHARMACIST : role);
        user.setActive(true);
        List<User> all = repository.findAll();
        all.add(user);
        repository.saveAll(all);
        return user;
    }

    public void update(User actor, User user, String fullName, String username, String password, Role role) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        validate(fullName, username, password);
        User existing = repository.findByUsername(username.trim());
        if (existing != null && !existing.getId().equals(user.getId())) {
            throw new ServiceException("That username is already taken.");
        }
        if (actor.getId().equals(user.getId()) && role != Role.ADMIN) {
            throw new ServiceException("You cannot remove your own administrator role.");
        }
        List<User> all = repository.findAll();
        for (User item : all) {
            if (item.getId().equals(user.getId())) {
                item.setFullName(fullName.trim());
                item.setUsername(username.trim());
                item.setPassword(password);
                item.setRole(role);
            }
        }
        repository.saveAll(all);
    }

    public void setActive(User actor, User user, boolean active) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        if (!active && actor.getId().equals(user.getId())) {
            throw new ServiceException("You cannot disable your own account.");
        }
        if (!active && user.getRole() == Role.ADMIN && countAdmins() <= 1) {
            throw new ServiceException("At least one active administrator is required.");
        }
        List<User> all = repository.findAll();
        for (User item : all) {
            if (item.getId().equals(user.getId())) {
                item.setActive(active);
            }
        }
        repository.saveAll(all);
    }

    public void delete(User actor, User user) throws ServiceException {
        AuthService.require(actor, Role.ADMIN);
        if (actor.getId().equals(user.getId())) {
            throw new ServiceException("You cannot delete your own account.");
        }
        if (user.getRole() == Role.ADMIN && countAdmins() <= 1) {
            throw new ServiceException("At least one administrator is required.");
        }
        List<User> all = repository.findAll();
        all.removeIf(item -> item.getId().equals(user.getId()));
        repository.saveAll(all);
    }

    public List<User> byRole(User actor, Role role) {
        AuthService.require(actor, Role.ADMIN);
        List<User> result = new ArrayList<>();
        for (User user : repository.findAll()) {
            if (user.getRole() == role) {
                result.add(user);
            }
        }
        return result;
    }

    private int countAdmins() {
        int count = 0;
        for (User user : repository.findAll()) {
            if (user.getRole() == Role.ADMIN && user.isActive()) {
                count++;
            }
        }
        return count;
    }

    private void validate(String fullName, String username, String password) throws ServiceException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ServiceException("Full name is required.");
        }
        if (username == null || username.trim().length() < 3) {
            throw new ServiceException("Username must be at least 3 characters.");
        }
        if (username.contains(" ") || username.contains("|")) {
            throw new ServiceException("Username cannot contain spaces.");
        }
        if (password == null || password.length() < 4) {
            throw new ServiceException("Password must be at least 4 characters.");
        }
    }
}
