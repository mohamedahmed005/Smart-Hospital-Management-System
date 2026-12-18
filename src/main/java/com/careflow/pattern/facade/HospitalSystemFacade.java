
package com.careflow.pattern.facade;

import com.careflow.service.*;
import com.careflow.model.*;
import com.careflow.pattern.strategy.QueueOrderingStrategy;
import com.careflow.pattern.decorator.BillableCharge;
import com.careflow.pattern.factory.ReportGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class HospitalSystemFacade implements IHospitalFacade {

    private final AuthService authService;
    private final PatientService patientService;
    private final DoctorDepartmentService doctorDepartmentService;
    private final AppointmentService appointmentService;
    private final QueueService queueService;
    private final ConsultationService consultationService;
    private final PharmacyService pharmacyService;
    private final BillingService billingService;
    private final ReportService reportService;
    private final ActivityLogService activityLogService;

    public HospitalSystemFacade(
            AuthService authService,
            PatientService patientService,
            DoctorDepartmentService doctorDepartmentService,
            AppointmentService appointmentService,
            QueueService queueService,
            ConsultationService consultationService,
            PharmacyService pharmacyService,
            BillingService billingService,
            ReportService reportService,
            ActivityLogService activityLogService) {

        this.authService = authService;
        this.patientService = patientService;
        this.doctorDepartmentService = doctorDepartmentService;
        this.appointmentService = appointmentService;
        this.queueService = queueService;
        this.consultationService = consultationService;
        this.pharmacyService = pharmacyService;
        this.billingService = billingService;
        this.reportService = reportService;
        this.activityLogService = activityLogService;
    }

    // ================= AUTH & USERS =================

    @Override
    public User login(String username, String password) {
        return authService.login(username, password);
    }

    @Override
    public void logout() {
        authService.logout();
    }

    @Override
    public Optional<User> getCurrentUser() {
        return authService.getCurrentUser();
    }

    @Override
    public void createUser(User user) {
        authService.createUser(user);
    }

    @Override
    public void updateUser(User user) {
        authService.updateUser(user);
    }

    @Override
    public void deactivateUser(String userId) {
        authService.deactivateUser(userId);
    }

    @Override
    public List<User> getAllUsers() {
        return authService.getAllUsers();
    }

    @Override
    public void updateUserPermissions(
            String userId, Set<Permission> permissions) {
        authService.updateUserPermissions(userId, permissions);
    }

    // ================= PATIENTS =================

    @Override
    public Patient registerPatient(Patient patient) {
        return patientService.registerPatient(patient);
    }

    @Override
    public void updatePatient(Patient patient) {
        patientService.updatePatient(patient);
    }

    @Override
    public Patient getPatientById(String patientId) {
        return patientService.getPatientById(patientId);
    }

    @Override
    public List<Patient> searchPatients(String query) {
        return patientService.searchPatients(query);
    }

    @Override
    public List<Patient> getAllPatients() {
        return patientService.getAllPatients();
    }

    // ================= DEPARTMENTS & DOCTORS =================

    @Override
    public Department addDepartment(Department dept) {
        return doctorDepartmentService.addDepartment(dept);
    }

    @Override
    public void updateDepartment(Department dept) {
        doctorDepartmentService.updateDepartment(dept);
    }

    @Override
    public List<Department> getAllDepartments() {
        return doctorDepartmentService.getAllDepartments();
    }

    @Override
    public Doctor addDoctor(Doctor doctor) {
        return doctorDepartmentService.addDoctor(doctor);
    }

    @Override
    public void updateDoctor(Doctor doctor) {
        doctorDepartmentService.updateDoctor(doctor);
    }

    @Override
    public void deactivateDoctor(String doctorId) {
        doctorDepartmentService.deactivateDoctor(doctorId);
    }

    @Override
    public void configureWorkingSchedule(
            String doctorId,
            List<WorkingHours> schedule,
            int slotMin,
            double fee) {

        doctorDepartmentService.configureWorkingSchedule(
                doctorId, schedule, slotMin, fee);
    }

    @Override
    public List<Doctor> getDoctorsByDepartment(String deptId) {
        return doctorDepartmentService.getDoctorsByDepartment(deptId);
    }

    @Override
    public List<Doctor> getAllDoctors() {
        return doctorDepartmentService.getAllDoctors();
    }

    // ================= APPOINTMENTS =================

    @Override
    public Appointment bookAppointment(
            String patientId, String doctorId, LocalDateTime dateTime) {

        return appointmentService.bookAppointment(
                patientId, doctorId, dateTime);
    }

    @Override
    public Appointment rescheduleAppointment(
            String appointmentId, LocalDateTime newDateTime) {

        return appointmentService.rescheduleAppointment(
                appointmentId, newDateTime);
    }

    @Override
    public void cancelAppointment(String appointmentId) {
        appointmentService.cancelAppointment(appointmentId);
    }

    @Override
    public void markNoShow(String appointmentId) {
        appointmentService.markNoShow(appointmentId);
    }

    @Override
    public List<LocalTime> getAvailableSlots(
            String doctorId, LocalDate date) {

        return appointmentService.getAvailableSlots(doctorId, date);
    }

    @Override
    public List<Appointment> getDoctorSchedule(
            String doctorId, LocalDate startDate, LocalDate endDate) {

        return appointmentService.getDoctorSchedule(
                doctorId, startDate, endDate);
    }

    @Override
    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        return appointmentService.getAppointmentsByDate(date);
    }

    @Override
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return appointmentService.getAppointmentsByPatient(patientId);
    }

    // ================= QUEUE =================

    @Override
    public QueueEntry checkInPatient(
            String appointmentId, QueuePriority priority) {

        return appointmentService.checkInPatient(
                appointmentId, priority);
    }

    @Override
    public Optional<QueueEntry> callNextPatient(String doctorId) {
        return queueService.callNextPatient(doctorId);
    }

    @Override
    public void handleNoResponsePatient(
            String tokenNumber, boolean markNoShow) {

        queueService.handleNoResponse(tokenNumber, markNoShow);
    }

    @Override
    public List<QueueEntry> getLiveQueue(String doctorId) {
        return queueService.getLiveQueue(doctorId);
    }

    @Override
    public List<QueueEntry> getAllActiveQueueEntries() {
        return queueService.getAllActiveQueueEntries();
    }

    @Override
    public void setQueueOrderingStrategy(
            QueueOrderingStrategy strategy) {

        queueService.setOrderingStrategy(strategy);
    }

    // ================= CONSULTATIONS =================

    @Override
    public Appointment startConsultation(String appointmentId) {
        return consultationService.startConsultation(appointmentId);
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

        return consultationService.completeConsultation(
                appointmentId, vitals, symptoms,
                diagnosis, notes, tests, rxItems);
    }

    @Override
    public List<Consultation> getPatientConsultations(String patientId) {
        return consultationService.getPatientConsultations(patientId);
    }

    // ================= PHARMACY =================

    @Override
    public Medication addMedication(Medication med) {
        return pharmacyService.addMedication(med);
    }

    @Override
    public void restockMedication(String medicationId, int qty) {
        pharmacyService.restockMedication(medicationId, qty);
    }

    @Override
    public List<Medication> getAllMedications() {
        return pharmacyService.getAllMedications();
    }

    @Override
    public List<Medication> searchMedications(String query) {
        return pharmacyService.searchMedications(query);
    }

    @Override
    public List<Medication> getLowStockMedications() {
        return pharmacyService.getLowStockMedications();
    }

    @Override
    public List<Prescription> getPendingPrescriptions() {
        return pharmacyService.getPendingPrescriptions();
    }

    @Override
    public List<DispenseRecord> dispensePrescription(
            String prescriptionId, String pharmacistId) {

        return pharmacyService.dispensePrescription(
                prescriptionId, pharmacistId);
    }

    @Override
    public List<DispenseRecord> dispenseRemaining(
            String prescriptionId, String pharmacistId) {

        return pharmacyService.dispenseRemaining(
                prescriptionId, pharmacistId);
    }

    @Override
    public void rejectPrescription(String prescriptionId, String reason) {
        pharmacyService.rejectPrescription(prescriptionId, reason);
    }

    @Override
    public List<DispenseRecord> getDispenseHistory() {
        return pharmacyService.getDispenseHistory();
    }

    // ================= BILLING =================

    @Override
    public Invoice generateInvoice(
            String consultationId, double discountAmount) {

        return billingService.generateInvoice(
                consultationId, discountAmount);
    }

    @Override
    public Invoice recordPayment(
            String invoiceId, double amount, PaymentMethod method) {

        String recordedBy = authService.getCurrentUser()
                .orElseThrow(() -> new SecurityException(
                        "User must be logged in"))
                .getUsername();

        return billingService.recordPayment(
                invoiceId, amount, method, recordedBy);
    }

    @Override
    public List<Invoice> getInvoicesByPatient(String patientId) {
        return billingService.getInvoicesByPatient(patientId);
    }

    @Override
    public List<Invoice> getUnpaidInvoices() {
        return billingService.getUnpaidInvoices();
    }

    @Override
    public List<Invoice> getAllInvoices() {
        return billingService.getAllInvoices();
    }

    // ================= REPORTS & ACTIVITY =================

    @Override
    public Report generateReport(ReportGenerator generator) {
        return reportService.generateReport(generator);
    }

    @Override
    public DashboardSummary getDashboardMetrics(LocalDate date) {
        return reportService.getDashboardMetrics(date);
    }

    @Override
    public List<ActivityLogEntry> getRecentActivities(int limit) {
        return activityLogService.getRecentActivities(limit);
    }
}
