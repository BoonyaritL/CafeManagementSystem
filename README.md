# Cafe Management System

This is a **Desktop Java Application** designed to manage cafe operations. It includes features for managing products, processing customer orders (cart/payment), and tracking sales/revenue. The system features a graphical user interface (GUI) built with **Java Swing** and stores data in a **MySQL** database.

## 🚀 Features

-   **Admin Management**:
    -   Secure Login and Sign Up.
    -   Forgot Password functionality with security questions.
    -   Change Password.
-   **Product Management**:
    -   Add new products with images.
    -   Update existing product details (Price, Name).
    -   Delete products.
    -   View all available products.
-   **Order Processing**:
    -   Add products to a Shopping Cart.
    -   Manage Cart items (Delete, Update quantity).
    -   Calculate subtotal automatically.
-   **Payment & Reporting**:
    -   Process payments and generate bills.
    -   View payment history/details.
    -   Track Today's Revenue and Total Revenue.
    -   Statistics Dashboard.

## 🛠 Technology Stack

-   **Language**: Java (JDK 8+)
-   **GUI Framework**: Java Swing (NetBeans GUI Builder)
-   **Database**: MySQL
-   **IDE**: NetBeans (Recommended) / IntelliJ IDEA / Eclipse

## 🗄 Database Schema

The application uses a MySQL database named `cafe2`. Below is the schema structure inferred from the data access objects.

### 1. Database Connection
Ensure your MySQL server is running and the credentials in `src/model/CConnection.java` match your setup:
-   **URL**: `jdbc:mysql://localhost:3306/cafe2`
-   **Username**: `root`
-   **Password**: `root`

### 2. SQL Setup Script
Run the following SQL commands to set up the database and tables:

```sql
CREATE DATABASE IF NOT EXISTS cafe2;
USE cafe2;

-- Table for Admin Users
CREATE TABLE IF NOT EXISTS admin (
    id int PRIMARY KEY,
    username varchar(200) UNIQUE,
    password varchar(200),
    s_ques varchar(200),
    ans varchar(200)
);

-- Table for Products
CREATE TABLE IF NOT EXISTS product (
    id int PRIMARY KEY AUTO_INCREMENT,
    name varchar(200),
    price double,
    image longblob
);

-- Table for Shopping Cart
CREATE TABLE IF NOT EXISTS cart (
    cid int,
    pid int,
    pName varchar(200),
    qty int,
    price double,
    total double
    -- Note: 'cid' appears to be used as a Cart ID/Row ID in the code
);

-- Table for Payments / Orders
CREATE TABLE IF NOT EXISTS payment (
    pid int PRIMARY KEY AUTO_INCREMENT,
    cName varchar(200),      -- Customer Name
    proid varchar(200),      -- Product IDs (likely comma separated or similar)
    pName varchar(200),      -- Product Names
    total double,
    pdate date               -- Payment Date
);
```

## ⚙️ Installation & Setup (Step-by-Step)

Follow these steps to get the project running on your local machine.

### 1. Prerequisites
-   **Java Development Kit (JDK)**: Version 8 or higher.
-   **MySQL Server**: You can use tools like **XAMPP** or **WAMP** for an easy local database setup.
-   **IDE**: NetBeans is highly recommended (as this project creates Swing GUIs).
-   **MySQL JDBC Driver**: **Required** for database connectivity. Since libraries are excluded from the repository (via .gitignore), you must add `mysql-connector-java` to your project libraries manually.

### 2. Database Configuration
1.  Start your MySQL Server (e.g., via XAMPP Control Panel > Start MySQL).
2.  Open your database management tool (e.g., phpMyAdmin at `http://localhost/phpmyadmin`).
3.  Create a new database named `cafe2` (or simply run the SQL script below).
4.  **Import the Schema**:
    -   Copy the SQL script provided in the "Database Schema" section above.
    -   Run the SQL query to create the necessary tables (`admin`, `product`, `cart`, `payment`).

### 3. Project Configuration
1.  Open the project in **NetBeans**.
2.  **Add Library**: Right-click the project > **Properties** > **Libraries** > **Add JAR/Folder** > Select your `mysql-connector-java-x.x.xx.jar`.
3.  Navigate to `src/model/CConnection.java`.
3.  Check the database credentials:
    ```java
    private static final String USERNAME = "root";  // Default XAMPP username
    private static final String PASSWORD = "root";  // Default XAMPP password (often empty "" for XAMPP, check your settings)
    ```
    *Note: If your local MySQL password is empty (common in XAMPP), change `"root"` to `""`.*

### 4. Running the Application
1.  Locate `src/cafe2/SignUp.java` in the project explorer.
2.  Right-click the file and select **Run File**.
3.  Create a new Admin account.
4.  After signing up, run `src/cafe2/Login.java` to access the system.

---

## 📖 Usage Guide & Walkthrough

This section demonstrates the core capabilities of the system, useful for understanding the workflow.

### 1. Admin Authentication
-   **Sign Up**: Create a secure account with a security question (used for password recovery).
-   **Login**: Access the dashboard using your credentials.
-   **Forgot Password**: Recover access by answering your security question.

### 2. Product Management (The Menu)
-   Go to **Manage Product** or **Add Product**.
-   **Add**: Enter the Product Name, Price, and upload an image.
-   **Edit/Delete**: Update prices or remove items from the menu as needed.

### 3. Order Processing (The Cashier Flow)
-   Navigate to the **Order** section.
-   **Select Products**: Click on products from the category/list to add them to the **Cart**.
-   **Adjust Quantity**: Modify the number of items or remove them from the cart.
-   **Checkout**: The system automatically calculates the Total Amount.

### 4. Payment & Billing
-   Proceed to payment.
-   The system records the transaction in the `payment` table.
-   Review daily income in the **Statistics** or View Orders page.

## 📂 Project Structure & Setup Details

-   `src/cafe2`: Contains the main UI forms (JFrame) and logic for the application (Login, Home, Order, etc.).
-   `src/model`: Contains Data Access Objects (DAO) and Entity classes (Pojo) for database interaction (e.g., `Dao.java`, `AdminDao.java`, `Product.java`).
-   `src/images`: Contains image resources.

### 📝 Notes on Version Control
This repository includes a `.gitignore` file to maintain a clean codebase.
-   **Excluded Files**: Build artifacts (`build/`, `dist/`) and IDE-specific configuration (`nbproject/private/`) are not tracked.
-   **Dependencies**: External libraries (like the MySQL Driver) are excluded. **You must add them manually** as described in the "Project Configuration" section.
