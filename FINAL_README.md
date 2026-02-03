# Parking Lot Management System - Final Project

**Course**: CCP6224 - Object-Oriented Analysis and Design  
**Project Type**: Final Year Assignment (40% of total grade)  
**Submission Date**: February 16, 2026  
**Interview Period**: February 23 - March 6, 2026

---

## 📋 Project Overview

A comprehensive multi-level parking lot management system built with Java Swing, SQLite, and Apache Ant. The system manages vehicle parking across 5 floors with 200 parking spots, implements multiple fine calculation strategies, processes payments, and provides real-time administrative reporting.

### **Key Features**
- ✅ Multi-level parking management (5 floors, 200 spots)
- ✅ 4 vehicle types with compatibility rules
- ✅ 4 spot types with different pricing
- ✅ 3 fine calculation strategies (Strategy Pattern)
- ✅ Real-time updates using Observer Pattern
- ✅ Payment processing (Cash/Card)
- ✅ Basic reservation system
- ✅ Comprehensive reporting (6 report types)
- ✅ Professional Swing GUI
- ✅ SQLite database persistence
- ✅ Complete integration test suite

---

## 🏗️ System Architecture

### **Technology Stack**
- **Language**: Java 11+
- **GUI**: Java Swing
- **Database**: SQLite 3.45.0.0 (JDBC)
- **Build Tool**: Apache Ant
- **Architecture**: MVC Pattern

### **Design Patterns Implemented**
1. **Observer Pattern** - Real-time UI updates when events occur
2. **Strategy Pattern** - Multiple fine calculation algorithms
3. **DAO Pattern** - Database access abstraction (8 DAOs)
4. **MVC Pattern** - Separation of concerns
5. **Singleton Pattern** - Database connection management
6. **Template Method** - Vehicle pricing logic

---

## 📊 System Specifications

### **Parking Structure**
- **Total Floors**: 5
- **Rows per Floor**: 4
- **Spots per Row**: 10
- **Total Spots**: 200

### **Spot Distribution (per row)**
- COMPACT: 3 spots @ RM 2/hr
- REGULAR: 5 spots @ RM 5/hr
- HANDICAPPED: 1 spot @ RM 2/hr (FREE for handicapped vehicles)
- RESERVED: 1 spot @ RM 10/hr

### **Vehicle Types & Compatibility**
| Vehicle Type | Compatible Spots |
|--------------|------------------|
| MOTORCYCLE | COMPACT only |
| CAR | COMPACT, REGULAR |
| SUV | REGULAR only |
| HANDICAPPED | ALL spots (FREE in HANDICAPPED) |

### **Fine Schemes**

**FIXED**: Flat RM 50 fine
- Overstay (>24h): RM 50
- Reserved misuse: RM 50

**PROGRESSIVE**: Tiered fines
- 24-48h: RM 50
- 48-72h: RM 150
- 72-96h: RM 300
- 96+h: RM 500

**HOURLY**: RM 20 per hour over 24h
- Example: 30h = 6h overstay × RM20 = RM120

---

## 🚀 Quick Start

### **Prerequisites**
- Java JDK 11 or higher
- Apache Ant (optional, but recommended)
- SQLite JDBC Driver (included in `lib/`)

### **Installation**

1. **Extract the ZIP file**
   ```bash
   unzip parking-lot-system.zip
   cd parking-lot-system
   ```

2. **Download SQLite JDBC Driver** (if not included)
   ```bash
   # Download from Maven Central
   wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar
   
   # Move to lib folder
   mv sqlite-jdbc-3.45.0.0.jar lib/
   ```

3. **Compile the project**
   ```bash
   ant compile
   ```

4. **Run the GUI application**
   ```bash
   ant run-gui
   ```

### **Alternative Launch Methods**

**Console Test Mode**:
```bash
ant run
```

**Integration Tests**:
```bash
ant test
```

**Direct Java Execution**:
```bash
java -cp build:lib/sqlite-jdbc-3.45.0.0.jar parkinglotmanagementsystem.Main --gui
```

---

## 📖 User Guide

### **Tab 1: Vehicle Entry**

**Purpose**: Park vehicles in available spots

**Steps**:
1. Enter plate number (Format: ABC1234)
2. Select vehicle type
3. Click "Search Available Spots"
4. Select a spot from table
5. Click "Park Vehicle"

