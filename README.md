# LuxeStay Hotel Management System

LuxeStay is a desktop-based Hotel Management System built using **Java**, **JavaFX**, and **Maven**.  
It provides a complete interface for managing hotel rooms, guests, bookings, room service, billing, and invoice generation through a modern graphical user interface.

This project was developed as part of the **Object-Oriented Software Development Lab (OSDL)** and demonstrates the practical implementation of core Java concepts along with a clean MVC-based architecture.

---

## Features

- Dashboard with hotel overview and statistics
- Room management system
- Guest registration and guest search
- Booking management with check-in and checkout
- Booking cancellation support
- Room service ordering system
- Automatic bill calculation
- Invoice generation
- PDF invoice download
- Email invoice support
- JSON-based local data storage
- Binary invoice backup using Java Serialization
- Responsive JavaFX GUI
- MVC-based project structure

---

## Tech Stack

| Technology | Usage |
|---|---|
| Java 17 | Core programming language |
| JavaFX | Desktop GUI framework |
| Maven | Build and dependency management |
| Gson | JSON data storage |
| iTextPDF | PDF invoice generation |
| JavaMail | Sending invoices through email |
| CSS | JavaFX styling |

---

## Java Concepts Used

- Classes and Objects
- Encapsulation
- Inheritance
- Polymorphism
- Abstract Classes and Methods
- Method Overriding
- Enums
- Generics
- Collections Framework
- File Handling
- JSON Serialization
- Java Serialization
- Multithreading
- Synchronization
- JavaFX GUI Programming
- MVC Architecture

---

## Project Structure

```text
HOTEL-MANAGEMENT/
│
├── src/
│   ├── main/
│   │   ├── java/com/hotel/
│   │   │   ├── controller/
│   │   │   │   ├── BillingController.java
│   │   │   │   ├── BookingController.java
│   │   │   │   ├── DashboardController.java
│   │   │   │   ├── GuestController.java
│   │   │   │   ├── RoomController.java
│   │   │   │   └── ServiceController.java
│   │   │   │
│   │   │   ├── model/
│   │   │   │   ├── Booking.java
│   │   │   │   ├── DeluxeRoom.java
│   │   │   │   ├── Guest.java
│   │   │   │   ├── Invoice.java
│   │   │   │   ├── Pair.java
│   │   │   │   ├── Room.java
│   │   │   │   ├── RoomType.java
│   │   │   │   ├── ServiceOrder.java
│   │   │   │   └── StandardRoom.java
│   │   │   │
│   │   │   ├── service/
│   │   │   │   ├── DataService.java
│   │   │   │   └── HotelService.java
│   │   │   │
│   │   │   ├── util/
│   │   │   └── MainApp.java
│   │   │
│   │   └── resources/com/hotel/
│   │       ├── css/
│   │       │   └── styles.css
│   │       └── fxml/
│   │
│   └── test/java/com/hotel/
│       └── AppTest.java
│
├── pom.xml
├── README.md
└── .gitignore
```

---

## Data Storage

This project does not use a database.  
All application data is stored locally using JSON files and Java Serialization.

Stored data includes:

- Room details
- Guest records
- Booking information
- Room service orders
- Invoice details

The application automatically creates and updates files when data changes.

---

## How to Run the Project

### Prerequisites

Make sure the following are installed on your system:

- Java 17 or above
- Maven
- VS Code / IntelliJ IDEA / Eclipse

Check Java version:

```bash
java -version
```

Check Maven version:

```bash
mvn -version
```

---

## Run the Application

Open terminal inside the project root folder and run:

```bash
mvn javafx:run
```

---

## Build the Project

To build the project:

```bash
mvn clean install
```

Generated files will be available inside the `target/` folder.

---

## Screenshots

Create a `screenshots/` folder and add application screenshots.

Recommended screenshots:

- Dashboard
- Room Management
- Guest Management
- Booking Management
- Billing / Invoice section

Example:

```md
![Dashboard](screenshots/dashboard.png)
![Room Management](screenshots/room-management.png)
![Billing](screenshots/billing.png)
```

---

## Future Enhancements

- User authentication system
- Admin and staff roles
- Database integration using MySQL or SQLite
- Online booking support
- Advanced analytics and reports
- Improved email security configuration
- Unit testing support

---

## Author

**Suhani Trigunait**  
B.Tech Student (2nd year)
Object-Oriented Software Development Lab Project