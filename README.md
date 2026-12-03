# CareFlow — Smart Hospital Management System

Project skeleton aligned 1-to-1 with the **CareFlow UML Design Plan** (Class Diagrams 2A & 2B, Package Diagram 7, Component Diagram 10, Sequence Diagrams 3, 4, & 13, Communication Diagram 8, Object Diagram 9, Activity Diagram 5, and State Machine Diagrams 6, 11, & 12).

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

## Compile & Verify (JDK 17+)

### Using javac directly
```bash
javac -d out $(find src/main/java -name "*.java")
```

### Using Windows PowerShell
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -d out (Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName })
```

### Using Maven
```bash
mvn compile
```
