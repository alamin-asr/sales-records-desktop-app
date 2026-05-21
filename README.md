# Product Management System

> A desktop application for managing product inventory, sales transactions, and user access — built with **Java Swing** and **SQLite**.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [System Requirements](#system-requirements)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Usage](#usage)
- [Database Schema](#database-schema)
- [Architecture](#architecture)
- [Security](#security)
- [Troubleshooting](#troubleshooting)
- [Roadmap](#roadmap)
- [License](#license)

---

## Overview

The Product Management System is a standalone desktop application designed for small-to-medium businesses to track product inventory and sales in real time. It ships with role-based access control out of the box, meaning different team members see only what they need. All data is persisted locally via SQLite — no external database server required.

---

## Features

| Category | Capability |
|---|---|
| **Authentication** | Secure login and registration with BCrypt password hashing |
| **Access Control** | Role-based permissions for fine-grained UI and data access |
| **Product Management** | Create, update, delete, and list products with pricing and stock levels |
| **Sales Tracking** | Record transactions and monitor sales history per product and user |
| **Persistence** | Embedded SQLite database — zero configuration required |
| **UI** | Clean, professional Java Swing interface |

---

## System Requirements

| Dependency | Minimum Version |
|---|---|
| Java (JDK) | 23 |
| Apache Maven | 3.6.0 |
| Operating System | Windows, macOS, or Linux |

---

## Project Structure

```
productManagementSystem/
├── src/
│   └── main/java/org/alamin/
│       ├── Main.java                   # Application entry point
│       ├── db/
│       │   └── DBConnection.java       # Database connection manager
│       ├── dao/
│       │   ├── UserDAO.java            # User data access object
│       │   ├── ProductDAO.java         # Product data access object
│       │   └── SaleDAO.java            # Sale data access object
│       ├── model/
│       │   ├── User.java               # User entity
│       │   ├── Product.java            # Product entity
│       │   └── Sale.java               # Sale entity
│       ├── ui/
│       │   ├── LoginUI.java            # Login screen
│       │   └── MainUI.java             # Main application window
│       └── util/
│           └── DBInitializer.java      # Schema bootstrap and seed data
├── pom.xml                             # Maven build configuration
└── product_app.db                      # SQLite database (auto-generated)
```

---

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd productManagementSystem
```

### 2. Resolve dependencies

```bash
mvn dependency:resolve
```

### 3. Build the project

```bash
mvn clean compile
```

### 4. Run the application

**Via Maven (recommended during development):**

```bash
mvn exec:java -Dexec.mainClass="org.alamin.Main"
```

**Via packaged JAR:**

```bash
mvn clean install
java -cp target/productManagementSystem-1.0-SNAPSHOT.jar org.alamin.Main
```

> **First run:** The application automatically bootstraps the SQLite database, creates all required tables, and seeds a default admin account. No manual setup is needed.

---

## Usage

### Authentication

- **Login** — Enter your credentials on the login screen to access your account.
- **Sign Up** — Register a new account and select your role during registration.
- **Default Admin** — A default admin account is created on first launch. Refer to `DBInitializer.java` for credentials.

> Change the default admin password immediately after first login in a production environment.

### Main Application

Once authenticated, the dashboard provides access to:

- **Products** — Add, edit, delete, and browse the product catalogue.
- **Sales** — Log new sales transactions and review sales history.
- **Users** — Admin-level users can manage accounts and roles.

---

## Database Schema

The application uses a single SQLite file (`product_app.db`) with the following tables:

**`users`**
```
id | username | password_hash | role
```

**`products`**
```
id | product_id | product_name | unit | price | total | sold_by | sold_at
```

**`sales`**
```
id | product_id | quantity | amount | date | user_id
```

The schema is initialized automatically by `DBInitializer.java` on startup.

> **Backup:** Copy `product_app.db` regularly to prevent data loss. This single file contains your entire dataset.

---

## Architecture

This application follows the **MVC (Model-View-Controller)** pattern:

```
┌──────────────────────────────────────────────────┐
│                    View (UI)                     │
│              LoginUI.java · MainUI.java          │
└────────────────────┬─────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────┐
│               Controller (DAO)                   │
│       UserDAO · ProductDAO · SaleDAO             │
└────────────────────┬─────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────┐
│                 Model (Entities)                 │
│           User · Product · Sale                  │
└────────────────────┬─────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────┐
│            Persistence (SQLite)                  │
│     DBConnection · DBInitializer                 │
└──────────────────────────────────────────────────┘
```

### Dependencies

| Library | Version | Purpose |
|---|---|---|
| SQLite JDBC | 3.51.3.0 | SQLite database driver |
| BCrypt | 0.4 | Password hashing |
| Kotlin Standard Library | 2.3.10 | Kotlin runtime support |
| Java Swing | Built-in | Desktop UI framework |

---

## Security

- **Password hashing** — All passwords are hashed with BCrypt before storage. Plaintext passwords are never persisted.
- **Role-based access control** — UI components and data operations are restricted based on the authenticated user's role.
- **No network exposure** — The application runs entirely offline; there is no server or API surface.

> For sensitive deployments, consider enabling SQLite encryption via [SQLCipher](https://www.zetetic.net/sqlcipher/).

---

## Troubleshooting

### Application fails to start

```bash
java -version   # Must be 23 or higher
mvn -version    # Must be 3.6.0 or higher
mvn dependency:resolve  # Ensure all dependencies are downloaded
```

### Database errors

- Verify that `product_app.db` has read/write permissions for the current user.
- If the database file is corrupted, delete it and relaunch — the app will reinitialize it.
- Confirm the SQLite JDBC driver is present in the local Maven repository.

### Login issues

- Default credentials are defined in `DBInitializer.java`.
- If the `users` table is empty, delete `product_app.db` and relaunch to reseed.
- Check that BCrypt is correctly bundled by running `mvn dependency:tree`.

---

## Roadmap

- [ ] Report generation and CSV/PDF export
- [ ] Advanced search and multi-column filtering
- [ ] Concurrent access with optimistic locking
- [ ] Automated database backup and restore
- [ ] Low-inventory alerts and notifications
- [ ] REST API layer for remote or mobile access
- [ ] Audit log for sensitive operations

---

## License

This project is provided as-is for educational and commercial use. See [LICENSE](LICENSE) for details.

---

## Author

Built by **Alamin**.  
For questions or contributions, refer to the inline source documentation or open an issue in the project repository.
