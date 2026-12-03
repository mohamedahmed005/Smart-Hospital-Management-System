package com.careflow.exception;

import com.careflow.model.UserRole;

public class UnauthorizedAccessException extends HospitalException {
    private final UserRole requiredRole;

    public UnauthorizedAccessException(UserRole requiredRole, String message) {
        super("UNAUTHORIZED_ACCESS", message);
        this.requiredRole = requiredRole;
    }

    public UserRole getRequiredRole() {
        return requiredRole;
    }
}
