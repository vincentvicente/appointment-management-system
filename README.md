# Appointment Management System

A modern appointment management system built with Java and JavaFX, offering both GUI and CLI interfaces.

![Main Interface](screenshots/main-interface.png)

## Features

- ✅ **User Management** - Add, delete, and list users with validation
- ✅ **Appointment Scheduling** - Create, modify, and cancel appointments
- ✅ **Conflict Detection** - Automatic time overlap checking
- ✅ **Search & Filter** - Keyword search and date filtering
- ✅ **Data Persistence** - JSON-based storage with auto-save
- ✅ **CSV Export** - Export data for external use
- ✅ **Real-time Statistics** - Live system statistics
- 🎨 **Modern JavaFX GUI** - Professional styling with responsive design
- 📱 **Dual Interface** - Both GUI and command-line interfaces
- 🔒 **Data Validation** - Comprehensive input validation and error handling
- 📊 **Statistics Dashboard** - Real-time user and appointment statistics
- 💾 **Auto-backup** - Automatic data backup with timestamps

## Quick Start

### Prerequisites
- Java 11 or higher
- Maven 3.6+

### Build and Run

```bash
# Clone and navigate to project
git clone <repository-url>
cd Appointment-system

# Build the project
mvn clean install

# Run GUI version
mvn javafx:run
```

### Alternative: CLI Version

```bash
mvn exec:java -Dexec.mainClass="com.appointment.system.AppointmentManagementSystem"
```

### Create Executable JAR

```bash
mvn clean package
java -jar target/appointment-system.jar
```

## Screenshots

### User Management
![User Management](screenshots/user-management.png)
*Add, delete, and manage users with intuitive interface*

### Appointment Scheduling
![Appointment Scheduling](screenshots/appointment-scheduling.png)
*Create and manage appointments with conflict detection*

### Search & Filter
![Search & Filter](screenshots/search-filter.png)
*Powerful search and filtering capabilities*

## Usage

### GUI Interface

**User Management:**
1. Enter username in the text field → Click "Add User"
2. Select user from the list to view their appointments
3. Click "Delete Selected User" to remove a user
4. View real-time user statistics

**Schedule Appointment:**
1. Select a user from the user list
2. Choose appointment date (date picker)
3. Enter start and end times (24-hour format)
4. Add appointment purpose and category
5. Click "Schedule Appointment"
6. System automatically checks for conflicts

**Manage Appointments:**
- **Search**: Use keyword search to find specific appointments
- **Filter**: Filter by date range or upcoming appointments
- **View**: See all appointments in a sortable table
- **Cancel**: Select and cancel appointments
- **Reschedule**: Modify existing appointments

**Data Management:**
- **Auto-save**: Data automatically saves on every operation
- **Manual save**: File → Save Data (if needed)
- **Export**: File → Export to CSV for external use
- **Backup**: Automatic backup with timestamps

### CLI Interface

```
[a] Add new user
[d] Delete user
[l] List users
[s] Schedule appointment
[c] Cancel appointment
[r] Reschedule appointment
[v] View all appointments
[u] View upcoming appointments
[f] Check appointment
[p] Get appointment purpose
[k] Search appointments
[t] Display statistics
[e] Export data
[x] Exit
```

## Configuration

### Formats
- **Date**: yyyy-MM-dd (e.g., 2025-10-03)
- **Time**: HH:mm (e.g., 14:30)

### Categories
- General, Work, Personal, Medical, Meeting, Other

### Data Storage
- File: `appointments_data.json`
- Auto-backup with timestamps

## Validation Rules

- Username: Alphanumeric, dots, underscores only
- Appointment date: Cannot be in the past
- Time range: End time must be after start time
- No overlapping appointments for same user

## Customization

**Modify Styles:**
Edit `src/main/resources/css/style.css`

**Add Features:**
- Models: `model/` package
- Business logic: `service/` package
- GUI: `gui/` package

## Development

```bash
# Run tests
mvn test

# Generate docs
mvn javadoc:javadoc
```

## Troubleshooting

**JavaFX not found:**
- Ensure Java 11+ is installed
- Maven will auto-download JavaFX

**Data not saving:**
- Check file permissions
- Verify JSON file not corrupted

**GUI not displaying:**
- Update JavaFX to latest version
- Check CSS file path

## Technology Stack

- **Java 11+** - Core programming language
- **JavaFX** - Modern GUI framework
- **Maven** - Build automation and dependency management
- **JUnit 5** - Unit testing framework
- **JSON** - Data persistence format
- **CSV** - Data export format

## Architecture

```
src/main/java/com/appointment/system/
├── model/           # Data models (User, Appointment, AppointmentDiary)
├── service/         # Business logic (AppointmentService)
├── gui/            # GUI controllers and views
├── util/           # Utility classes (DateTimeValidator, FileManager)
└── exception/      # Custom exceptions
```

## Testing

The project includes comprehensive unit tests covering all major functionality:

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AppointmentServiceTest

# Generate test report
mvn surefire-report:report
```

**Test Coverage:**
- ✅ User management operations
- ✅ Appointment scheduling and conflict detection
- ✅ Data persistence and file operations
- ✅ Date/time validation utilities
- ✅ Business logic validation

---

