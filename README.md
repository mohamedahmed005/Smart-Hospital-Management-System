# CareFlow — Smart Hospital Management System

Work in progress: the persistence layer is implemented, most business logic and UI are still stubs. The skeleton is aligned 1-to-1 with the **CareFlow UML Design Plan** (Class Diagrams 2A & 2B, Package Diagram 7, Component Diagram 10, Sequence Diagrams 3, 4, & 13, Communication Diagram 8, Object Diagram 9, Activity Diagram 5, and State Machine Diagrams 6, 11, & 12).

## Layered Package Structure

```text
CareFlow-Hospital-System/
├── pom.xml
├── README.md
├── data/                                   # Local file-based persistence store
├── docs/uml/                               # Exported draw.io UML diagrams
└── src/
    ├── main/java/com/careflow/
    │   ├── CareFlowApp.java                # Application bootstrap entry point
    │   ├── gui/                            # Presentation Layer (11 Swing screens)
    │   ├── pattern/
    │   │   ├── facade/                     # [Core] IHospitalFacade, HospitalSystemFacade
    │   │   ├── factory/                    # [Core] Report, ReportGenerator & concrete reports
    │   │   ├── decorator/                  # [Core] BillableCharge & dynamic invoice decorators
    │   │   ├── state/                      # [Core] AppointmentState & 6 concrete states
    │   │   ├── observer/                   # [Core] EventType, HospitalEvent, Publisher/Listener
    │   │   ├── proxy/                      # [Bonus] HospitalAccessProxy (RBAC)
    │   │   ├── builder/                    # [Bonus] ConsultationBuilder
    │   │   └── strategy/                   # [Bonus] QueueOrderingStrategy & 3 policies
    │   ├── service/                        # Business Logic Layer (10 services)
    │   ├── model/                          # Domain Entities (26) & Enumerations (9)
    │   ├── repository/                     # Generic Repository<T, ID> & 10 file repositories
    │   └── exception/                      # HospitalException & 7 custom exceptions
    └── test/java/com/careflow/             # Unit & edge-case test skeletons (6 classes)
```

## Design Patterns Included (5 Core + 3 Bonus, No Singleton)

| Tier | Category | Pattern | Package |
| :--- | :--- | :--- | :--- |
| Core | Creational | Factory Method | `com.careflow.pattern.factory` |
| Core | Structural | Facade | `com.careflow.pattern.facade` |
| Core | Structural | Decorator | `com.careflow.pattern.decorator` |
| Core | Behavioral | State | `com.careflow.pattern.state` |
| Core | Behavioral | Observer | `com.careflow.pattern.observer` |
| Bonus | Creational | Builder | `com.careflow.pattern.builder` |
| Bonus | Structural | Protection Proxy | `com.careflow.pattern.proxy` |
| Bonus | Behavioral | Strategy | `com.careflow.pattern.strategy` |

## Build (JDK 17+, Maven)

```bash
mvn compile
```

Gson 2.10.1 is declared in `pom.xml`, so plain `javac` needs the Gson jar on the classpath. The app does not run yet: `CareFlowApp.main` is a stub.

## Done so far

- `FileRepository`: in-memory cache, JSON load with corruption checks, temp-file-and-move writes, rollback on failed save or delete.
- `JsonStorageConfig`: date/time adapters and `@type` handling for `User` subclasses and appointment states.
- Models store IDs instead of object references (`Appointment`, `Consultation`, `Invoice`, `QueueEntry`, `PrescriptionItem`, `Doctor`, `MedicalRecord`); `Department` no longer holds a doctor list.
- Wildcard imports in the edited files.

Verified: main sources compile, and an `Appointment` and a `Doctor` survive a save and reload. The test classes are still empty.

## Known limitations

- `findById` returns the cached object, so a failed save does not undo changes made to it.
- `extractId` is called from the constructor; it must not depend on subclass fields.
- Use one repository instance per data file.
- Class Diagram Part A and two sequence diagrams are updated to ID references.

## Agree on these first (all four)

