package service;

import java.util.ArrayList;
import java.util.List;
import model.Role;
import model.User;
import repository.UserRepository;

public final class AuthService {

    private static final UserRepository USERS = new UserRepository();
    private static User current;

    private AuthService() {
    }

    public static User login(String username, String password) throws ServiceException {
        if (username == null || username.trim().isEmpty()) {
            throw new ServiceException("Enter your username.");
        }
        if (password == null || password.isEmpty()) {
            throw new ServiceException("Enter your password.");
        }
        User user = USERS.findByUsername(username.trim());
        if (user == null || !user.getPassword().equals(password)) {
            throw new ServiceException("Wrong username or password.");
        }
        if (!user.isActive()) {
            throw new ServiceException("This account is disabled. Ask an administrator.");
        }
        current = user;
        return user;
    }

    public static User current() {
        return current;
    }

    public static boolean isSignedIn() {
        return current != null;
    }

    public static void logout() {
        current = null;
    }

    public static void require(User actor, Role... allowed) {
        if (actor == null) {
            throw new AccessDeniedException("You must sign in first.");
        }
        for (Role role : allowed) {
            if (actor.getRole() == role) {
                return;
            }
        }
        StringBuilder names = new StringBuilder();
        for (Role role : allowed) {
            if (names.length() > 0) {
                names.append(", ");
            }
            names.append(role.getLabel());
        }
        throw new AccessDeniedException("Only " + names + " can do this.");
    }

    public static boolean can(User actor, Role... allowed) {
        if (actor == null) {
            return false;
        }
        for (Role role : allowed) {
            if (actor.getRole() == role) {
                return true;
            }
        }
        return false;
    }

    public static List<Role> rolesOf(User actor) {
        List<Role> roles = new ArrayList<>();
        if (actor != null) {
            roles.add(actor.getRole());
        }
        return roles;
    }
}
