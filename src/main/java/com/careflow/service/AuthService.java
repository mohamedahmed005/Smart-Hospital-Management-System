package com.careflow.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.careflow.model.Permission;
import com.careflow.model.User;
import com.careflow.model.UserRole;
import com.careflow.repository.Repository;

public class AuthService {
    private final Repository<User, String> userRepo;
    private User currentUser;

    public AuthService(Repository<User, String> userRepo) {
        this.userRepo = userRepo;
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        String trimmedUsername = username.trim();
        for (User user : userRepo.findAll()) {
            if (user.getUsername() != null && user.getUsername().equalsIgnoreCase(trimmedUsername)) {
                if (!user.isActive()) {
                    throw new IllegalStateException("User account is deactivated.");
                }
                if (user.authenticate(password)) {
                    this.currentUser = user;
                    return user;
                }
                throw new IllegalArgumentException("Invalid username or password.");
            }
        }
        throw new IllegalArgumentException("Invalid username or password.");
    }

    public void logout() {
        this.currentUser = null;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public boolean hasRole(Set<UserRole> allowedRoles) {
        if (currentUser == null || allowedRoles == null || allowedRoles.isEmpty()) {
            return false;
        }
        return allowedRoles.contains(currentUser.getRole());
    }

    public boolean hasPermission(Permission permission) {
        if (currentUser == null || permission == null) {
            return false;
        }
        return currentUser.hasPermission(permission);
    }

    public void createUser(User user) {
        if (user == null || user.getId() == null || user.getId().isBlank()) {
            throw new IllegalArgumentException("User and user ID are required.");
        }
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        String trimmedUsername = user.getUsername().trim();
        for (User existing : userRepo.findAll()) {
            if (existing.getId().equals(user.getId())) {
                throw new IllegalArgumentException("User ID already exists.");
            }
            if (existing.getUsername() != null && existing.getUsername().equalsIgnoreCase(trimmedUsername)) {
                throw new IllegalArgumentException("Username already exists.");
            }
        }
        userRepo.save(user);
    }

    public void updateUser(User user) {
        if (user == null || user.getId() == null || user.getId().isBlank()) {
            throw new IllegalArgumentException("User and user ID are required.");
        }
        if (userRepo.findById(user.getId()).isEmpty()) {
            throw new IllegalArgumentException("User not found.");
        }
        if (user.getUsername() != null && !user.getUsername().isBlank()) {
            String trimmedUsername = user.getUsername().trim();
            for (User existing : userRepo.findAll()) {
                if (!existing.getId().equals(user.getId())
                        && existing.getUsername() != null
                        && existing.getUsername().equalsIgnoreCase(trimmedUsername)) {
                    throw new IllegalArgumentException("Username already exists.");
                }
            }
        }
        userRepo.save(user);
    }

    public void deactivateUser(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID is required.");
        }
        Optional<User> existing = userRepo.findById(userId);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("User not found.");
        }
        User user = existing.get();
        user.deactivate();
        userRepo.save(user);
    }

    public void activateUser(String userId) {
    User user = userRepo.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    user.setActive(true);
    userRepo.save(user);
}

    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    public void updateUserPermissions(String userId, Set<Permission> permissions) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID is required.");
        }
        Optional<User> existing = userRepo.findById(userId);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("User not found.");
        }
        User user = existing.get();
        user.updatePermissions(permissions);
        userRepo.save(user);
    }
}