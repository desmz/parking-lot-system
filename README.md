# Parking Lot Management System

**Phase 1-2: Foundation + Parking Structure**

## Project Overview

This is a Java-based Parking Lot Management System built for a university final-year Object-Oriented Analysis & Design course. The system uses:

- **Java Swing** for GUI
- **SQLite** for data persistence
- **Apache Ant** for build automation
- **Observer Pattern** for real-time UI updates

---

## Prerequisites

- **Java Development Kit (JDK)** 11 or higher
- **Apache Ant** 1.10 or higher
- **SQLite JDBC Driver** (included in `lib/` folder)

---

## Project Structure

```
parking-lot-system/
├── src/
│   └── parkinglotmanagementsystem/
│       ├── Main.java
│       ├── model/              # Domain objects (ParkingSpot, Vehicle, etc.)
│       ├── service/            # Business logic (ParkingService, etc.)
│       ├── dao/                # Database access (DAOs, DatabaseManager)
│       ├── strategy/           # Fine calculation strategies
│       ├── observer/           # Observer pattern components
│       ├── controller/         # UI controllers
│       ├── ui/                 # Swing GUI components
│       └── util/               # Utilities (validation, time, constants)
├── lib/
│   └── sqlite-jdbc-3.45.0.0.jar
├── build/                      # Compiled .class files
├── dist/                       # Executable JAR
├── build.xml                   # Apache Ant build script
└── README.md
```

---

## Setup Instructions

### Step 1: Download SQLite JDBC Driver

Download the SQLite JDBC driver from:
https://github.com/xerial/sqlite-jdbc/releases

Place `sqlite-jdbc-3.45.0.0.jar` in the `lib/` folder.

**Direct download link:**
```bash
cd lib
wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar
```

### Step 2: Compile the Project

```bash
ant compile
```

### Step 3: Run the Application

```bash
ant run
```

### Step 4: Create Executable JAR (Optional)

```bash
ant jar
```

Run the JAR:
```bash
cd dist
java -jar ParkingLotSystem.jar
```

---

## Apache Ant Build Targets

| Target | Description |
|--------|-------------|
| `ant clean` | Delete build and dist directories |
| `ant compile` | Compile source files |
| `ant run` | Compile and run the application |
| `ant jar` | Create executable JAR file |
| `ant clean-build` | Clean, then build JAR |

---

## Phase 1-2 Features Implemented

### ✅ Database Layer
- SQLite database with 7 tables
- DatabaseManager with connection pooling
- Auto-initialization of schema

### ✅ Domain Model
- Enums: SpotType, SpotStatus, VehicleType, FineType, FineScheme, PaymentMethod
- ParkingSpot with spot allocation logic
- Vehicle hierarchy (Motorcycle, Car, SUV, HandicappedVehicle)
- Floor and ParkingLot structure

### ✅ Data Access Layer (DAO)
- ParkingSpotDAO with CRUD operations
- Database queries for spot availability

### ✅ Business Logic (Service)
- ParkingService for spot allocation
- Parking lot initialization (5 floors, 4 rows, 10 spots per row)
- Vehicle-spot compatibility validation

### ✅ Utilities
- PlateValidator (format: 3 letters + 4 digits)
- TimeUtil for duration calculations
- TicketGenerator for unique ticket IDs
- Constants for configuration

### ✅ Build System
- Complete Apache Ant build.xml
- Compilation, execution, and JAR creation targets

---

## Database Schema

### Tables Created

1. **parking_spots** - Spot details and status
2. **vehicles** - Vehicle registration
3. **tickets** - Parking tickets
4. **fines** - Fine records
5. **payments** - Payment transactions
6. **reservations** - Spot reservations
7. **system_config** - System configuration (fine scheme)

---

## Testing Phase 1-2

Run `Main.java` to see:

1. ✅ Database initialization
2. ✅ Parking lot structure creation (200 spots total)
3. ✅ Vehicle-spot compatibility testing
4. ✅ Spot allocation and release
5. ✅ Plate number validation
6. ✅ Occupancy reporting

---

## Parking Rules Implemented

| Vehicle Type | Allowed Spot Types |
|--------------|-------------------|
| Motorcycle | COMPACT only |
| Car | COMPACT or REGULAR |
| SUV | REGULAR only |
| Handicapped | ANY spot |

### Pricing Rules

| Spot Type | Rate | Special Conditions |
|-----------|------|-------------------|
| COMPACT | RM 2/hour | - |
| REGULAR | RM 5/hour | - |
| HANDICAPPED | RM 2/hour | FREE for handicapped vehicles |
| RESERVED | RM 10/hour | Fine if used without reservation |

---

## Next Phases

- **Phase 3**: Vehicle & Ticket Management
- **Phase 4**: Billing, Fine & Payment (with Strategy Pattern)
- **Phase 5**: Admin & Reporting
- **Phase 6**: Java Swing GUI
- **Phase 7**: Integration & Testing
- **Phase 8**: Documentation & UML Diagrams

---

## Module Responsibility (Team Division)

| Module | Responsible For |
|--------|----------------|
| Module 1 | Parking Structure & Allocation ✅ (COMPLETED) |
| Module 2 | Vehicle & Ticket Management |
| Module 3 | Billing, Fine & Payment |
| Module 4 | Admin & Reporting |
| Module 5 | Java Swing GUI |

---

## Troubleshooting

### Issue: "SQLite JDBC driver not found"
**Solution**: Ensure `sqlite-jdbc-3.45.0.0.jar` is in the `lib/` folder.

### Issue: "Database connection failed"
**Solution**: Check file permissions. SQLite will create `parking_lot.db` in the project root.

### Issue: Compilation errors
**Solution**: Ensure JDK 11+ is installed and `JAVA_HOME` is set correctly.

---

## Contact

For questions or issues, contact your course lecturer/tutor.

---

**Last Updated**: Phase 1-2 Implementation - Foundation & Parking Structure
