package com.careflow.service;

import com.careflow.model.Permission;
import com.careflow.model.User;
import com.careflow.model.UserRole;
import com.careflow.repository.Repository;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class AuthService {
    private final Repository<User, String> userRepo;
    private User currentUser;

    public AuthService(Repository<User, String> userRepo) {
        this.userRepo = userRepo;
    }

    public User login(String username, String password) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void logout() {
        this.currentUser = null;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public boolean hasRole(Set<UserRole> allowedRoles) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public boolean hasPermission(Permission permission) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void createUser(User user) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void updateUser(User user) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void deactivateUser(String userId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<User> getAllUsers() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void updateUserPermissions(String userId, Set<Permission> permissions) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
