package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import com.careflow.exception.DataPersistenceException;
import com.careflow.model.ActivityLogEntry;
import com.careflow.model.Administrator;
import com.careflow.model.Appointment;
import com.careflow.model.Consultation;
import com.careflow.model.DashboardSummary;
import com.careflow.model.Doctor;
import com.careflow.model.Invoice;
import com.careflow.model.InvoiceItem;
import com.careflow.model.InvoiceSnapshot;
import com.careflow.model.InvoiceStatus;
import com.careflow.model.Medication;
import com.careflow.model.Patient;
import com.careflow.model.Payment;
import com.careflow.model.PaymentMethod;
import com.careflow.model.Person;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.QueueEntry;
import com.careflow.model.TestRequest;
import com.careflow.model.User;
import com.careflow.model.VitalSigns;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.DefaultEventPublisher;
import com.careflow.pattern.observer.EventType;
import com.careflow.pattern.observer.HospitalEvent;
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
import com.careflow.service.ConsultationService;
import com.careflow.service.PatientService;
import com.careflow.service.PharmacyService;

public class RealDataOverviewBillingTestMain {

    private static final Path DATA_DIR = Path.of("data");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            if (Files.notExists(DATA_DIR) || !Files.isDirectory(DATA_DIR)) {
                JOptionPane.showMessageDialog(
                        null,
                        "Data folder not found at:\n" + DATA_DIR.toAbsolutePath()
                                + "\n\nExtract careflow-json-data.zip into the project root so data/*.json exists.",
                        "Missing JSON Data Folder",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            RealJsonContext context;
            try {
                context = new RealJsonContext(DATA_DIR);
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to load JSON repositories:\n" + ex.getMessage(),
                        "JSON Load Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            final OverviewPanel[] overviewRef = new OverviewPanel[1];
            final PatientDirectoryPanel[] patientRef = new PatientDirectoryPanel[1];
            final PharmacyInventoryPanel[] pharmacyRef = new PharmacyInventoryPanel[1];
            final JLabel infoLabel = UiTheme.label("", Font.PLAIN, 12, UiTheme.MUTED);

            Runnable updateStatusBar = () -> infoLabel.setText(context.summaryBanner());
            Consumer<HospitalEvent> broadcaster = event -> SwingUtilities.invokeLater(() -> {
                updateStatusBar.run();
                if (overviewRef[0] != null) {
                    overviewRef[0].onHospitalEvent(event);
                }
                if (pharmacyRef[0] != null) {
                    pharmacyRef[0].onHospitalEvent(event);
                }
                if (patientRef[0] != null && event != null && event.getEventType() == EventType.PATIENT_REGISTERED) {
                    patientRef[0].refreshTable();
                }
            });

            context.eventPublisher.subscribe(broadcaster::accept);

            IHospitalFacade realDataFacade = createRealDataFacade(context, broadcaster);
            overviewRef[0] = new OverviewPanel(realDataFacade);
            patientRef[0] = new PatientDirectoryPanel(realDataFacade);
            ConsultationPanel consultationPanel = new ConsultationPanel(realDataFacade);
            pharmacyRef[0] = new PharmacyInventoryPanel(realDataFacade);

            // Center content with CardLayout
            CardLayout cardLayout = new CardLayout();
            JPanel contentPanel = new JPanel(cardLayout);
            contentPanel.setBackground(UiTheme.BACKGROUND);
            contentPanel.add(overviewRef[0], "OVERVIEW");
            contentPanel.add(patientRef[0], "PATIENTS");
            contentPanel.add(consultationPanel, "CONSULTATIONS");
            contentPanel.add(pharmacyRef[0], "PHARMACY");

            // Side Menu
            JPanel sideMenu = buildSideMenu(cardLayout, contentPanel);

            JButton reloadBtn = UiTheme.button("Reload JSON", () -> {
                try {
                    context.reloadAll();
                    updateStatusBar.run();
                    overviewRef[0].onHospitalEvent(new HospitalEvent(
                            EventType.PAYMENT_RECORDED, "Reloaded from JSON files", null));
                    patientRef[0].refreshTable();
                    pharmacyRef[0].refreshInventoryAndPrescriptions();
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Reload Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            updateStatusBar.run();
            JPanel topBar = new JPanel(new BorderLayout(12, 0));
            topBar.setBackground(Color.WHITE);
            topBar.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                    new EmptyBorder(10, 18, 10, 18)));
            topBar.add(infoLabel, BorderLayout.WEST);
            topBar.add(reloadBtn, BorderLayout.EAST);

            JPanel mainArea = new JPanel(new BorderLayout());
            mainArea.add(topBar, BorderLayout.NORTH);
            mainArea.add(contentPanel, BorderLayout.CENTER);

            JFrame frame = new JFrame("CareFlow — Real JSON Data Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1420, 840);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout());
            frame.add(sideMenu, BorderLayout.WEST);
            frame.add(mainArea, BorderLayout.CENTER);
            frame.setVisible(true);
        });
    }

    private static JPanel buildSideMenu(CardLayout cardLayout, JPanel contentPanel) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UiTheme.BORDER),
                new EmptyBorder(20, 14, 20, 14)));

        JLabel brand = UiTheme.label("CareFlow", Font.BOLD, 20, UiTheme.TEAL);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = UiTheme.label("Hospital System", Font.PLAIN, 12, UiTheme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(24));

        Map<String, String> navItems = new LinkedHashMap<>();
        navItems.put("OVERVIEW", "Overview & Billing");
        navItems.put("PATIENTS", "Patients Directory");
        navItems.put("CONSULTATIONS", "Consultations");
        navItems.put("PHARMACY", "Pharmacy & Stock");

        Map<String, JButton> buttons = new LinkedHashMap<>();

        Runnable[] updateActive = new Runnable[1];
        final String[] activeKey = {"OVERVIEW"};

        updateActive[0] = () -> {
            for (Map.Entry<String, JButton> entry : buttons.entrySet()) {
                boolean selected = entry.getKey().equals(activeKey[0]);
                JButton btn = entry.getValue();
                btn.setBackground(selected ? UiTheme.TEAL_TINT : Color.WHITE);
                btn.setForeground(selected ? UiTheme.TEAL : UiTheme.INK);
                btn.setFont(UiTheme.font(selected ? Font.BOLD : Font.PLAIN, 13));
            }
        };

        for (Map.Entry<String, String> item : navItems.entrySet()) {
            String key = item.getKey();
            JButton btn = new JButton(item.getValue());
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            btn.setPreferredSize(new Dimension(190, 40));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            btn.setBorder(new EmptyBorder(8, 12, 8, 12));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                activeKey[0] = key;
                cardLayout.show(contentPanel, key);
                updateActive[0].run();
            });

            buttons.put(key, btn);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(6));
        }

        sidebar.add(Box.createVerticalGlue());
        updateActive[0].run();
        return sidebar;
    }

    @SuppressWarnings("unchecked")
    private static IHospitalFacade createRealDataFacade(
            RealJsonContext ctx, Consumer<HospitalEvent> broadcaster) {
        return (IHospitalFacade) Proxy.newProxyInstance(
                IHospitalFacade.class.getClassLoader(),
                new Class<?>[]{IHospitalFacade.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    return switch (name) {
                        case "toString" -> "RealJsonTestFacade";
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];

                        // --- Person 3: Patients ---
                        case "registerPatient" -> ctx.patientService.registerPatient((Patient) args[0]);
                        case "updatePatient" -> {
                            ctx.patientService.updatePatient((Patient) args[0]);
                            yield null;
                        }
                        case "getPatientById" -> ctx.patientService.getPatientById((String) args[0]);
                        case "searchPatients" -> ctx.patientService.searchPatients((String) args[0]);
                        case "getAllPatients" -> ctx.patientService.getAllPatients();

                        // --- Person 3: Consultations ---
                        case "startConsultation" -> ctx.consultationService.startConsultation((String) args[0]);
                        case "completeConsultation" -> ctx.consultationService.completeConsultation(
                                (String) args[0],
                                (VitalSigns) args[1],
                                (String) args[2],
                                (String) args[3],
                                (String) args[4],
                                (List<TestRequest>) args[5],
                                (List<PrescriptionItem>) args[6]
                        );
                        case "getPatientConsultations" -> ctx.consultationService.getPatientConsultations((String) args[0]);

                        // --- Person 3: Pharmacy ---
                        case "addMedication" -> ctx.pharmacyService.addMedication((Medication) args[0]);
                        case "restockMedication" -> {
                            ctx.pharmacyService.restockMedication((String) args[0], (Integer) args[1]);
                            yield null;
                        }
                        case "getAllMedications" -> ctx.pharmacyService.getAllMedications();
                        case "searchMedications" -> ctx.pharmacyService.searchMedications((String) args[0]);
                        case "getLowStockMedications" -> ctx.pharmacyService.getLowStockMedications();
                        case "getPendingPrescriptions" -> ctx.pharmacyService.getPendingPrescriptions();
                        case "dispensePrescription" -> ctx.pharmacyService.dispensePrescription(
                                (String) args[0], (String) args[1]);
                        case "dispenseRemaining" -> ctx.pharmacyService.dispenseRemaining(
                                (String) args[0], (String) args[1]);
                        case "rejectPrescription" -> {
                            ctx.pharmacyService.rejectPrescription((String) args[0], (String) args[1]);
                            yield null;
                        }
                        case "getDispenseHistory" -> ctx.pharmacyService.getDispenseHistory();

                        // --- Overview / Billing / Existing ---
                        case "getDashboardMetrics" -> {
                            LocalDate date = (args != null && args.length > 0 && args[0] instanceof LocalDate d)
                                    ? d : LocalDate.now();
                            yield ctx.buildDashboardSummary(date);
                        }
                        case "getAllAppointments" -> ctx.appointmentRepo.findAll();
                        case "getAppointmentsByDate" -> {
                            LocalDate date = (args != null && args.length > 0 && args[0] instanceof LocalDate d)
                                    ? d : LocalDate.now();
                            yield ctx.appointmentsByDate(date);
                        }
                        case "getAppointmentsByPatient" -> {
                            String patientId = (args != null && args.length > 0 && args[0] != null)
                                    ? args[0].toString() : "";
                            yield ctx.appointmentsByPatient(patientId);
                        }
                        case "getRecentActivities" -> {
                            int limit = (args != null && args.length > 0 && args[0] instanceof Integer i) ? i : 10;
                            yield ctx.recentActivities(limit);
                        }
                        case "getAllDoctors" -> ctx.allDoctors();
                        case "getAllDepartments" -> ctx.departmentRepo.findAll();
                        case "getAllInvoices" -> ctx.invoiceRepo.findAll();
                        case "getUnpaidInvoices" -> ctx.unpaidInvoices();
                        case "getAllActiveQueueEntries", "getLiveQueue" -> ctx.activeQueueEntries();
                        case "getCurrentUser" -> ctx.currentAdmin();

                        case "generateInvoice" -> {
                            String consultationId = args != null && args.length > 0 && args[0] != null
                                    ? args[0].toString().trim() : "";
                            double discount = args != null && args.length > 1 && args[1] instanceof Number n
                                    ? n.doubleValue() : 0.0;
                            Invoice created = ctx.generateAndSaveInvoice(consultationId, discount);
                            broadcaster.accept(new HospitalEvent(
                                    EventType.INVOICE_GENERATED,
                                    "Generated invoice " + created.getInvoiceId(),
                                    created
                            ));
                            yield created;
                        }
                        case "recordPayment" -> {
                            String invoiceId = args != null && args.length > 0 && args[0] != null
                                    ? args[0].toString().trim() : "";
                            double amount = args != null && args.length > 1 && args[1] instanceof Number n
                                    ? n.doubleValue() : 0.0;
                            PaymentMethod pm = args != null && args.length > 2 && args[2] instanceof PaymentMethod m
                                    ? m : PaymentMethod.CASH;
                            Invoice updated = ctx.recordAndSavePayment(invoiceId, amount, pm);
                            broadcaster.accept(new HospitalEvent(
                                    EventType.PAYMENT_RECORDED,
                                    "Recorded payment EGP " + amount + " for " + invoiceId,
                                    updated
                            ));
                            yield updated;
                        }
                        default -> defaultReturnValue(method.getReturnType());
                    };
                }
        );
    }

    private static Object defaultReturnValue(Class<?> returnType) {
        if (returnType == void.class) {
            return null;
        }
        if (returnType == boolean.class) {
            return false;
        }
        if (returnType == int.class || returnType == long.class || returnType == double.class) {
            return 0;
        }
        if (List.class.isAssignableFrom(returnType)) {
            return Collections.emptyList();
        }
        if (Optional.class.isAssignableFrom(returnType)) {
            return Optional.empty();
        }
        return null;
    }

    private static final class RealJsonContext {
        private final Path dir;
        final DefaultEventPublisher eventPublisher = new DefaultEventPublisher();

        UserRepository userRepo;
        PatientRepository patientRepo;
        DepartmentRepository departmentRepo;
        AppointmentRepository appointmentRepo;
        QueueRepository queueRepo;
        ConsultationRepository consultationRepo;
        MedicationRepository medicationRepo;
        PrescriptionRepository prescriptionRepo;
        InvoiceRepository invoiceRepo;
        ActivityLogRepository activityLogRepo;

        PatientService patientService;
        ConsultationService consultationService;
        PharmacyService pharmacyService;

        RealJsonContext(Path dir) {
            this.dir = dir;
            reloadAll();
        }

        void reloadAll() {
            this.departmentRepo = new DepartmentRepository(dir.resolve("departments.json"));
            this.userRepo = new UserRepository(dir.resolve("users.json"));
            this.patientRepo = new PatientRepository(dir.resolve("patients.json"));
            this.appointmentRepo = new AppointmentRepository(dir.resolve("appointments.json"));
            this.queueRepo = new QueueRepository(dir.resolve("queue.json"));
            this.medicationRepo = new MedicationRepository(dir.resolve("medications.json"));
            this.prescriptionRepo = new PrescriptionRepository(dir.resolve("prescriptions.json"));
            this.consultationRepo = new ConsultationRepository(dir.resolve("consultations.json"));
            this.invoiceRepo = new InvoiceRepository(dir.resolve("invoices.json"));
            this.activityLogRepo = new ActivityLogRepository(dir.resolve("activity_logs.json"));

            this.patientService = new PatientService(patientRepo, eventPublisher);
            this.consultationService = new ConsultationService(
                    consultationRepo, appointmentRepo, patientRepo, prescriptionRepo, eventPublisher);
            this.pharmacyService = new PharmacyService(medicationRepo, prescriptionRepo, eventPublisher);
        }

        String summaryBanner() {
            return String.format(
                    "JSON Dir: %s | Patients: %d | Appointments: %d | Invoices: %d | Logs: %d",
                    dir.toAbsolutePath().getFileName(),
                    patientRepo.findAll().size(),
                    appointmentRepo.findAll().size(),
                    invoiceRepo.findAll().size(),
                    activityLogRepo.findAll().size()
            );
        }

        Optional<User> currentAdmin() {
            for (User u : userRepo.findAll()) {
                if (u instanceof Administrator) {
                    return Optional.of(u);
                }
            }
            List<User> all = userRepo.findAll();
            return all.isEmpty() ? Optional.empty() : Optional.of(all.get(0));
        }

        List<Doctor> allDoctors() {
            List<Doctor> docs = new ArrayList<>();
            for (User u : userRepo.findAll()) {
                if (u instanceof Doctor d) {
                    docs.add(d);
                }
            }
            return docs;
        }

        List<Appointment> appointmentsByDate(LocalDate targetDate) {
            List<Appointment> result = new ArrayList<>();
            for (Appointment a : appointmentRepo.findAll()) {
                LocalDateTime dt = readField(a, "dateTime", LocalDateTime.class);
                if (dt != null && dt.toLocalDate().equals(targetDate)) {
                    result.add(a);
                }
            }
            return result;
        }

        List<Appointment> appointmentsByPatient(String patientId) {
            List<Appointment> result = new ArrayList<>();
            for (Appointment a : appointmentRepo.findAll()) {
                if (a != null && patientId.equals(a.getPatientId())) {
                    result.add(a);
                }
            }
            return result;
        }

        List<ActivityLogEntry> recentActivities(int limit) {
            List<ActivityLogEntry> all = new ArrayList<>(activityLogRepo.findAll());
            all.sort(Comparator.comparing(
                    (ActivityLogEntry e) -> {
                        LocalDateTime ts = readField(e, "timestamp", LocalDateTime.class);
                        return ts != null ? ts : LocalDateTime.MIN;
                    }
            ).reversed());
            int count = Math.min(Math.max(limit, 0), all.size());
            return new ArrayList<>(all.subList(0, count));
        }

        List<Medication> lowStockMedications() {
            List<Medication> low = new ArrayList<>();
            for (Medication m : medicationRepo.findAll()) {
                Integer qty = readField(m, "stockQuantity", Integer.class);
                Integer reorder = readField(m, "reorderLevel", Integer.class);
                if (qty != null && reorder != null && qty <= reorder) {
                    low.add(m);
                }
            }
            return low;
        }

        List<QueueEntry> activeQueueEntries() {
            List<QueueEntry> active = new ArrayList<>();
            for (QueueEntry q : queueRepo.findAll()) {
                Object status = readField(q, "status", Object.class);
                String name = status != null ? status.toString() : "";
                if ("WAITING".equals(name) || "CALLED".equals(name) || "IN_CONSULTATION".equals(name)) {
                    active.add(q);
                }
            }
            return active;
        }

        List<Invoice> unpaidInvoices() {
            List<Invoice> unpaid = new ArrayList<>();
            for (Invoice inv : invoiceRepo.findAll()) {
                if (inv.getStatus() != InvoiceStatus.PAID) {
                    unpaid.add(inv);
                }
            }
            return unpaid;
        }

        DashboardSummary buildDashboardSummary(LocalDate targetDate) {
            LocalDate date = targetDate != null ? targetDate : LocalDate.now();
            List<Appointment> dayAppointments = appointmentsByDate(date);

            Set<String> uniquePatients = new HashSet<>();
            int awaitingCheckIn = 0;
            int activeInDay = 0;
            int completedCount = 0;
            int cancelledCount = 0;

            for (Appointment a : dayAppointments) {
                if (a.getPatientId() != null) {
                    uniquePatients.add(a.getPatientId());
                }
                String st = a.getStatus() != null ? a.getStatus().name() : "";
                if (st.equals("BOOKED")) {
                    awaitingCheckIn++;
                } else if (st.equals("CHECKED_IN") || st.equals("IN_PROGRESS")) {
                    activeInDay++;
                } else if (st.contains("COMPLETE")) {
                    completedCount++;
                } else if (st.contains("CANCEL") || st.contains("NO_SHOW")) {
                    cancelledCount++;
                }
            }

            int waitingQueue = activeInDay;
            if (date.equals(LocalDate.now())) {
                int qCount = 0;
                for (QueueEntry q : queueRepo.findAll()) {
                    Object status = readField(q, "status", Object.class);
                    String s = status != null ? status.toString() : "";
                    if ("WAITING".equals(s) || "CALLED".equals(s) || "IN_CONSULTATION".equals(s)) {
                        qCount++;
                    }
                }
                waitingQueue = qCount;
            }

            double dailyRevenue = 0.0;
            for (Invoice inv : invoiceRepo.findAll()) {
                for (Payment p : inv.getPayments()) {
                    if (p != null && p.getPaidAt() != null
                            && date.equals(p.getPaidAt().toLocalDate())) {
                        dailyRevenue += p.getAmount();
                    }
                }
            }

            int lowStockCount = lowStockMedications().size();
            double avgWaitMinutes = waitingQueue > 0 ? waitingQueue * 12.0 : 0.0;

            return new DashboardSummary(
                    uniquePatients.size(),
                    dayAppointments.size(),
                    awaitingCheckIn,
                    waitingQueue,
                    avgWaitMinutes,
                    completedCount,
                    cancelledCount,
                    dailyRevenue,
                    lowStockCount
            );
        }

        Invoice generateAndSaveInvoice(String consultationId, double discountAmount) {
            Consultation consultation = consultationRepo.findById(consultationId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Consultation not found in data/consultations.json: " + consultationId
                                    + " (Try CONS-148 or CONS-149)"));

            String patientId = readField(consultation, "patientId", String.class);
            String doctorId = readField(consultation, "doctorId", String.class);

            double consultationFee = 400.0;
            if (doctorId != null) {
                Optional<User> docUser = userRepo.findById(doctorId);
                if (docUser.isPresent() && docUser.get() instanceof Doctor doc) {
                    Double fee = readField(doc, "consultationFee", Double.class);
                    if (fee != null && fee > 0) {
                        consultationFee = fee;
                    }
                }
            }

            List<InvoiceItem> items = new ArrayList<>();
            items.add(new InvoiceItem("Consultation Fee", 1, consultationFee));
            double subtotal = consultationFee;

            List<?> tests = readField(consultation, "testRequests", List.class);
            if (tests != null) {
                for (Object t : tests) {
                    String testName = readField(t, "testName", String.class);
                    Double testFee = readField(t, "fee", Double.class);
                    if (testName != null && testFee != null) {
                        items.add(new InvoiceItem(testName, 1, testFee));
                        subtotal += testFee;
                    }
                }
            }

            if (discountAmount < 0 || discountAmount > subtotal) {
                throw new IllegalArgumentException(
                        "Discount must be between 0 and subtotal (" + subtotal + ").");
            }

            String nextId = String.format("INV-2026-%04d", 150 + invoiceRepo.findAll().size() + 1);
            Invoice invoice = new Invoice(
                    nextId,
                    patientId != null ? patientId : "P-1001",
                    consultationId,
                    items,
                    subtotal,
                    discountAmount,
                    subtotal - discountAmount
            );
            invoiceRepo.save(invoice);

            appendActivity(
                    EventType.INVOICE_GENERATED,
                    "Generated invoice " + nextId + " for consultation " + consultationId
            );
            return invoice;
        }

        Invoice recordAndSavePayment(String invoiceId, double amount, PaymentMethod method) {
            Invoice invoice = invoiceRepo.findById(invoiceId)
                    .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + invoiceId));

            String actorId = currentAdmin().map(Person::getId).orElse("U-004");
            String paymentId = String.format("PAY-%03d", totalPaymentCount() + 1);
            Payment payment = new Payment(paymentId, invoiceId, amount, method, LocalDateTime.now(), actorId);

            InvoiceSnapshot snapshot = invoice.captureSnapshot();
            invoice.addPayment(payment);
            try {
                invoiceRepo.save(invoice);
            } catch (DataPersistenceException ex) {
                invoice.restoreFromSnapshot(snapshot);
                throw ex;
            }

            appendActivity(
                    EventType.PAYMENT_RECORDED,
                    String.format("Payment EGP %.2f (%s) saved to JSON for %s", amount, method, invoiceId)
            );
            return invoice;
        }

        private int totalPaymentCount() {
            int count = 0;
            for (Invoice inv : invoiceRepo.findAll()) {
                count += inv.getPayments().size();
            }
            return count;
        }

        private void appendActivity(EventType type, String description) {
            String entryId = String.format("LOG-%03d", activityLogRepo.findAll().size() + 1);
            activityLogRepo.save(new ActivityLogEntry(entryId, type, description, LocalDateTime.now()));
        }

        @SuppressWarnings("unchecked")
        private static <R> R readField(Object target, String fieldName, Class<R> expectedType) {
            if (target == null) {
                return null;
            }
            Class<?> current = target.getClass();
            while (current != null && current != Object.class) {
                try {
                    Field f = current.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    Object val = f.get(target);
                    if (val == null) {
                        return null;
                    }
                    if (expectedType.isInstance(val)) {
                        return (R) val;
                    }
                    return null;
                } catch (NoSuchFieldException ignored) {
                    current = current.getSuperclass();
                } catch (IllegalAccessException e) {
                    return null;
                }
            }
            return null;
        }
    }
}