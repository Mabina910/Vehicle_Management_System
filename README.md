## Project Overview
A full-featured Vehicle Management System covering all topics from the Advanced Java syllabus including Swing GUI, JDBC, Socket Programming, Multithreading, File Handling, Servlets, JSP, and RMI.

---

## Project Structure

```
VehicleManagementSystem/
├── src/
│   └── com/vms/
│       ├── Main.java                    ← Entry point
│       ├── model/
│       │   ├── User.java
│       │   ├── Vehicle.java
│       │   └── Booking.java
│       ├── db/
│       │   └── DatabaseConnection.java  ← JDBC Singleton
│       ├── auth/
│       │   ├── AuthDAO.java
│       │   ├── LoginFrame.java          ← Swing Login GUI
│       │   └── SignupFrame.java         ← Swing Signup GUI
│       ├── admin/
│       │   ├── AdminDAO.java
│       │   └── AdminDashboard.java      ← Admin Swing Panel
│       ├── driver/
│       │   ├── DriverDAO.java
│       │   └── DriverPanel.java         ← Driver Swing Panel
│       ├── passenger/
│       │   ├── PassengerDAO.java
│       │   └── PassengerPanel.java      ← Passenger Swing Panel
│       ├── socket/
│       │   ├── BookingServer.java       ← TCP Socket Server
│       │   └── BookingClient.java       ← TCP Socket Client
│       ├── rmi/
│       │   ├── VehicleService.java      ← RMI Interface
│       │   ├── VehicleServiceImpl.java  ← RMI Implementation
│       │   ├── RMIServer.java           ← RMI Server
│       │   └── RMIClient.java           ← RMI Client Demo
│       ├── util/
│       │   ├── Validator.java           ← Input Validation
│       │   ├── EmailService.java        ← JavaMail API
│       │   └── SessionManager.java      ← Session State
│       └── web/
│           └── servlet/
│               ├── LoginServlet.java
│               ├── VehicleServlet.java
│               ├── BookingServlet.java
│               └── LogoutServlet.java
├── web/
│   ├── WEB-INF/
│   │   └── web.xml
│   └── jsp/
│       ├── login.jsp
│       ├── vehicleList.jsp
│       └── booking.jsp
├── database.sql                         ← Run this first!
├── lib/                                 ← Put JARs here
│   ├── mysql-connector-j-8.x.x.jar
│   └── javax.mail.jar
├── logs/                                ← Auto-created
└── uploads/licenses/                    ← Auto-created
```

Edit `src/com/vms/util/EmailService.java`:
```java
private static final String FROM_EMAIL = "your_gmail@gmail.com";
private static final String FROM_PASSWORD = "your_app_password";
// Use Gmail App Password (not your real password!)
// Go to: Google Account → Security → App Passwords
```

**Password requirements**: 8+ chars, 1 uppercase, 1 lowercase, 1 digit, 1 special char

---
### Step 5: Compile & Run (Desktop App)
javac -cp ".;lib\*" -d out src\com\vms\model\*.java src\com\vms\db\*.java src\com\vms\util\*.java src\com\vms\auth\*.java src\com\vms\admin\*.java src\com\vms\driver\*.java src\com\vms\passenger\*.java src\com\vms\socket\*.java src\com\vms\rmi\*.java src\com\vms\web\servlet\*.java src\com\vms\Main.java && java -cp ".;out;lib\*" com.vms.Main




📦 Booking Types:
│
├── 1. 🚌 Public Transport
│       - Select seat number
│       - Fixed price per km per seat
│       - Like bus: 275km × Rs.8 × seats = Rs.2000
│
├── 2. 🚗 Reserve (Point to Point)
│       - Private vehicle
│       - Just pickup → dropoff
│       - Price = distance × price_per_km
│
└── 3. 🏛️ Full Day Charter
│       - Pick up + wait + return
│       - Includes driver waiting time
│       - Price = (distance × rate) + (hours × hourly_rate)
│       - Example: Go Pashupatinath, wait 6hrs, return
│       - Car: 50km×100 + 6hrs×500 = Rs.8,000