- Getters and setters: most model fields have none yet. Each owner adds them early.
- Dispense history has no repository. Person 3 decides where `DispenseRecord` is stored.
- Methods that need another entity (for example `getDispensedCost`) must look it up by ID in a service. Changing their signatures needs team agreement.
- `HospitalSystemFacade` and `HospitalAccessProxy` are shared files: use small, frequent pull requests.

Suggested order: models, then repository queries, services, facade and proxy, GUI. Write tests alongside services. Person 4 delivers `DefaultEventPublisher` early because the panels listen to it.

## Work split

Effort points are a rough estimate (a screen method weighs more than a one-line delegation), so method counts differ while points stay close.

| Owner | Methods | Test classes | Effort points |
|---|---|---|---|
| Person 1: Auth, users, doctors and departments | 96 | 2 | 148 |
| Person 2: Appointments and live queue | 120 | 2 | 156 |
| Person 3: Patients, consultations and pharmacy | 97 | 1 | 157 |
| Person 4: Billing, reports, events and dashboard | 85 | 1 | 147 |

### Person 1: Auth, users, doctors and departments

- [done] `User`: authenticate, hasPermission, updatePermissions
- [done] `Person`: validateContactInfo
- [done] `Doctor`: isAvailableAt, addWorkingHours, updateWorkingSchedule, getAllowedPermissions
- [done] `Department`: addDoctor, removeDoctor, getActiveDoctors
- [done] `WorkingHours`: contains, overlaps
- [done] `Administrator`: getAllowedPermissions
- [done] `Receptionist`: getAllowedPermissions
- [done] `Pharmacist`: getAllowedPermissions
- [done] `Accountant`: getAllowedPermissions
- [done] `Patient`: getAge, addAllergy, matchesSearch
- [done] `PatientRepository`: findByPhone, searchByKeyword
- [done] `UserRepository`: findByUsername, findDoctorsByDepartment, findAllDoctors
- [done] `DepartmentRepository`: findByName
- [done] `AuthService`: login, hasRole, hasPermission, createUser, updateUser, deactivateUser, getAllUsers, updateUserPermissions
- [done] `DoctorDepartmentService`: addDepartment, updateDepartment, getAllDepartments, addDoctor, updateDoctor, deactivateDoctor, configureWorkingSchedule, getDoctorsByDepartment, getAllDoctors
- [done] `LoginFrame`: display, onLoginSubmit, showLoginError, openMainDashboard
- [done] `MainDashboardFrame`: configureRoleBasedNavigation, navigateToModule, onLogout, showNotification
- [ ] `DoctorDepartmentPanel`: refreshDepartmentsAndDoctors, onAddDepartment, onUpdateDepartment, onAddDoctor, onEditDoctor, onDeactivateDoctor, onConfigureWorkingSchedule, onManageUsersAndPermissions
- [ ] `CareFlowApp`: main
- [done] `HospitalSystemFacade`: login, logout, getCurrentUser, createUser, updateUser, deactivateUser, getAllUsers, updateUserPermissions, addDepartment, updateDepartment, getAllDepartments, addDoctor, updateDoctor, deactivateDoctor, configureWorkingSchedule, getDoctorsByDepartment, getAllDoctors
- [done] `HospitalAccessProxy`: login, logout, getCurrentUser, createUser, updateUser, deactivateUser, getAllUsers, updateUserPermissions, addDepartment, updateDepartment, getAllDepartments, addDoctor, updateDoctor, deactivateDoctor, configureWorkingSchedule, getDoctorsByDepartment, getAllDoctors, verifyRole, verifyPermission
- [ ] Tests: AccessProxySecurityTest, PersistenceRollbackTest

### Person 2: Appointments and live queue