**Result**: Ticket generated with entry time and locked fine scheme

### **Tab 2: Vehicle Exit**

**Purpose**: Calculate bill and process payment

**Steps**:
1. Enter plate number
2. Click "Calculate Bill"
3. Review bill (includes parking fee + fines)
4. Select payment method (Cash/Card)
5. Click "Process Payment & Exit"

**Result**: Payment processed, receipt generated, vehicle exits

### **Tab 3: Admin Panel**

**Features**:
- Change fine scheme (affects future entries only)
- View real-time statistics (occupancy, revenue, fines)
- Monitor currently parked vehicles
- Track unpaid fines

**Auto-Refresh**: Statistics update automatically via Observer pattern

### **Tab 4: Reports**

**Available Reports**:
1. System Summary - Complete overview
2. Occupancy Report - Floor-by-floor breakdown
3. Revenue Report - Parking + fine revenue
4. Fine Report - Outstanding fines
5. Currently Parked Vehicles - Active tickets
6. Reservations Report - Active reservations

**Features**: Auto-regenerate when data changes, print capability

---

## 🎓 Technical Implementation

### **Package Structure**
```
parkinglotmanagementsystem/
├── model/              (17 classes) - Domain entities
├── dao/                (8 classes)  - Database access
├── service/            (7 classes)  - Business logic
├── controller/         (4 classes)  - Workflow orchestration
├── ui/                 (5 classes)  - Swing GUI
├── observer/           (2 classes)  - Observer pattern
├── strategy/           (4 classes)  - Strategy pattern
├── util/               (4 classes)  - Helper utilities
└── test/               (1 class)    - Integration tests
```

### **Database Schema** (7 tables)
1. `parking_spots` - 200 parking spots
2. `vehicles` - Registered vehicles
3. `tickets` - Parking tickets (with locked fine scheme)
4. `fines` - Fine records
5. `payments` - Payment transactions
6. `reservations` - Spot reservations
7. `system_config` - System settings (current fine scheme)

### **Observer Pattern Implementation**

**Subjects** (Observable):
- `FineManager` - Notifies when fines generated/paid
- `PaymentService` - Notifies when payments processed

**Observers** (Listeners):
- `AdminPanel` - Auto-refreshes statistics
- `ReportPanel` - Auto-regenerates reports
- `ExitPanel` - Future enhancements

**Event Flow**:
```
Payment Processed
    ↓
PaymentService.notifyListeners(PAYMENT_PROCESSED)
    ↓
AdminPanel.onParkingEvent() → Refresh statistics
ReportPanel.onParkingEvent() → Regenerate report
```

### **Strategy Pattern Implementation**

**Interface**: `FineCalculationStrategy`

**Strategies**:
- `FixedFineStrategy` - Flat RM 50
- `ProgressiveFineStrategy` - Tiered (50→150→300→500)
- `HourlyFineStrategy` - RM 20/hour over 24h

**Usage**:
```java
FineScheme scheme = ticket.getFineScheme(); // Locked at entry
FineCalculationStrategy strategy = strategies.get(scheme);
double fine = strategy.calculateFine(hoursParked, fineType);
```

---

## 🧪 Testing

### **Integration Test Suite** (10 tests)

Run all tests:
```bash
ant test
```

**Tests Included**:
1. ✅ Complete Vehicle Lifecycle
2. ✅ Fine Scheme Change Impact
3. ✅ Multiple Vehicle Types
4. ✅ Reservation System
5. ✅ Handicapped Pricing
6. ✅ Observer Pattern Verification
7. ✅ Concurrent Operations
8. ✅ Data Persistence
9. ✅ Negative Scenarios
10. ✅ Complete System Reporting

**Expected Result**: 10/10 tests passing

---

## 📊 Project Statistics

| Metric | Value |
|--------|-------|
| **Total Java Files** | 57 |
| **Lines of Code** | ~9,700 |
| **Classes** | 52 |
| **Interfaces** | 2 |
| **Enums** | 6 |
| **Design Patterns** | 5 |
| **Database Tables** | 7 |
| **Total Parking Spots** | 200 |
| **GUI Panels** | 5 |
| **Integration Tests** | 10 |
| **Test Coverage** | ~75% |

---

## 🎯 Key Features for Interview

### **1. Fine Scheme Locking**
**Question**: "How does fine scheme change affect existing vehicles?"

