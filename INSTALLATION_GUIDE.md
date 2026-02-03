# Installation & Setup Guide

## 📋 System Requirements

### **Minimum Requirements**
- **Operating System**: Windows 10/11, macOS 10.14+, or Linux (Ubuntu 20.04+)
- **Java**: JDK 11 or higher
- **Memory**: 512 MB RAM
- **Disk Space**: 100 MB free space
- **Display**: 1024×768 resolution minimum

### **Recommended**
- **Java**: JDK 17 or higher
- **Memory**: 1 GB RAM
- **Disk Space**: 500 MB free space
- **Display**: 1920×1080 resolution

---

## 🔧 Installation Steps

### **Step 1: Install Java**

**Check if Java is installed**:
```bash
java -version
```

If Java is not installed or version is below 11:

**Windows**:
1. Download JDK from https://adoptium.net/
2. Run the installer
3. Add Java to PATH:
   - System Properties → Environment Variables
   - Add `C:\Program Files\Eclipse Adoptium\jdk-17\bin` to PATH

**macOS**:
```bash
brew install openjdk@17
```

**Linux (Ubuntu/Debian)**:
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

**Verify installation**:
```bash
java -version
javac -version
```

### **Step 2: Install Apache Ant** (Optional but Recommended)

**Check if Ant is installed**:
```bash
ant -version
```

**Windows**:
1. Download from https://ant.apache.org/bindownload.cgi
2. Extract to `C:\ant`
3. Add to PATH: `C:\ant\bin`

**macOS**:
```bash
brew install ant
```

**Linux**:
```bash
sudo apt install ant
```

**Verify**:
```bash
ant -version
```

### **Step 3: Extract Project**

```bash
# Extract the ZIP file
unzip parking-lot-system.zip

# Navigate to project directory
cd parking-lot-system
```

### **Step 4: Download SQLite JDBC Driver**

The SQLite JDBC driver should be included in `lib/sqlite-jdbc-3.45.0.0.jar`.

If missing, download it:

**Using wget**:
```bash
wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar -O lib/sqlite-jdbc-3.45.0.0.jar
```

**Using curl**:
```bash
curl -o lib/sqlite-jdbc-3.45.0.0.jar https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar
```

**Manual download**:
1. Visit https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/
2. Download `sqlite-jdbc-3.45.0.0.jar`
3. Place in `lib/` folder

### **Step 5: Compile the Project**

**Using Ant** (Recommended):
```bash
ant compile
```

**Manual Compilation** (if Ant not available):
```bash
# Create build directory
mkdir -p build

# Compile all Java files
javac -d build -cp "lib/*" $(find src -name "*.java")
```

**Verify compilation**:
```bash
# Check build directory
ls -la build/parkinglotmanagementsystem/
```

You should see `.class` files.

### **Step 6: Run the Application**

**Using Ant**:
```bash
# Launch GUI
ant run-gui

# Or run console tests
ant run

# Or run integration tests
ant test
```

**Manual Execution**:

**Windows**:
```cmd
java -cp "build;lib\*" parkinglotmanagementsystem.Main --gui
```

**macOS/Linux**:
```bash
java -cp "build:lib/*" parkinglotmanagementsystem.Main --gui
```

---

## 🎯 Verification

### **Test the Installation**

1. **Run Integration Tests**:
   ```bash
   ant test
   ```
   
   Expected output:
   ```
   Total Tests: 10
   Passed: 10
   Failed: 0
   Success Rate: 100.0%
   ✓ ALL INTEGRATION TESTS PASSED!
   ```

2. **Launch GUI**:
   ```bash
   ant run-gui
   ```
   
   Expected: Main window appears with 4 tabs

3. **Quick Functionality Test**:
   - Go to Entry tab
   - Enter plate: `TEST001`
   - Select vehicle type: `CAR`
   - Click "Search Available Spots"
   - Select a spot
   - Click "Park Vehicle"
   - Should see success message with ticket ID

---

## 🐛 Common Installation Issues

### **Issue 1: "java: command not found"**

**Cause**: Java not in PATH

**Solution**:
```bash
# Find Java installation
which java  # macOS/Linux
where java  # Windows

# Add to PATH (example for bash)
echo 'export PATH=$PATH:/path/to/java/bin' >> ~/.bashrc
source ~/.bashrc
```

### **Issue 2: "ClassNotFoundException: org.sqlite.JDBC"**

**Cause**: SQLite JAR not found

**Solution**:
```bash
# Verify JAR exists
ls -l lib/sqlite-jdbc-3.45.0.0.jar

# If missing, download again
curl -o lib/sqlite-jdbc-3.45.0.0.jar https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar
```

### **Issue 3: "BUILD FAILED" with Ant**

