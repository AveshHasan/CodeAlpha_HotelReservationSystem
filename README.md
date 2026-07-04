# 🏨 Hotel Reservation System

A Java-based console application to search, book, and manage hotel room reservations.  
Built as part of the **CodeAlpha Java Programming Internship**.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## 📌 Overview

The Hotel Reservation System is a Java application that lets users search for available rooms, make and cancel bookings, and simulate payments. It demonstrates strong Object-Oriented Programming (OOP) design along with File I/O to persist booking and room-availability data.

---

## ✨ Features

- 🔍 Search available rooms by category and date
- 🏷️ Room categorization: **Standard**, **Deluxe**, **Suite**
- 📅 Book a room for a guest with check-in/check-out dates
- ❌ Cancel an existing reservation (with automatic refund simulation)
- 💳 Simulated payment processing at time of booking
- 📃 View full booking details and reservation history
- 💾 Persistent storage of bookings and room availability (File I/O — `.txt` CSV)
- 🖥️ Console-based menu-driven interface

---

## 🛠️ Tech Stack

| Component        | Technology                    |
|------------------|-------------------------------|
| Language         | Java (JDK 17+)                |
| Design Paradigm  | Object-Oriented Programming   |
| Persistence      | File I/O (`.txt` CSV)         |
| Interface        | Console (menu-driven)         |
| Build            | Manual `javac` compile        |

---

## 📁 Project Structure

```
CodeAlpha_HotelReservationSystem/
│
├── src/
│   ├── Main.java             # Entry point / menu-driven interface
│   ├── Room.java             # Room model (number, category, price, availability)
│   ├── Guest.java            # Guest details model
│   ├── Reservation.java      # Reservation model (room, guest, dates, payment status)
│   ├── HotelService.java     # Core logic: search, book, cancel, payment simulation
│   ├── PaymentSimulator.java # Simulated payment processing
│   └── FileHandler.java      # Handles saving/loading data to/from CSV files
│
├── data/
│   ├── rooms.txt             # Room inventory & availability (auto-managed)
│   └── reservations.txt      # Stored reservation records (auto-managed)
│
├── .vscode/
│   └── launch.json           # VS Code run configuration
│
├── .gitignore
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites
- Java Development Kit (JDK) 17 or above
- Any IDE (VS Code, IntelliJ IDEA, Eclipse) or a terminal

### Installation & Run

```bash
# Clone the repository
git clone https://github.com/<your-username>/CodeAlpha_HotelReservationSystem.git

# Navigate into the project folder
cd CodeAlpha_HotelReservationSystem

# Compile the Java files
javac -encoding UTF-8 -d out src\*.java

# Run the application
java "-Dfile.encoding=UTF-8" -cp out src.Main
```

> **Note for Windows users:** Run `chcp 65001` in your terminal before running the program for best results.

---

## 💻 Sample Usage

```
  +======================================================+
  |       HOTEL RESERVATION SYSTEM                       |
  |       CodeAlpha Java Internship Project               |
  +======================================================+

  ================ MAIN MENU ================
    1.  Search Available Rooms
    2.  Book a Room
    3.  Cancel Reservation
    4.  View Booking Details
    5.  View All Reservations
    6.  Exit
  ===========================================
Enter your choice: 1

+------------------------------------------+
|         SEARCH AVAILABLE ROOMS          |
+------------------------------------------+
  1. Standard   (Rs.4,000 / night)
  2. Deluxe     (Rs.7,500 / night)
  3. Suite      (Rs.12,500 / night)
  4. All rooms
```

---

## 🧾 Sample Booking Confirmation

```
+==================================================+
|          BOOKING CONFIRMATION                    |
+==================================================+
|  Booking ID     : HR10001                        |
|  Guest Name     : Aman Verma                     |
|  Email          : aman@example.com               |
|  Phone          : 9876543210                     |
|  Room No.       : 201 (DELUXE)                   |
|  Check-in       : 2026-07-10                     |
|  Check-out      : 2026-07-13                     |
|  Nights         : 3                              |
|  Total Amount   : Rs.22500.00                    |
|  Payment Status : SUCCESS                        |
+==================================================+
```

---

## 🧩 Core Classes (OOP Design)

| Class              | Responsibility                                        |
|--------------------|-------------------------------------------------------|
| `Room`             | Stores room number, category, price, and availability |
| `Guest`            | Stores guest personal details                         |
| `Reservation`      | Links a guest to a room with dates and payment info   |
| `HotelService`     | Business logic — search, book, cancel operations      |
| `PaymentSimulator` | Simulates payment transaction and status              |
| `FileHandler`      | Reads/writes room & reservation data to persist state |

---

## 📝 License

This project is licensed under the MIT License.
