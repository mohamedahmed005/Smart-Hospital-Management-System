
package com.careflow;

import com.careflow.model.Administrator;
import com.careflow.model.Permission;
import com.careflow.model.Receptionist;
import com.careflow.model.User;
import com.careflow.model.UserRole;
import com.careflow.pattern.facade.HospitalSystemFacade;
import com.careflow.pattern.proxy.HospitalAccessProxy;
import com.careflow.repository.Repository;
import com.careflow.service.AuthService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

class AccessProxySecurityTest {

    private Repository<User, String> userRepository;
    private AuthService authService;
    private HospitalAccessProxy proxy;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();

        Administrator admin = new Administrator(
                "U-1", "Admin User", "01012345678",
                "admin", "admin123", 1
        );

        userRepository.save(admin);

        authService = new AuthService(userRepository);

        HospitalSystemFacade realFacade = new HospitalSystemFacade(
                authService,
                null, null, null, null,
                null, null, null, null, null
        );

        proxy = new HospitalAccessProxy(realFacade, authService);
    }

    @Test
    void testNormalOperations() {
        proxy.login("admin", "admin123");

        Receptionist receptionist = new Receptionist(
                "U-2", "Reception User", "01023456789",
                "reception", "pass123", "Front Desk"
        );

        assertDoesNotThrow(() -> proxy.createUser(receptionist));

        assertEquals(2, proxy.getAllUsers().size());

        assertTrue(proxy.getAllUsers().stream()
                .anyMatch(user -> "U-2".equals(user.getId())));
    }

    @Test
    void testInvalidOperations() {
        User doctor = new TestDoctorUser();
        userRepository.save(doctor);

        proxy.login("doctor", "doctor123");

        Receptionist receptionist = new Receptionist(
                "U-3", "Another Receptionist", "01034567890",
                "reception2", "pass123", "Desk 2"
        );

        assertThrows(SecurityException.class,
                () -> proxy.createUser(receptionist));

        assertFalse(userRepository.findById("U-3").isPresent());
    }

    @Test
    void testBoundaryConditions() {
        Receptionist receptionist = new Receptionist(
                "U-4", "Boundary User", "01045678901",
                "boundary", "pass123", "Desk 3"
        );

        assertThrows(SecurityException.class,
                () -> proxy.createUser(receptionist));

        proxy.login("admin", "admin123");

        assertDoesNotThrow(() -> proxy.createUser(receptionist));

        proxy.logout();

        assertTrue(proxy.getCurrentUser().isEmpty());

        assertThrows(SecurityException.class,
                () -> proxy.getAllUsers());
    }

    private static class InMemoryUserRepository
            implements Repository<User, String> {

        private final List<User> users = new ArrayList<>();

        @Override
        public void save(User user) {
            users.removeIf(existing ->
                    existing.getId().equals(user.getId()));

            users.add(user);
        }

        @Override
        public Optional<User> findById(String id) {
            return users.stream()
                    .filter(user -> user.getId().equals(id))
                    .findFirst();
        }

        @Override
        public List<User> findAll() {
            return new ArrayList<>(users);
        }

        @Override
        public void deleteById(String id) {
            users.removeIf(user ->
                    user.getId().equals(id));
        }

        @Override
        public boolean existsById(String id) {
            return findById(id).isPresent();
        }
    }

    private static class TestDoctorUser extends User {

        TestDoctorUser() {
            super("U-DOC", "Doctor User", "01056789012",
                    "doctor", "doctor123", UserRole.DOCTOR);
        }

        @Override
        public Set<Permission> getAllowedPermissions() {
            return EnumSet.of(
                    Permission.MANAGE_APPOINTMENTS,
                    Permission.MANAGE_PATIENTS,
                    Permission.VIEW_REPORTS
            );
        }
    }
}
