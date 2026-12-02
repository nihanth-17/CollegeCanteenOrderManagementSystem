# 🍔 College Canteen Order Management System

A console-based Java application designed for a college canteen. The system allows staff to manage the menu and orders, while customers can view the menu, place orders, and track their order status.

## ✨ Features

- **Role-Based Access:** Separate menus for Staff (admin) and Customers.
- **Menu Management:** Staff can add food items with fixed categories (Snacks, Meals, Drinks) and set unit prices.
- **Order Placement:** Customers can order up to 100 units of a single item. Order totals are calculated dynamically.
- **Status Tracking:** Strict progression from `PENDING` ➔ `READY` ➔ `COLLECTED`.
- **Analytics & Reports:** Generates a summary report showing order counts, total revenue (from collected orders), and the number of distinct customers.
- **Data Persistence:** Automatically saves and loads records using text files (`data/customers.txt`, `data/menu.txt`, `data/orders.txt`).

## 🛠️ Core Java Skills Demonstrated

- **OOP:** Abstract classes (`User`), inheritance (`Staff`, `Customer`), encapsulation (private fields), and polymorphism (`showProfile()`).
- **Enums:** Used `OrderStatus` enum to enforce strict state transitions safely.
- **Arrays:** Used a `String[]` to store the fixed menu categories.
- **Collections:** `ArrayList` for dynamic data storage and `HashSet` to count distinct ordering customers.
- **File I/O:** Reading/writing UTF-8 text files using Java NIO (`Files.newBufferedReader`), with atomic saves (`Files.move`) to prevent data corruption.

## 🚀 How to Run

### Prerequisites
- **Java Development Kit (JDK):** JDK 21 or higher.
- **IDE:** IntelliJ IDEA, Eclipse, or VS Code.

### Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/CollegeCanteenOrderManagementSystem.git
