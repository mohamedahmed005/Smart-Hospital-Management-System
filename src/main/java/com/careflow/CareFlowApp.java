package com.careflow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import com.careflow.gui.LoginFrame;
import com.careflow.pattern.facade.HospitalSystemFacade;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.DefaultEventPublisher;
import com.careflow.pattern.proxy.HospitalAccessProxy;
import com.careflow.pattern.strategy.FifoQueueStrategy;
import com.careflow.repository.ActivityLogRepository;
import com.careflow.repository.AppointmentRepository;
import com.careflow.repository.ConsultationRepository;
import com.careflow.repository.DepartmentRepository;
import com.careflow.repository.InvoiceRepository;
import com.careflow.repository.MedicationRepository;
import com.careflow.repository.PatientRepository;
import com.careflow.repository.PrescriptionRepository;
import com.careflow.repository.QueueRepository;
import com.careflow.repository.UserRepository;
import com.careflow.service.ActivityLogService;
import com.careflow.service.AppointmentService;
import com.careflow.service.AuthService;
import com.careflow.service.BillingService;
import com.careflow.service.ConsultationService;
import com.careflow.service.DoctorDepartmentService;
import com.careflow.service.PatientService;
import com.careflow.service.PharmacyService;
import com.careflow.service.QueueService;
import com.careflow.service.ReportService;

public class CareFlowApp {
    private static final Path DATA_DIR = Path.of("data");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException ignored) {
            }

            try {
                Files.createDirectories(DATA_DIR);

                DepartmentRepository departmentRepo = new DepartmentRepository(DATA_DIR.resolve("departments.json"));
                UserRepository userRepo = new UserRepository(DATA_DIR.resolve("users.json"));
                PatientRepository patientRepo = new PatientRepository(DATA_DIR.resolve("patients.json"));
                AppointmentRepository appointmentRepo = new AppointmentRepository(DATA_DIR.resolve("appointments.json"));
                QueueRepository queueRepo = new QueueRepository(DATA_DIR.resolve("queue.json"));
                MedicationRepository medicationRepo = new MedicationRepository(DATA_DIR.resolve("medications.json"));
                PrescriptionRepository prescriptionRepo = new PrescriptionRepository(DATA_DIR.resolve("prescriptions.json"));
                ConsultationRepository consultationRepo = new ConsultationRepository(DATA_DIR.resolve("consultations.json"));
                InvoiceRepository invoiceRepo = new InvoiceRepository(DATA_DIR.resolve("invoices.json"));
                ActivityLogRepository activityLogRepo = new ActivityLogRepository(DATA_DIR.resolve("activity_logs.json"));

                DefaultEventPublisher eventPublisher = new DefaultEventPublisher();

                AuthService authService = new AuthService(userRepo);
                PatientService patientService = new PatientService(patientRepo, eventPublisher);
                DoctorDepartmentService doctorDepartmentService = new DoctorDepartmentService(departmentRepo, userRepo);
                QueueService queueService = new QueueService(queueRepo, new FifoQueueStrategy(), eventPublisher);
                AppointmentService appointmentService = new AppointmentService(
                        appointmentRepo, patientRepo, userRepo, queueService, eventPublisher);
                ConsultationService consultationService = new ConsultationService(
                        consultationRepo, appointmentRepo, patientRepo, prescriptionRepo, eventPublisher);
                PharmacyService pharmacyService = new PharmacyService(
                        medicationRepo, prescriptionRepo, eventPublisher);
                BillingService billingService = new BillingService(
                        invoiceRepo, consultationRepo, eventPublisher);
                ActivityLogService activityLogService = new ActivityLogService(activityLogRepo);
                eventPublisher.subscribe(activityLogService);

                ReportService reportService = new ReportService(
                        appointmentRepo, patientRepo, queueService, pharmacyService, billingService, activityLogService);

                HospitalSystemFacade realFacade = new HospitalSystemFacade(
                        authService,
                        patientService,
                        doctorDepartmentService,
                        appointmentService,
                        queueService,
                        consultationService,
                        pharmacyService,
                        billingService,
                        reportService,
                        activityLogService
                );

                IHospitalFacade proxyFacade = new HospitalAccessProxy(realFacade, authService);

                LoginFrame loginFrame = new LoginFrame(proxyFacade, eventPublisher);
                loginFrame.display();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start CareFlow:\n" + ex.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}