**Cause**: Ant configuration issue

**Solution**:
```bash
# Clean and rebuild
ant clean
ant compile

# Or try manual compilation
mkdir -p build
javac -d build -cp "lib/*" $(find src -name "*.java")
```

### **Issue 4: GUI doesn't appear**

**Cause**: Display/graphics issue

**Solution**:
```bash
# Try console mode first
ant run

# Check Java version
java -version  # Must be 11+

# On Linux, may need X11
export DISPLAY=:0
```

### **Issue 5: "Permission denied" on macOS**

**Cause**: Security restrictions

**Solution**:
```bash
# Allow Java in Security & Privacy settings
# Or run with:
sudo spctl --master-disable

# After running, re-enable:
sudo spctl --master-enable
```

### **Issue 6: Database locked**

**Cause**: Multiple instances running

**Solution**:
```bash
# Kill all Java processes
killall java  # macOS/Linux
taskkill /F /IM java.exe  # Windows

# Delete database file
rm parking_lot.db

# Restart
ant run-gui
```

---

## 📁 Directory Structure After Installation

```
parking-lot-system/
├── src/                    # Source code
├── lib/                    # Libraries
│   └── sqlite-jdbc-3.45.0.0.jar
├── build/                  # Compiled classes (created after compilation)
│   └── parkinglotmanagementsystem/
├── dist/                   # JAR file (created with 'ant jar')
├── parking_lot.db          # Database (created on first run)
├── build.xml               # Ant build file
├── FINAL_README.md         # Main documentation
├── GUI_USER_GUIDE.md       # User manual
└── PHASE*_SUMMARY.md       # Technical documentation
```

---

## 🚀 Build Targets

### **Available Ant Targets**

```bash
# Clean build artifacts
ant clean

# Initialize directories
ant init

# Compile source code
ant compile

# Run in console mode
ant run

# Run in GUI mode
ant run-gui

# Run integration tests
ant test

# Create JAR file
ant jar

# Clean and build JAR
ant clean-build
```

### **Create Executable JAR**

```bash
ant jar
```

This creates `dist/parking-lot-system.jar`.

**Run the JAR**:
```bash
java -jar dist/parking-lot-system.jar --gui
```

---

## 🔄 Updating the System

### **Pull Latest Changes** (if using version control)

```bash
git pull origin main
ant clean
ant compile
```

### **Reset Database**

```bash
# Backup current database (optional)
cp parking_lot.db parking_lot_backup.db

# Delete database
rm parking_lot.db

# Restart application (creates fresh database)
ant run-gui
```

---

## 💾 Data Backup

### **Backup Database**

```bash
# Create backup
cp parking_lot.db backups/parking_lot_$(date +%Y%m%d).db

# Restore from backup
cp backups/parking_lot_20260201.db parking_lot.db
```

### **Export Reports**

Use the Reports tab in GUI:
1. Select report type
2. Click "Generate Report"
3. Click "Print Report"
4. Save as PDF using print dialog

---

## 🧪 Running Tests

### **Integration Tests**

```bash
ant test
```

### **Manual Testing Checklist**

- [ ] Application starts without errors
- [ ] Can park a vehicle
- [ ] Can calculate bill
- [ ] Can process payment
- [ ] Can generate all 6 reports
- [ ] Can change fine scheme
- [ ] Admin panel shows statistics
- [ ] Observer pattern updates work

---

## 🎓 For Developers

### **Setting up IDE** (IntelliJ IDEA)

1. File → Open → Select `parking-lot-system` folder
2. Project Structure → SDKs → Add JDK 11+
3. Project Structure → Libraries → Add `lib/sqlite-jdbc-3.45.0.0.jar`
4. Mark `src` as Sources Root
5. Run → Edit Configurations → Add Application
   - Main class: `parkinglotmanagementsystem.Main`
   - Program arguments: `--gui`
   - VM options: (none needed)

### **Setting up IDE** (Eclipse)

1. File → Import → Existing Projects
2. Select `parking-lot-system`
3. Right-click project → Build Path → Add JARs → Select `lib/sqlite-jdbc-3.45.0.0.jar`
4. Run → Run Configurations → Java Application
   - Main class: `parkinglotmanagementsystem.Main`
   - Arguments: `--gui`

---

## 📞 Support

If you encounter issues not covered here:

1. Check `FINAL_README.md` for troubleshooting
2. Review console output for error messages
3. Run integration tests: `ant test`
4. Check GitHub issues (if applicable)
5. Contact course instructor

---

## ✅ Installation Complete!

You're ready to use the Parking Lot Management System.

**Quick Start**:
```bash
ant run-gui
```

**Enjoy!** 🚗🅿️