## Syllabus Coverage

| Unit | Topic                        | Implementation                                    |
|------|------------------------------|---------------------------------------------------|
| 1.2  | OOP (Class, Interface, etc.) | Model classes, DAO pattern, interfaces            |
| 1.3  | Exception Handling           | try-catch in all DAO methods                      |
| 1.4  | Multithreading               | Socket server thread pool, background services    |
| 1.5  | File Handling                | License upload, system logs                       |
| 2    | Swing GUI                    | LoginFrame, AdminDashboard, DriverPanel, etc.     |
| 2.2  | Layout Management            | BorderLayout, GridLayout, BoxLayout, FlowLayout   |
| 2.3  | GUI Controls                 | JTable, JComboBox, JSpinner, JTextField, etc.     |
| 2.4  | Menus                        | JMenuBar in AdminDashboard                        |
| 2.5  | Dialogs                      | JOptionPane, JDialog, JFileChooser                |
| 3    | Event Handling               | ActionListener, KeyListener, MouseAdapter         |
| 4.1  | JDBC Architecture            | DatabaseConnection singleton                      |
| 4.2  | DDL/DML, PreparedStatements  | All DAO classes                                   |
| 4.2  | Transactions                 | beginTransaction/commit/rollback in DAOs          |
| 5.2  | TCP Socket Programming       | BookingServer + BookingClient                     |
| 5.3  | Java Mail API                | EmailService (confirmation, approval emails)      |
| 7.1  | Servlets                     | LoginServlet, VehicleServlet, BookingServlet      |
| 7.2  | JSP                          | login.jsp, vehicleList.jsp, booking.jsp           |
| 8.1  | RMI                          | VehicleService, VehicleServiceImpl, RMI Server    |

---

## Features Implemented

### Authentication
- Login + Signup with role selection
- Input validation (email, phone, strong password)
- Session management (Swing + Web)
- Password strength indicator

### Admin
- Dashboard with live statistics
- Vehicle CRUD (Add/Edit/Delete/Maintenance)
- Driver verification (Approve/Reject with email notification)
- Booking monitoring and driver assignment
- Menu bar with keyboard shortcuts
- Email sent to passenger after booking conformination

### Driver
- Real-time booking notifications via TCP Socket
- Accept/Reject ride requests
- Start/Complete trip tracking
- Earnings and trip count display
- Online/Offline connection status

### Passenger
- Browse & filter available vehicles
- Book vehicle with fare calculator
- Cancel pending bookings
- Booking history with status tracking
- Email confirmation on booking

###  Web Module
- Login/Logout with session handling
- Vehicle list with filter
- Booking form with fare preview
- JSP with Scriptlets, Expressions, Declarations

### Socket Server
- TCP server handling multiple drivers concurrently
- Thread pool for scalability
- Driver registration and real-time messaging

### RMI
- Remote `bookVehicle()` method
- `getAvailableVehicles()`, `isVehicleAvailable()`, `getBookingStatus()`, `cancelBooking()`

---

## Notes for Submission
- All 8 units of the syllabus are covered
- Code is commented with which unit each feature covers
- Transactions prevent data corruption
- Multithreading used for Socket server and background email sending
- File handling used for license upload and system logging


javac -cp ".;lib\*" -d out src\com\vms\model\*.java src\com\vms\db\*.java src\com\vms\util\*.java src\com\vms\auth\*.java src\com\vms\admin\*.java src\com\vms\driver\*.java src\com\vms\passenger\*.java src\com\vms\socket\*.java src\com\vms\rmi\*.java src\com\vms\web\servlet\*.java src\com\vms\Main.java && java -cp ".;out;lib\*" com.vms.Main



admin : admin@gmail.com
password:Admin@123
app password: oaso wsag ycji hvse
  passenger: mabinathapa73@gmail.com
  password: Helloitsme@123

  driver:ramkumar@gmail.com
  password:Ramkumar@12345





