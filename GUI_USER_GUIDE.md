# GUI User Guide - Parking Lot Management System

## 🚀 Quick Start

### Prerequisites
- Java JDK 11 or higher
- Apache Ant
- SQLite JDBC driver (in lib/ folder)

### Launch GUI

**Option 1: Using Ant (Recommended)**
```bash
ant run-gui
```

**Option 2: Direct Java**
```bash
# First compile
ant compile

# Then run
java -cp build:lib/sqlite-jdbc-3.45.0.0.jar parkinglotmanagementsystem.Main --gui
```

**Option 3: Interactive Mode**
```bash
java -cp build:lib/sqlite-jdbc-3.45.0.0.jar parkinglotmanagementsystem.Main
```
Then select "Launch GUI" from the dialog.

---

## 📖 Using the Application

### Tab 1: Vehicle Entry

**Purpose**: Park vehicles in available spots

**Steps**:
1. Enter plate number (Format: ABC1234)
2. Select vehicle type (MOTORCYCLE, CAR, SUV, HANDICAPPED)
3. Click **"Search Available Spots"**
4. Select a spot from the table
5. Click **"Park Vehicle"**

**Result**: Ticket generated with entry time and fine scheme

**Tips**:
- Plate must be 3 letters + 4 digits
- Only compatible spots are shown
- Motorcycle → COMPACT only
- Car → COMPACT or REGULAR
- SUV → REGULAR only
- Handicapped → ANY spot

---

### Tab 2: Vehicle Exit

**Purpose**: Calculate bill and process payment

**Steps**:
1. Enter plate number
2. Click **"Calculate Bill"**
3. Review the bill (parking fee + fines if any)
4. Select payment method (Cash or Card)
5. Click **"Process Payment & Exit"**

**Bill Includes**:
- Parking duration (ceiling rounded to hours)
- Parking fee (rate × hours)
- New fines (overstay, etc.)
- Unpaid fines from previous visits
- Total due

**Receipt Provided**:
- Payment ID
- Breakdown of charges
- Payment method
- Timestamp

**Tips**:
- Duration is rounded UP to nearest hour
- 1h 1min = 2 hours charged
- Handicapped vehicles in HANDICAPPED spots = FREE parking
- Unpaid fines accumulate across visits

---

### Tab 3: Admin Panel

**Purpose**: System administration and monitoring

**Features**:

1. **Fine Scheme Management**
   - View current scheme
   - Change to FIXED, PROGRESSIVE, or HOURLY
   - Affects FUTURE entries only
   - Existing parked vehicles retain their scheme

2. **Real-Time Statistics** (Auto-updates via Observer pattern)
   - Occupancy: X / 200 spots (X.X%)
   - Revenue: RM XXX.XX (X transactions)
   - Unpaid Fines: X fines (RM XXX.XX)

3. **Currently Parked Vehicles Table**
   - All active tickets
   - Plate, Spot, Entry Time

4. **Unpaid Fines Table**
   - All outstanding fines
   - Plate, Type, Amount

**Auto-Refresh Events**:
- ✓ When a payment is processed
- ✓ When a fine is generated
- ✓ When a fine is paid

**Tips**:
- Statistics update automatically - no manual refresh needed
- Fine scheme change shows confirmation dialog
- Click "Refresh" to manually update data

---

### Tab 4: Reports

**Purpose**: Generate and view comprehensive reports

**Available Reports**:
1. **System Summary** - Complete overview
2. **Occupancy Report** - Floor-by-floor occupancy
3. **Revenue Report** - Parking + Fine revenue
4. **Fine Report** - Outstanding fines details
5. **Currently Parked Vehicles** - Active tickets
6. **Reservations Report** - Active reservations

**Features**:
- Select report type
- Click "Generate Report"
- View in scrollable text area
- Print report (File → Print)
- Auto-refresh when data changes

**Auto-Refresh Events**:
- ✓ When vehicles enter/exit
- ✓ When payments are processed
- ✓ When fines are generated/paid

**Tips**:
- Reports use monospaced font for alignment
- Click "Print Report" to send to printer
- Reports regenerate automatically when relevant data changes

---

## 🎯 Common Workflows

### Workflow 1: Park a Car
```
Entry Tab → Enter "ABC1234" → Select "CAR" → 
Search Spots → Select spot → Park Vehicle → Success!
```

### Workflow 2: Vehicle Exit with Payment
```
Exit Tab → Enter "ABC1234" → Calculate Bill → 
Review bill → Select "Cash" → Process Payment → 
Receipt displayed → Done!
```

### Workflow 3: Change Fine Scheme
```
Admin Tab → Fine Scheme section → 
Select "PROGRESSIVE" → Apply Scheme → 
Confirm → Scheme changed!
```

### Workflow 4: Generate Revenue Report
```
Reports Tab → Select "Revenue Report" → 
Generate Report → View in text area → 
Optionally print
```

---

## ⚠️ Important Notes

### Fine Scheme Behavior
When you change the fine scheme:
- ✓ Applies to NEW vehicle entries
- ✗ Does NOT affect currently parked vehicles
- Existing vehicles keep their entry-time scheme

**Example**:
```
10:00 AM - Scheme: FIXED
10:30 AM - Car ABC1234 enters (gets FIXED scheme)
11:00 AM - Admin changes to PROGRESSIVE
11:30 AM - Car XYZ9876 enters (gets PROGRESSIVE scheme)
02:00 PM - ABC1234 exits → uses FIXED (from ticket)
02:30 PM - XYZ9876 exits → uses PROGRESSIVE (from ticket)
```

### Handicapped Pricing
- Handicapped vehicle + HANDICAPPED spot = **FREE**
- Handicapped vehicle + Other spots = **RM 2/hr**
- Handicapped vehicle + RESERVED spot (no reservation) = **Entry denied**

### Duration Calculation
- Always rounds UP to nearest hour
- 0 min 1 sec = 1 hour
- 1 hour 0 sec = 1 hour  
- 1 hour 1 sec = 2 hours
- 2 hours 30 min = 3 hours

### Reserved Spots
- Require a reservation
- Admin can create reservations in Admin Panel
- Vehicles without reservation are denied entry

---

## 🐛 Troubleshooting

### Problem: "Invalid plate number format"
**Solution**: Use format ABC1234 (3 uppercase letters + 4 digits)

### Problem: "No available spots found"
**Solution**: 
- Check if parking lot is full
- Try different vehicle type
- Check occupancy in Admin panel

### Problem: "No active parking session found"
**Solution**: 
- Vehicle may already have exited
- Check plate number is correct
- Check if vehicle is actually parked (Admin panel)

### Problem: GUI doesn't start
**Solution**:
```bash
# Check Java version
java -version  # Should be 11 or higher

# Check compilation
ant compile

# Try console mode first
ant run
```

### Problem: Observer not updating
**Solution**:
- This should work automatically
- If not, click "Refresh" manually
- Check console for errors

---

## 💡 Tips & Tricks

1. **Use Tab Key**: Navigate between fields quickly
2. **Double-Click Table Rows**: Works in some contexts
3. **Ctrl+R**: Refresh all panels (via menu)
4. **Print Reports**: Use File → Print or Print button
5. **Check Admin Panel**: For real-time system status
6. **Monitor Console**: Detailed logs appear in console

---

## 📞 Support

For issues or questions:
1. Check console output for error messages
2. Review PHASE6_SUMMARY.md for technical details
3. Check README.md for setup instructions
4. Contact your course instructor

---

**Enjoy using the Parking Lot Management System!** 🚗🅿️