- [ ] `Appointment`: checkIn, startConsultation, complete, cancel, markNoShow, reschedule, conflictsWith
- [ ] `QueueEntry`: markCalled, markInConsultation, markNoResponse, markCompleted, getWaitTimeMinutes
- [ ] `BookedState`: checkIn, start, complete, cancel, markNoShow, reschedule
- [ ] `CheckedInState`: checkIn, start, complete, cancel, markNoShow, reschedule
- [ ] `InProgressState`: checkIn, start, complete, cancel, markNoShow, reschedule
- [ ] `CompletedState`: checkIn, start, complete, cancel, markNoShow, reschedule
- [ ] `CancelledState`: checkIn, start, complete, cancel, markNoShow, reschedule
- [ ] `NoShowState`: checkIn, start, complete, cancel, markNoShow, reschedule
- [ ] `FifoQueueStrategy`: selectNext, sortQueue
- [ ] `PriorityFirstQueueStrategy`: selectNext, sortQueue
- [ ] `WeightedWaitPriorityStrategy`: selectNext, sortQueue, computePriorityScore
- [ ] `AppointmentRepository`: findByDoctorAndDate, findByDate, findByPatientId
- [ ] `QueueRepository`: findActiveByDoctor, findAllActive, findByToken
- [ ] `AppointmentService`: bookAppointment, rescheduleAppointment, cancelAppointment, checkInPatient, markNoShow, getAvailableSlots, getDoctorSchedule, getAppointmentsByDate, getAppointmentsByPatient, validateBookingRules
- [ ] `QueueService`: enqueuePatient, callNextPatient, handleNoResponse, removeFromQueue, getLiveQueue, getAllActiveQueueEntries, getAverageWaitMinutes, generateToken
- [ ] `AppointmentSchedulePanel`: refreshSchedule, switchViewMode, onBookAppointment, onRescheduleAppointment, onCancelAppointment, onCheckInPatient, onHospitalEvent
- [ ] `LiveQueuePanel`: refreshQueueTable, renderQueueMetrics, onCallNextPatient, onMarkNoResponse, onChangeQueueStrategy, onHospitalEvent
- [ ] `HospitalSystemFacade`: bookAppointment, rescheduleAppointment, cancelAppointment, markNoShow, getAvailableSlots, getDoctorSchedule, getAppointmentsByDate, getAppointmentsByPatient, checkInPatient, callNextPatient, handleNoResponsePatient, getLiveQueue, getAllActiveQueueEntries, setQueueOrderingStrategy
- [ ] `HospitalAccessProxy`: bookAppointment, rescheduleAppointment, cancelAppointment, markNoShow, getAvailableSlots, getDoctorSchedule, getAppointmentsByDate, getAppointmentsByPatient, checkInPatient, callNextPatient, handleNoResponsePatient, getLiveQueue, getAllActiveQueueEntries, setQueueOrderingStrategy
- [ ] Tests: AppointmentLifecycleTest, QueueStrategyTest

### Person 3: Patients, consultations and pharmacy

- [done] `MedicalRecord`: addConsultation, getPastDiagnoses, getPastPrescriptions
- [done] `Consultation`: getTotalTestFees
- [done] `VitalSigns`: validate
- [done] `TestRequest`: validate
- [done] `Prescription`: addItem, isFullyDispensed, hasPendingItems, updateFulfillmentStatus, reject
- [done] `PrescriptionItem`: getRemainingQty, recordDispensed, getDispensedCost
- [done] `DispenseRecord`: formatSummary
- [done] `ConsultationBuilder`: build
- [done] `ConsultationRepository`: findByPatientId, findByAppointmentId
- [done] `PrescriptionRepository`: findByStatus, findByPatientId
- [done] `PatientService`: registerPatient, updatePatient, getPatientById, searchPatients, getAllPatients, validateUniquePatient
- [done] `ConsultationService`: startConsultation, completeConsultation, getPatientConsultations, getConsultationByAppointment
- [done] `PharmacyService`: addMedication, restockMedication, getAllMedications, searchMedications, getLowStockMedications, getPendingPrescriptions, dispensePrescription, dispenseRemaining, rejectPrescription, getDispenseHistory
- [done] `PatientDirectoryPanel`: refreshTable, onSearch, onAddPatient, onEditPatient, onViewPatientHistory, showFeedback
- [done] `ConsultationPanel`: loadPatientWorkspace, renderPatientSummaryAndHistory, onStartConsultation, onAddTestRequest, onAddPrescriptionItem, onCompleteVisit, showValidationError
- [done] `PharmacyInventoryPanel`: refreshInventoryAndPrescriptions, onSearchMedication, onAddMedication, onAddStock, onDispensePrescription, onDispenseRemaining, onRejectPrescription, onHospitalEvent
- [done] `HospitalSystemFacade`: registerPatient, updatePatient, getPatientById, searchPatients, getAllPatients, startConsultation, completeConsultation, getPatientConsultations, addMedication, restockMedication, getAllMedications, searchMedications, getLowStockMedications, getPendingPrescriptions, dispensePrescription, dispenseRemaining, rejectPrescription, getDispenseHistory
- [done] `HospitalAccessProxy`: registerPatient, updatePatient, getPatientById, searchPatients, getAllPatients, startConsultation, completeConsultation, getPatientConsultations, addMedication, restockMedication, getAllMedications, searchMedications, getLowStockMedications, getPendingPrescriptions, dispensePrescription, dispenseRemaining, rejectPrescription, getDispenseHistory
- [ ] Tests: PharmacyStockTest

