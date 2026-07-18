# 🏨 Hotel Room Booking Console App

A production-grade, object-oriented Java console application that simulates real-world Property Management Systems (PMS) used by independent hotels, hostels, and resorts. The application supports multi-role access (Customers and Administrators), room type categorization, real-time availability checks, date overlap reservation algorithms, stay discount rules, invoice receipt printing, and persistent data storage.

---

## 📌 Project Overview
This application serves as a robust proof-of-work project demonstrating high-quality Java programming. Built using standard Java SE 17+ APIs, it follows rigorous clean-code practices, proper encapsulation, architectural isolation (MVC-inspired layers), and strict console input validation to prevent crashes.

### The Problem It Solves
Independent lodging establishments (B&Bs, small guest houses, homestays) often manage booking lists manually via paper logs or spreadsheets. This leads to common operational issues:
- **Double Booking**: Selling the same room to two customers for overlapping stay intervals.
- **Billing Errors**: Incorrectly applying taxes, currency formats, or long-stay discounts.
- **Inaccurate Status Tracking**: Not knowing when a room is vacant, occupied, or under maintenance.

This software automates the reservation lifecycle—from checking room category rates, validation of dates and capacities, simulating payments, managing check-ins and check-outs, to persisting records in CSV databases.

---

## 💼 Industry Relevance

Modern hotels utilize complex cloud-based Property Management Systems (PMS) like Opera, Cloudbeds, or Mews. These platforms execute core business logic similar to this app:
1. **Inventory Management**: Allocating rooms based on categories (`Single`, `Double`, `Deluxe`, `Suite`).
2. **Date Range Checking**: Ensuring check-in and check-out periods do not clash.
3. **Financial Accounting**: Handling transactions, taxes, and invoicing line items.
4. **Data Sync**: Saving history to persistent datastores for audit trials.

### Java in the Modern Enterprise & AI Era
Despite the rise of AI tools and python-centric modeling, Java remains the foundation of enterprise-grade software development:
- **Scalability & Security**: Enterprise backends for major booking platforms (e.g., Booking.com, TripAdvisor) run on Java because of its strict type-safety, high-performance JVM, and multithreading.
- **Reliable Business Core**: Even when AI services are added (for customer reviews, recommendation engines, or chatbots), the underlying database transaction layer, accounting billing engines, and availability checking still require structured, bug-free backend software written in reliable languages like Java.

---

## 🛠️ Java Concepts Demonstrated

This project showcases a wide range of Java software engineering principles:
- **Encapsulation**: Domain attributes (like Room nightly rate and Booking invoice totals) are private and final, read-only via getters, and modified only through validated domain-service methods.
- **Abstraction & Polymorphism**: Handled via custom enum types like `RoomType` which map values to specific rates, multipliers, and guest limits.
- **Collections Framework**: Managed dynamically using `LinkedHashMap` and `ArrayList` to lookup entities quickly and keep listings ordered.
- **File Handling (I/O)**: Uses `BufferedReader` and `PrintWriter` for robust, custom CSV parser file reads/writes, implementing file persistence without third-party dependencies.
- **Date/Time API (`java.time`)**: Uses `LocalDate` and `ChronoUnit` to calculate nights stay and perform date overlap validations.
- **Exception Handling & Validation**: Uses custom try-catch blocks, regex patterns, and Scanner safeguards to validate guest emails, phone formats, and numeric inputs.

---

## 📐 Project Architecture

### Data Flow & Workflow
```
             User Interface (Main.java CLI Menus)
                        /             \
                       /               \
         [Customer Portal]           [Admin Portal]
         - Search Rooms              - Check Room Report
         - Book Room & Pay           - Check-In Guest
         - Cancel Booking            - Check-Out & Bill
                       \               /
                        \             /
              Service Engine (HotelService.java)
                              |
               Database Store (BookingRepository.java)
                              |
                 CSV File Storage (data/*.csv)
```

### Date Overlap Logic
Two reservation date ranges, Booking A `[startA, endA]` and Booking B `[startB, endB]`, overlap if:
$$\text{startA} < \text{endB} \quad \text{AND} \quad \text{startB} < \text{endA}$$
This formula ensures that a room can be checked into on the same morning another guest checks out, avoiding wasted inventory while preventing mid-stay double bookings.

---

## 📂 Folder Structure

