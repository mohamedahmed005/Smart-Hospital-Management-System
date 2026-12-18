# CareFlow — Smart Hospital Management System

[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Build-Maven-blue)](https://maven.apache.org/)
[![UI](https://img.shields.io/badge/UI-Java%20Swing-6f42c1)](https://docs.oracle.com/javase/tutorial/uiswing/)

CareFlow is a desktop hospital management system built with Java 17 and Swing. It brings administrative and clinical workflows into one application, from patient registration and appointment scheduling to consultations, pharmacy dispensing, billing, and operational reporting.

The project is organized around a layered architecture, JSON-based local persistence, role-based access control, and a set of object-oriented design patterns. It is suitable for academic demonstration, design-pattern study, and as a foundation for further development.

## Contents

- [Highlights](#highlights)
- [User roles](#user-roles)
- [Main workflows](#main-workflows)
- [Technology stack](#technology-stack)
- [Architecture](#architecture)
- [Design patterns](#design-patterns)
- [Data and persistence](#data-and-persistence)
- [Requirements](#requirements)
- [Build and run](#build-and-run)
- [Tests](#tests)
- [Project structure](#project-structure)
- [UML documentation](#uml-documentation)
- [Security and privacy](#security-and-privacy)
- [License](#license)

## Highlights

- Staff login and permission-based access to system functions.
- Patient directory, demographic information, allergies, and medical history.
- Department and doctor management, including working hours and appointment availability.
- Appointment scheduling with conflict checks, rescheduling, cancellation, check-in, and no-show handling.
- Live queue management with interchangeable ordering policies.
- Consultation records with symptoms, vital signs, diagnosis, notes, test requests, and prescriptions.
- Medication catalog and stock management, prescription fulfillment, and low-stock monitoring.
- Invoice generation, configurable charge composition, discounts, payment tracking, and balance calculation.
- Operational, revenue, and inventory reporting with dashboard summaries.
- Activity events that allow interested services and UI components to respond to system changes.
- Local JSON persistence through a reusable repository layer.

## User roles

CareFlow models five staff roles. Access is controlled by user role and permissions.

| Role | Typical responsibilities |
|---|---|
| Administrator | Manage users, staff, departments, system settings, and permissions. |
| Receptionist | Register patients, schedule appointments, check patients in, and manage the waiting queue. |
| Doctor | Review patient history, conduct consultations, record diagnoses and tests, and create prescriptions. |
| Pharmacist | Review prescriptions, dispense medication, and maintain pharmacy inventory. |
| Accountant | Generate invoices, record payments, and review billing and revenue information. |

The exact actions available to a user are determined by the permissions granted to that account.

## Main workflows

### Patient visit

1. A receptionist registers or finds a patient.
2. An appointment is booked against an available doctor time slot.
3. On arrival, the appointment is checked in and a queue entry is created.
4. The doctor starts a consultation and records clinical information.
5. Tests and prescriptions can be included in the consultation.
6. Pharmacy staff fulfill the prescription and update stock.
7. Billing creates an invoice and records one or more payments.
8. System events can update activity history and interested screens.

### Appointment scheduling

The scheduling workflow verifies that the patient and doctor exist, that the patient and doctor are active, and that the requested time fits the doctor's working schedule. It also checks for overlapping appointments for the doctor or patient. The appointment lifecycle is represented by explicit states, and invalid transitions are rejected.

### Queue management

After check-in, a patient is represented by a queue entry. Queue ordering can use one of several strategies, including first-in-first-out, priority-first, and weighted waiting time. Queue status tracks progress from waiting and being called through consultation completion or removal.

### Consultation and prescription

A consultation associates the patient, doctor, and appointment with clinical notes, vital signs, diagnosis, test requests, and an optional prescription. Prescription items track prescribed, dispensed, and remaining quantities. The pharmacy workflow deducts stock and updates fulfillment status as medication is dispensed.

### Billing and payment

Invoices are produced from consultation charges and applicable additions or discounts. Payments are validated against the remaining balance. The invoice tracks total, paid amount, remaining balance, payment history, and settlement status. If persisting a payment fails, the previous invoice payment state is restored.

## Technology stack

| Area | Technology |
|---|---|
| Language/runtime | Java 17 |
| Desktop interface | Java Swing |
| Build and dependency management | Apache Maven |
| JSON serialization | Gson 2.10.1 |
| Unit testing | JUnit Jupiter 5.10.2 |
| Persistence | Local JSON files via repository classes |

## Architecture

CareFlow separates presentation, application services, domain models, and persistence. The UI calls the system facade; the access proxy checks permissions; services coordinate business operations; repositories load and save domain data.

```mermaid
flowchart LR
    UI[ Swing UI ] --> Proxy[HospitalAccessProxy]
    Proxy --> Facade[IHospitalFacade / HospitalSystemFacade]
    Facade --> Services[Application Services]
    Services --> Models[Domain Models]
    Services --> Repositories[Repository Interfaces]
    Repositories --> Storage[JSON Files]
    Services --> Events[Event Publisher]
    Events --> Listeners[Activity Log and UI Listeners]
```

### Presentation layer — `gui`

Contains the login window, dashboard, and workflow panels. The interface is built from Swing components and delegates application actions through the system facade instead of directly managing persistence.

### Access and application interface — `pattern.proxy` and `pattern.facade`

`IHospitalFacade` defines the system-facing API. `HospitalSystemFacade` coordinates calls to the application services. `HospitalAccessProxy` applies user-role and permission checks before forwarding protected operations.

### Service layer — `service`

Services implement workflows and coordinate domain models, repositories, and events. Principal services include:

- `AuthService` — login, user lookup, and authorization support.
- `PatientService` — patient registration, updates, search, and validation.
- `DoctorDepartmentService` — doctors, departments, and working schedules.
- `AppointmentService` — booking, availability, rescheduling, cancellation, check-in, and no-show workflows.
- `QueueService` — queue entries, call-next behavior, and queue ordering.
- `ConsultationService` — consultation creation, completion, and patient history.
- `PharmacyService` — medication catalog, inventory, dispensing, and prescription fulfillment.
- `BillingService` — invoice creation, charge calculation, payment recording, and revenue totals.
- `ReportService` — operational report and dashboard coordination.
- `ActivityLogService` — event-driven activity history.

### Domain layer — `model`

Contains hospital entities, value objects, and enums. Examples include `Patient`, `Doctor`, `Department`, `Appointment`, `QueueEntry`, `Consultation`, `Prescription`, `Medication`, `Invoice`, and `Payment`. Persisted entities use identifiers to refer to related records where appropriate.

### Persistence layer — `repository`

The generic `Repository<T, ID>` API separates business workflows from storage. `FileRepository<T, ID>` provides JSON-backed storage and is extended by repositories for users, patients, appointments, consultations, prescriptions, medications, invoices, queue entries, departments, and activity logs.

### Events — `pattern.observer`

Services publish typed hospital events through `HospitalEventPublisher`. Listeners can respond to events without requiring each service to know about every UI panel or secondary workflow.

## Design patterns

| Pattern | Implementation | Purpose |
|---|---|---|
| Facade | `IHospitalFacade`, `HospitalSystemFacade` | Provides a unified API over application services. |
| Protection Proxy | `HospitalAccessProxy` | Enforces role and permission checks at the system boundary. |
| State | `AppointmentState` and concrete states | Encapsulates appointment lifecycle transitions and validation. |
| Strategy | `QueueOrderingStrategy` and queue policies | Allows queue ordering behavior to be selected or changed. |
| Observer | `HospitalEventPublisher`, listeners, and events | Broadcasts significant changes to interested components. |
| Builder | `ConsultationBuilder` | Creates consultation objects through a clear construction flow. |
| Decorator | `BillableCharge` and charge decorators | Composes invoice charges such as consultation, tests, medication, or discounts. |
| Factory Method | `ReportGenerator` implementations | Creates report types through dedicated generators. |

## Data and persistence

The application stores local data in the `data/` directory:

| File | Contents |
|---|---|
| `users.json` | Staff accounts and role information. |
| `patients.json` | Patient demographic and medical information. |
| `departments.json` | Hospital departments. |
| `appointments.json` | Appointment schedule and lifecycle state. |
| `queue.json` | Queue entries and status. |
| `consultations.json` | Consultation records and clinical details. |
| `prescriptions.json` | Prescriptions and fulfillment quantities. |
| `medications.json` | Medication catalog and stock levels. |
| `invoices.json` | Invoice items, totals, and payment history. |
| `activity_logs.json` | Recorded system activity. |

The repository layer serializes data with Gson. Date and time values and polymorphic model types are configured through `JsonStorageConfig`. File updates use temporary-file replacement to reduce the chance of leaving partially written data.

To preserve application data, back up the `data/` directory while the application is closed. Avoid committing real patient data or production credentials to source control.

## Requirements

- JDK 17 or later.
- Apache Maven 3.8 or later.
- A desktop environment that supports Java Swing.

## Build and run

Clone the repository, then change to its root directory.

### Build the application

```bash
mvn clean package
```

### Run from an IDE

Import the project as a Maven project, allow Maven to resolve dependencies, then run the main class:

```text
com.careflow.CareFlowApp
```

### Run from Windows PowerShell

```powershell
mvn -q dependency:build-classpath "-Dmdep.outputFile=target\classpath.txt"
$cp = "target\classes;$(Get-Content target\classpath.txt)"
java -cp $cp com.careflow.CareFlowApp
```

Run the application from the project root so the relative `data/` directory is resolved correctly. Demo accounts, if included in the project data, are defined in `data/users.json`.

## Tests

Run the automated test suite with:

```bash
mvn test
```

The test suite covers core scenarios including appointment lifecycle, queue strategies, pharmacy stock handling, billing and payment validation, access control, and persistence recovery.

## Project structure

```text
CareFlow/
├── data/                              # Local JSON storage
├── docs/
│   └── uml/                           # UML diagrams and review documentation
├── src/
│   ├── main/java/com/careflow/
│   │   ├── CareFlowApp.java           # Application startup and wiring
│   │   ├── exception/                 # Domain and application exceptions
│   │   ├── gui/                       # Swing windows and panels
│   │   ├── model/                     # Domain entities and enumerations
│   │   ├── pattern/                   # Design pattern implementations
│   │   ├── repository/                # Repository interfaces and JSON storage
│   │   └── service/                   # Application services
│   └── test/java/com/careflow/        # Automated tests
├── pom.xml                            # Maven configuration
└── README.md
```

## UML documentation

The `docs/uml/` directory contains Draw.io diagrams for the domain model, package and component architecture, use cases, workflows, object snapshots, communication, sequences, and lifecycle state machines.

- `CareFlow_Code_Aligned_Implementation.drawio` summarizes the implementation structure and key flows.
- `UML-Code-Review.md` records alignment decisions between the Java source and UML.
- Open `.drawio` files using [diagrams.net](https://www.diagrams.net/).

## Security and privacy

CareFlow includes role-based authorization concepts, but a local desktop application is not a substitute for a production security review. For any deployment with real patient information, use appropriate access controls, secure storage, backups, audit procedures, and applicable privacy safeguards. Never commit real credentials or patient records to a public repository.

## License

No license file is included. Add a license that reflects your intended use before publishing or redistributing the project.