### Person 4: Billing, reports, events and dashboard

- [done] `Invoice`: addPayment, getRemainingBalance, updateStatus, captureSnapshot, restoreFromSnapshot
- [done] `Payment`: validateAgainst
- [done] `ActivityLogEntry`: formatEntry
- [done] `Medication`: hasSufficientStock, deductStock, restock, getStockStatus
- [done] `BaseConsultationCharge`: getDescription, getLineItems
- [done] `DiscountChargeDecorator`: getDescription, calculateCost, getLineItems
- [done] `MedicationChargeDecorator`: getDescription, calculateCost, getLineItems
- [done] `TestChargeDecorator`: getDescription, calculateCost, getLineItems
- [done] `DailyOperationsReport`: generateContent, exportSummaryRows
- [done] `DailyOperationsReportGenerator`: createReport
- [done] `InventoryReport`: generateContent, exportSummaryRows
- [done] `InventoryReportGenerator`: createReport
- [done] `RevenueReport`: generateContent, exportSummaryRows
- [done] `RevenueReportGenerator`: createReport
- [done] `DefaultEventPublisher`: subscribe, unsubscribe, notifyListeners
- [done] `InvoiceRepository`: findByPatientId, findByStatus
- [done] `ActivityLogRepository`: findLatest
- [done] `MedicationRepository`: findByName, findLowStock, searchByKeyword
- [done] `BillingService`: generateInvoice, recordPayment, getInvoicesByPatient, getUnpaidInvoices, getAllInvoices, calculateDailyRevenue, buildChargeChain
- [done] `ReportService`: generateReport, getDashboardMetrics
- [done] `ActivityLogService`: onHospitalEvent, getRecentActivities
- [done] `BillingPanel`: refreshInvoices, onGenerateInvoice, onProcessPayment, renderInvoiceDetails, renderPaymentHistory, showPaymentError, onHospitalEvent
- [done] `ReportsPanel`: onGenerateDailyOperationsReport, onGenerateRevenueReport, onGenerateInventoryReport, renderReportOutput, onFilterAndSort
- [done] `OverviewPanel`: refreshDashboard, renderMetricsCards, renderWeeklyAppointmentsChart, renderRecentActivity, renderTodaySchedule, onHospitalEvent
- [done] `HospitalSystemFacade`: generateInvoice, recordPayment, getInvoicesByPatient, getUnpaidInvoices, getAllInvoices, generateReport, getDashboardMetrics, getRecentActivities
- [done] `HospitalAccessProxy`: generateInvoice, recordPayment, getInvoicesByPatient, getUnpaidInvoices, getAllInvoices, generateReport, getDashboardMetrics, getRecentActivities
- [ ] Tests: BillingDecoratorAndPaymentTest