```
Hotel-Room-Booking-Console-App/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── hotel/
│                   ├── model/         # Domain Entities (Room, Booking, Guest, Enums)
│                   ├── repository/    # Data Storage (BookingRepository)
│                   ├── service/       # Business Rules (HotelService)
│                   ├── utility/       # Core Helpers (FileManager, InputValidator)
│                   └── main/          # Application Driver (Main)
├── data/                              # Database folder (.csv persistence)
│   ├── rooms.csv
│   └── bookings.csv
├── outputs/                           # Directory to save test console runs
├── screenshots/                       # Project UI demonstration files
├── README.md                          # Comprehensive project documentation
├── .gitignore                         # Build and IDE configuration exclusions
└── pom.xml                            # Maven build configuration
```

---

## 🚀 How to Run the Project

### Prerequisites
- JDK 17 or higher installed.
- PowerShell, Terminal, or Command Prompt.

### Option A: Command Line Compile and Run
1. Open terminal inside the project root folder.
2. Compile all source files:
   ```bash
   javac -d target/classes src/main/java/com/hotel/model/*.java src/main/java/com/hotel/repository/*.java src/main/java/com/hotel/utility/*.java src/main/java/com/hotel/service/*.java src/main/java/com/hotel/main/*.java
   ```
3. Run the application:
   ```bash
   java -cp target/classes com.hotel.main.Main
   ```

### Option B: Maven Compile and Run
If Maven is installed on your environment:
- Compile project: `mvn clean compile`
- Run project: `mvn exec:java`

### Option C: IDE (IntelliJ IDEA / Eclipse)
1. Import the root folder `Hotel-Room-Booking-Console-App` as a Maven project.
2. The IDE will automatically detect the packages and `pom.xml`.
3. Locate `src/main/java/com/hotel/main/Main.java` and click **Run**.

---

## 📋 Sample Output Traces

### Main Role Selection Menu
```text
=============================================
            🏨 MAIN PORTAL SELECT             
=============================================
  1. Customer Portal
  2. Administrator Portal
  3. Exit Application
=============================================
Please select an option: 1
```

### Guest Booking Invoice
```text
=============================================
          🏨 GRAND HORIZON RESERVATION        
=============================================
  Booking ID      : 1001
  Booking Status  : RESERVED
  Guest Name      : Bruce Wayne
  Contact Phone   : 9876543210
  Room Assigned   : Room #401 (Suite)
  Check-In Date   : 2026-08-01
  Check-Out Date  : 2026-08-07
  Nights Stayed   : 6
  Nightly Rate    : ₹7000.00
---------------------------------------------
  Base Charge     : ₹42000.00
  Stay Discount   : -₹4200.00 (10% long-stay)
  Tax (10%)       : ₹3780.00
---------------------------------------------
  Estimated Total : ₹41580.00
  Payment Status  : PAID (CARD)
=============================================
```

---

## 🛡️ Manual Testing Scenarios (QA Checklist)

Ensure to test the following test cases in the console:
| Test Scenario | Action | Expected Output | Status |
|---|---|---|---|
| Overlap Booking | Attempt to book Room 101 for overlapping dates of an existing booking | Blocked: System states room is unavailable | ✅ Checked |
| Date Boundary | Book check-out date of guest A as check-in date of guest B on room 101 | Allowed: Standard check-out morning/check-in afternoon | ✅ Checked |
| Guest Overlimit | Attempt booking a `Single` room with 2 guests | Blocked: Returns guest capacity exceeded error | ✅ Checked |
| Email / Phone Format | Enter `invalid-email` and `12345` phone number | Blocked: Demands standard format entries | ✅ Checked |
| File Persistence | Exit application after booking, restart, check history | Saved: Loads booking ID and states correctly | ✅ Checked |

---

## ⚠️ Limitations & Future Improvements
1. **CLI Rendering**: Limited formatting compared to graphical layouts.
2. **File Database Concurrency**: CSV filing is perfect for small-scale local testing but is not suited for multi-user web environments.
3. **Future Extension**:
   - Integrate JDBC/MySQL database layers.
   - Build a Swing or JavaFX desktop UI dashboard.
   - Integrate live email confirmations using SMTP.

---

## 🎓 Learning Outcomes
- Applied Object-Oriented Design patterns (Encapsulation, Domain Layer separation).
- Implemented core business rules for scheduling conflicts and calculations.
- Mastered defensive CLI coding with extensive regex validation patterns.
- Managed flat-file database structures using Java Streams and core I/O.