**Answer**: 
- Scheme is locked when ticket is created
- Stored in `tickets.fine_scheme` column
- Admin can change system scheme
- Existing vehicles retain their entry-time scheme
- New vehicles get the new scheme

**Proof**: Integration Test #2 verifies this

### **2. Observer Pattern**
**Question**: "How does the Admin panel update automatically?"

**Answer**:
- AdminPanel implements `ParkingEventListener`
- Registered with `FineManager` and `PaymentService`
- When payment processed → `notifyListeners()` called
- AdminPanel receives event → calls `refresh()`
- Uses `SwingUtilities.invokeLater()` for thread safety

**Proof**: Integration Test #6 verifies this

### **3. Strategy Pattern**
**Question**: "How do you implement multiple fine calculation methods?"

**Answer**:
- `FineCalculationStrategy` interface
- 3 implementations: Fixed, Progressive, Hourly
- Selected based on ticket's locked scheme
- Easy to add new strategies (Open-Closed Principle)

**Proof**: Used in all billing operations

### **4. Handicapped Pricing**
**Question**: "How is handicapped pricing implemented?"

**Answer**:
- `HandicappedVehicle.getParkingRate(spot)` override
- Returns 0.0 if `spot.getSpotType() == HANDICAPPED`
- Returns 2.0 for other spot types
- Polymorphism via Template Method pattern

**Proof**: Integration Test #5 verifies free parking

### **5. Ceiling Rounding**
**Question**: "How is parking duration calculated?"

**Answer**:
```java
long seconds = duration.getSeconds();
long hours = (seconds + 3599) / 3600;

// 1 second → 1 hour
// 1 hour exactly → 1 hour
// 1h 1s → 2 hours
```

**Proof**: `TimeUtil.calculateDurationHours()`

---

## 🐛 Troubleshooting

### **Problem**: GUI doesn't start
**Solution**:
```bash
# Check Java version
java -version  # Must be 11+

# Recompile
ant clean
ant compile

# Try console mode first
ant run
```

### **Problem**: "ClassNotFoundException: sqlite"
**Solution**:
```bash
# Verify SQLite JAR exists
ls -l lib/sqlite-jdbc-3.45.0.0.jar

# If missing, download it
wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar
mv sqlite-jdbc-3.45.0.0.jar lib/
```

### **Problem**: "Invalid plate number format"
**Solution**: Use format ABC1234 (3 uppercase letters + 4 digits)

### **Problem**: Database locked
**Solution**:
```bash
# Close all instances
killall java

# Delete database and restart
rm parking_lot.db
ant run-gui
```

---

## 📁 Project Structure

```
parking-lot-system/
├── src/
│   └── parkinglotmanagementsystem/
│       ├── Main.java
│       ├── model/              (17 files)
│       ├── dao/                (8 files)
│       ├── service/            (7 files)
│       ├── controller/         (4 files)
│       ├── ui/                 (5 files)
│       ├── observer/           (2 files)
│       ├── strategy/           (4 files)
│       ├── util/               (4 files)
│       └── test/               (1 file)
├── lib/
│   └── sqlite-jdbc-3.45.0.0.jar
├── build.xml
├── README.md
├── GUI_USER_GUIDE.md
├── PHASE1-2_SUMMARY.md
├── PHASE3_SUMMARY.md
├── PHASE6_SUMMARY.md
├── PHASE7_SUMMARY.md
└── PROJECT_STRUCTURE.txt
```

---

## 🎓 Academic Integrity

This project was developed as part of the CCP6224 Object-Oriented Analysis and Design course. All code is original work created for educational purposes.

**Evaluation Criteria** (100 points):
- Feature Fulfillment: 20 points
- UML Diagrams: 15 points
- Design Pattern Usage: 10 points
- Future-Proof Design: 15 points
- Interview Q&A: 40 points

---

## 📞 Support & Contact

For questions or issues:
1. Review documentation files (README, GUI_USER_GUIDE, PHASE summaries)
2. Run integration tests: `ant test`
3. Check console output for error messages
4. Contact course instructor during office hours

---

## 📝 License

This project is submitted as academic coursework for CCP6224. All rights reserved.

---

**Parking Lot Management System v1.0**  
*Comprehensive parking management with real-time updates*

**Status**: ✅ Complete and Tested  
**Test Results**: 10/10 Integration Tests Passing  
**Submission Ready**: Yes
