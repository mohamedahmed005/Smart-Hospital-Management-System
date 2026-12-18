
package com.careflow.pattern.proxy;

import com.careflow.pattern.facade.*;
import com.careflow.service.*;
import com.careflow.model.*;
import com.careflow.pattern.strategy.QueueOrderingStrategy;
import com.careflow.pattern.factory.ReportGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class HospitalAccessProxy implements IHospitalFacade {

    private final HospitalSystemFacade realFacade;
    private final AuthService authService;

    public HospitalAccessProxy(
            HospitalSystemFacade realFacade,
            AuthService authService) {

        if (realFacade == null || authService == null) {
            throw new IllegalArgumentException(
                    "Facade and AuthService cannot be null");
        }

        this.realFacade = realFacade;
        this.authService = authService;
    }

    // ================= ACCESS CONTROL =================

    private void verifyRole(Set<UserRole> allowedRoles) {
        if (allowedRoles == null || allowedRoles.isEmpty()
                || !authService.hasRole(allowedRoles)) {

            throw new SecurityException(
                    "Access denied: Unauthorized role");
        }
    }

    private void verifyPermission(Permission permission) {
        if (authService.getCurrentUser().isEmpty()
                || !authService.hasPermission(permission)) {

            throw new SecurityException(
                    "Access denied: Missing permission " + permission);
        }
    }

    // ================= AUTH & USERS =================

    @Override
    public User login(String username, String password) {
        return realFacade.login(username, password);
    }

    @Override
    public void logout() {
        realFacade.logout();
    }

    @Override
    public Optional<User> getCurrentUser() {
        return realFacade.getCurrentUser();
    }

    @Override
    public void createUser(User user) {
        verifyPermission(Permission.MANAGE_USERS);
        realFacade.createUser(user);
    }

    @Override
    public void updateUser(User user) {
        verifyPermission(Permission.MANAGE_USERS);
        realFacade.updateUser(user);
    }

    @Override
    public void deactivateUser(String userId) {
        verifyPermission(Permission.MANAGE_USERS);
        realFacade.deactivateUser(userId);
    }

    @Override
    public List<User> getAllUsers() {
        verifyPermission(Permission.MANAGE_USERS);
        return realFacade.getAllUsers();
    }

    @Override
    public void updateUserPermissions(
            String userId, Set<Permission> permissions) {

        verifyPermission(Permission.MANAGE_USERS);
        realFacade.updateUserPermissions(userId, permissions);
    }

    // ================= PATIENTS =================

    @Override
    public Patient registerPatient(Patient patient) {
        verifyPermission(Permission.MANAGE_PATIENTS);
        return realFacade.registerPatient(patient);
    }

    @Override
    public void updatePatient(Patient patient) {
        verifyPermission(Permission.MANAGE_PATIENTS);
        realFacade.updatePatient(patient);
    }

    @Override
    public Patient getPatientById(String patientId) {
        verifyPermission(Permission.MANAGE_PATIENTS);
        return realFacade.getPatientById(patientId);
    }

    @Override
    public List<Patient> searchPatients(String query) {
        verifyPermission(Permission.MANAGE_PATIENTS);
        return realFacade.searchPatients(query);
    }

    @Override
    public List<Patient> getAllPatients() {
        verifyPermission(Permission.MANAGE_PATIENTS);
        return realFacade.getAllPatients();
    }

    // ================= DEPARTMENTS & DOCTORS =================

    @Override
    public Department addDepartment(Department dept) {
        verifyPermission(Permission.MANAGE_DEPARTMENTS);
        return realFacade.addDepartment(dept);
    }

    @Override
    public void updateDepartment(Department dept) {
        verifyPermission(Permission.MANAGE_DEPARTMENTS);
        realFacade.updateDepartment(dept);
    }

    @Override
    public List<Department> getAllDepartments() {
        verifyPermission(Permission.MANAGE_DEPARTMENTS);
        return realFacade.getAllDepartments();
    }

    @Override
    public Doctor addDoctor(Doctor doctor) {
        verifyPermission(Permission.MANAGE_DOCTORS);
        return realFacade.addDoctor(doctor);
    }

    @Override
    public void updateDoctor(Doctor doctor) {
        verifyPermission(Permission.MANAGE_DOCTORS);
        realFacade.updateDoctor(doctor);
    }

    @Override
    public void deactivateDoctor(String doctorId) {
        verifyPermission(Permission.MANAGE_DOCTORS);
        realFacade.deactivateDoctor(doctorId);
    }

    @Override
    public void configureWorkingSchedule(
            String doctorId, List<WorkingHours> schedule,
            int slotMin, double fee) {

        verifyPermission(Permission.MANAGE_DOCTORS);
        realFacade.configureWorkingSchedule(
                doctorId, schedule, slotMin, fee);
    }

    @Override
    public List<Doctor> getDoctorsByDepartment(String deptId) {
        verifyPermission(Permission.MANAGE_DOCTORS);
        return realFacade.getDoctorsByDepartment(deptId);
    }

    @Override
    public List<Doctor> getAllDoctors() {
        verifyPermission(Permission.MANAGE_DOCTORS);
        return realFacade.getAllDoctors();
    }

    // ================= APPOINTMENTS =================

    @Override
    public Appointment bookAppointment(
            String patientId, String doctorId, LocalDateTime dateTime) {

        verifyPermission(Permission.MANAGE_APPOINTMENTS);
        return realFacade.bookAppointment(patientId, doctorId, dateTime);
    }

    @Override
    public Appointment rescheduleAppointment(
            String appointmentId, LocalDateTime newDateTime) {

        verifyPermission(Permission.MANAGE_APPOINTMENTS);
        return realFacade.rescheduleAppointment(
                appointmentId, newDateTime);
    }

    @Override
    public void cancelAppointment(String appointmentId) {
        verifyPermission(Permission.MANAGE_APPOINTMENTS);
        realFacade.cancelAppointment(appointmentId);
    }

    @Override
    public void markNoShow(String appointmentId) {
        verifyPermission(Permission.MANAGE_APPOINTMENTS);
        realFacade.markNoShow(appointmentId);
    }

    @Override
    public List<LocalTime> getAvailableSlots(
            String doctorId, LocalDate date) {

        verifyPermission(Permission.MANAGE_APPOINTMENTS);
        return realFacade.getAvailableSlots(doctorId, date);
    }

    @Override
    public List<Appointment> getDoctorSchedule(
            String doctorId, LocalDate startDate, LocalDate endDate) {

        verifyPermission(Permission.MANAGE_APPOINTMENTS);
        return realFacade.getDoctorSchedule(
                doctorId, startDate, endDate);
    }

    @Override
    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        verifyPermission(Permission.MANAGE_APPOINTMENTS);
        return realFacade.getAppointmentsByDate(date);
    }

    @Override
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        verifyPermission(Permission.MANAGE_APPOINTMENTS);
        return realFacade.getAppointmentsByPatient(patientId);
    }

    // ================= QUEUE =================

    @Override
    public QueueEntry checkInPatient(
            String appointmentId, QueuePriority priority) {

        verifyPermission(Permission.MANAGE_QUEUE);
        return realFacade.checkInPatient(appointmentId, priority);
    }

    @Override
    public Optional<QueueEntry> callNextPatient(String doctorId) {
        verifyPermission(Permission.MANAGE_QUEUE);
        return realFacade.callNextPatient(doctorId);
    }

    @Override
    public void handleNoResponsePatient(
            String tokenNumber, boolean markNoShow) {

        verifyPermission(Permission.MANAGE_QUEUE);
        realFacade.handleNoResponsePatient(tokenNumber, markNoShow);
    }

    @Override
    public List<QueueEntry> getLiveQueue(String doctorId) {
        verifyPermission(Permission.MANAGE_QUEUE);
        return realFacade.getLiveQueue(doctorId);
    }

    @Override
    public List<QueueEntry> getAllActiveQueueEntries() {
        verifyPermission(Permission.MANAGE_QUEUE);
        return realFacade.getAllActiveQueueEntries();
    }

    @Override
    public void setQueueOrderingStrategy(
            QueueOrderingStrategy strategy) {

        verifyPermission(Permission.CONFIGURE_QUEUE_POLICY);
        realFacade.setQueueOrderingStrategy(strategy);
    }

    // ================= CONSULTATIONS =================

    @Override
    public Appointment startConsultation(String appointmentId) {
        verifyPermission(Permission.CONDUCT_CONSULTATION);
        return realFacade.startConsultation(appointmentId);
    }

    @Override
    public Consultation completeConsultation(
            String appointmentId,
            VitalSigns vitals,
            String symptoms,
            String diagnosis,
            String notes,
            List<TestRequest> tests,
            List<PrescriptionItem> rxItems) {

        verifyPermission(Permission.CONDUCT_CONSULTATION);

        return realFacade.completeConsultation(
                appointmentId, vitals, symptoms,
                diagnosis, notes, tests, rxItems);
    }

    @Override
    public List<Consultation> getPatientConsultations(String patientId) {
        verifyPermission(Permission.CONDUCT_CONSULTATION);
        return realFacade.getPatientConsultations(patientId);
    }

    // ================= PHARMACY =================

    @Override
    public Medication addMedication(Medication med) {
        verifyPermission(Permission.MANAGE_INVENTORY);
        return realFacade.addMedication(med);
    }

    @Override
    public void restockMedication(String medicationId, int qty) {
        verifyPermission(Permission.MANAGE_INVENTORY);
        realFacade.restockMedication(medicationId, qty);
    }

    @Override
    public List<Medication> getAllMedications() {
        verifyPermission(Permission.MANAGE_INVENTORY);
        return realFacade.getAllMedications();
    }

    @Override
    public List<Medication> searchMedications(String query) {
        verifyPermission(Permission.DISPENSE_MEDICATION);
        return realFacade.searchMedications(query);
    }

    @Override
    public List<Medication> getLowStockMedications() {
        verifyPermission(Permission.MANAGE_INVENTORY);
        return realFacade.getLowStockMedications();
    }

    @Override
    public List<Prescription> getPendingPrescriptions() {
        verifyPermission(Permission.DISPENSE_MEDICATION);
        return realFacade.getPendingPrescriptions();
    }

    @Override
    public List<DispenseRecord> dispensePrescription(
            String prescriptionId, String pharmacistId) {

        verifyPermission(Permission.DISPENSE_MEDICATION);
        return realFacade.dispensePrescription(
                prescriptionId, pharmacistId);
    }

    @Override
    public List<DispenseRecord> dispenseRemaining(
            String prescriptionId, String pharmacistId) {

        verifyPermission(Permission.DISPENSE_MEDICATION);
        return realFacade.dispenseRemaining(
                prescriptionId, pharmacistId);
    }

    @Override
    public void rejectPrescription(String prescriptionId, String reason) {
        verifyPermission(Permission.DISPENSE_MEDICATION);
        realFacade.rejectPrescription(prescriptionId, reason);
    }

    @Override
    public List<DispenseRecord> getDispenseHistory() {
        verifyPermission(Permission.DISPENSE_MEDICATION);
        return realFacade.getDispenseHistory();
    }

    // ================= BILLING =================

    @Override
    public Invoice generateInvoice(
            String consultationId, double discountAmount) {

        verifyPermission(Permission.MANAGE_BILLING);
        return realFacade.generateInvoice(
                consultationId, discountAmount);
    }

    @Override
    public Invoice recordPayment(
            String invoiceId, double amount, PaymentMethod method) {

        verifyPermission(Permission.MANAGE_BILLING);
        return realFacade.recordPayment(invoiceId, amount, method);
    }

    @Override
    public List<Invoice> getInvoicesByPatient(String patientId) {
        verifyPermission(Permission.MANAGE_BILLING);
        return realFacade.getInvoicesByPatient(patientId);
    }

    @Override
    public List<Invoice> getUnpaidInvoices() {
        verifyPermission(Permission.MANAGE_BILLING);
        return realFacade.getUnpaidInvoices();
    }

    @Override
    public List<Invoice> getAllInvoices() {
        verifyPermission(Permission.MANAGE_BILLING);
        return realFacade.getAllInvoices();
    }

    // ================= REPORTS & ACTIVITY =================

    @Override
    public Report generateReport(ReportGenerator generator) {
        verifyPermission(Permission.VIEW_REPORTS);
        return realFacade.generateReport(generator);
    }

    @Override
    public DashboardSummary getDashboardMetrics(LocalDate date) {
        verifyPermission(Permission.VIEW_REPORTS);
        return realFacade.getDashboardMetrics(date);
    }

    @Override
    public List<ActivityLogEntry> getRecentActivities(int limit) {
        verifyPermission(Permission.VIEW_REPORTS);
        return realFacade.getRecentActivities(limit);
    }
}
