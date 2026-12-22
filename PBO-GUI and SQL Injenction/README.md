# Aku Ulang Tahun — Java Swing CRUD + JDBC + Thread + SQL Injection Demo

A simple desktop application built with **Java Swing** and **MySQL/MariaDB (JDBC)** for managing birthday wishes. This project implements the **Model + DAO + GUI** architecture, separates database operations using **background threads**, handles **manual transactions** (`commit`/`rollback`), and demonstrates a side-by-side comparison between safe and **SQL Injection**-vulnerable queries.

## Table of Contents

* [Key Features](#key-features)
* [Project Structure](#project-structure)
* [Prerequisites](#prerequisites)
* [Database Configuration](#database-configuration)
* [How to Run](#how-to-run)
* [Usage Guide & SQL Injection Demo](#usage-guide--sql-injection-demo)
* [Code Overview](#code-overview)
* [Troubleshooting](#troubleshooting)

## Key Features

* **Full CRUD**: Create (`Add`), Read (`Refresh`), Update (`Update`), and Delete (`Delete`) birthday wish records.
* **Greeting Preview**: Click the `Sapa` button to preview the greeting directly; if the `Ucapan` field is left blank, the app automatically generates `"Selamat ulang tahun, <nama>."`.
* **Validation & Confirmation**: Checks for empty name input, prompts a confirmation dialog before deleting records, and displays database error dialogs (`JOptionPane`).
* **Manual JDBC Transactions**: Write operations (`insert`, `update`, `delete`) use `setAutoCommit(false)`, `commit()`, and `rollback()` on an `InnoDB` table.
* **Multithreading & Responsive UI**: All database operations run on *background threads*, and UI updates are dispatched via `SwingUtilities.invokeLater(...)`. Form inputs and buttons are temporarily disabled (`setBusy`) while displaying status indicators (`Loading...`, `Saving...`, `Updating...`, `Deleting...`).
* **SQL Injection Demo**: The search feature by name includes a **Safe Mode (`PreparedStatement`)** checkbox that can be toggled to compare safe vs. vulnerable queries.

## Project Structure

```text
aku-ulang-tahun/
├── ulang_tahun.sql          # Script to create database, table, and sample data
├── UlangTahun.java          # Model / Entity (POJO)
├── UlangTahunDAO.java       # Data Access Object (JDBC, transactions, and search)
├── UlangTahunGUI.java       # Swing GUI and thread management
├── README.md                # Project documentation
└── lib/
    └── mysql-connector-j-*.jar  # MySQL Connector/J JDBC driver
```

## Prerequisites

* **JDK** (Java Development Kit) installed and accessible from the terminal (`javac` and `java`).
* **MySQL** or **MariaDB** running on `localhost:3306`.
* **MySQL Connector/J** driver file (`.jar`) placed inside the `lib/` folder.

> **Note for MariaDB users on Windows:** Make sure the `root` account uses the `mysql_native_password` authentication plugin for compatibility with `mysql-connector-j`. If it previously used `auth_gssapi_client`, update it via SQL first:
>
> ```sql
> ALTER USER 'root'@'localhost' IDENTIFIED VIA mysql_native_password USING PASSWORD('1');
> FLUSH PRIVILEGES;
> ```

## Database Configuration

### 1. Import `ulang_tahun.sql`

Run the entire `ulang_tahun.sql` script using phpMyAdmin, HeidiSQL, or the MySQL/MariaDB CLI. This script creates:

* Database: `ulang_tahun_db` (`utf8mb4` / `utf8mb4_unicode_ci`)
* Table: `ulang_tahun` (`ENGINE=InnoDB`)

  | Column | Type | Description |
  | :--- | :--- | :--- |
  | `id` | `INT AUTO_INCREMENT` | Primary Key |
  | `nama` | `VARCHAR(100) NOT NULL` | Birthday person's name |
  | `ucapan` | `VARCHAR(255) NOT NULL` | Birthday message |

* Initial sample data: `Bayu`, `Nina`, and `Davi`.

### 2. Adjust Credentials in `UlangTahunDAO.java`

By default, the connection settings in `UlangTahunDAO.java` are:

```java
private static final String URL = "jdbc:mysql://localhost:3306/ulang_tahun_db";
private static final String USER = "root";
private static final String PASSWORD = "1";
```

If your local database port, username, or password differs (for example, an empty password `""` on default XAMPP), update these constants and recompile.

## How to Run

Open a terminal inside the `aku-ulang-tahun/` project folder.

### Windows (PowerShell / CMD)

```powershell
javac -cp ".;lib/*" UlangTahun.java UlangTahunDAO.java UlangTahunGUI.java
java -cp ".;lib/*" UlangTahunGUI
```

### Linux / macOS

```bash
javac -cp ".:lib/*" UlangTahun.java UlangTahunDAO.java UlangTahunGUI.java
java -cp ".:lib/*" UlangTahunGUI
```

*(Be sure to use `lib/*` without `.jar` and keep the quotes in PowerShell so `;` is not interpreted as a command separator.)*

## Usage Guide & SQL Injection Demo

1. **Add Data (`Add`)**: Fill in `Nama` (and `Ucapan` for a custom message), then click **Add**. The status bar will briefly display `Saving...` before refreshing the table.
2. **Update Data (`Update`)**: Click a row in the table to populate the form automatically, modify the fields, then click **Update**.
3. **Delete Data (`Delete`)**: Select a row in the table, click **Delete**, and confirm in the dialog.
4. **Greet & Clear Form**: Click **Sapa** to preview the greeting without saving to the database, or **Clear** to reset the form.
5. **Test SQL Injection**: Enter the following payload in the **Cari Nama** field, then click **Cari** (or press `Enter`):

   ```text
   ' OR '1'='1' #
   ```

   * **Safe Mode checked (`searchSafe`)**: Input is treated as plain text via `PreparedStatement` → returns **0 rows** (safe).
   * **Safe Mode unchecked (`searchVulnerable`)**: Input is concatenated directly into the SQL string → returns **all rows** (vulnerable to SQL Injection).

   > If using the `--` comment variation, MySQL/MariaDB requires a trailing space: `' OR '1'='1' -- `.

## Code Overview

* **`UlangTahun.java`**: Model class (POJO) with `id`, `nama`, and `ucapan` fields, including 3 constructors along with getters and setters.
* **`UlangTahunDAO.java`**: Manages JDBC connections using `Properties` (with a `+08:00` timezone fallback), plus `getAll()`, `insert()` (retrieving `GENERATED_KEYS`), `update()`, `delete()`, `searchSafe()`, and `searchVulnerable()`.
* **`UlangTahunGUI.java`**: A `JFrame` (`740x500`) featuring a `GridBagLayout` form, search panel, read-only `JTable`, and `ActionListener` handlers running queries on background threads with a `Thread.sleep(600)` delay so status updates remain visible.

## Troubleshooting

| Error Message | Cause & Solution |
| :--- | :--- |
| `Driver MySQL Connector/J (.jar) belum masuk classpath!` | Make sure the `.jar` file is inside the `lib/` folder and run with `-cp ".;lib/*"`. |
| `Communications link failure` | The MySQL/MariaDB service is not running, or it uses a port other than `3306` (update `URL` in `UlangTahunDAO.java`). |
| `Access denied for user 'root'@'localhost'` | `USER` or `PASSWORD` in `UlangTahunDAO.java` does not match your local database credentials. |
| `Unknown database 'ulang_tahun_db'` | The `ulang_tahun.sql` script has not been executed/imported into the database. |
| `Unable to load authentication plugin 'auth_gssapi_client'` | Switch the MariaDB user authentication plugin to `mysql_native_password`. |