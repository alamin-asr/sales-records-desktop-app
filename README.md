# Product Management System

A desktop-based product sales management application built with Java Swing and SQLite. This system allows users to manage products, track sales, and handle user authentication with role-based access control.

## Features

- **User Management**: Register and authenticate users with secure password hashing using BCrypt
- **Role-Based Access Control**: Support for different user roles with appropriate permissions
- **Product Management**: Add, update, delete, and view products with pricing and inventory tracking
- **Sales Tracking**: Record and manage product sales transactions
- **Database Persistence**: SQLite database for reliable data storage
- **Modern UI**: Clean, intuitive Swing-based graphical user interface with professional styling
- **Default Admin Account**: System initializes with a default admin account for first-time setup

## System Requirements

- **Java**: JDK 23 or higher
- **Maven**: 3.6.0 or higher
- **Operating System**: Windows, macOS, or Linux

## Project Structure

```
productManagementSystem/
├── src/
│   └── main/java/org/alamin/
│       ├── Main.java                 # Application entry point
│       ├── db/
│       │   └── DBConnection.java     # Database connection manager
│       ├── dao/
│       │   ├── UserDAO.java          # User data access object
│       │   ├── ProductDAO.java       # Product data access object
│       │   └── SaleDAO.java          # Sale data access object
│       ├── model/
│       │   ├── User.java             # User entity model
│       │   ├── Product.java          # Product entity model
│       │   └── Sale.java             # Sale entity model
│       ├── ui/
│       │   ├── LoginUI.java          # Login screen UI
│       │   └── MainUI.java           # Main application UI
│       └── util/
│           └── DBInitializer.java    # Database initialization utility
├── pom.xml                           # Maven configuration
└── product_app.db                    # SQLite database file
```

## Dependencies

- **SQLite JDBC** (3.51.3.0): SQLite database driver
- **BCrypt** (0.4): Password hashing library
- **Kotlin Standard Library** (2.3.10): For Kotlin support
- **Java Swing**: Built-in Java UI toolkit

## Getting Started

### 1. Clone or Download the Project

```bash
cd productManagementSystem
```

### 2. Build the Project

Using Maven:

```bash
mvn clean compile
```

### 3. Run the Application

Execute the main class:

```bash
mvn exec:java -Dexec.mainClass="org.alamin.Main"
```

Or compile and run directly:

```bash
mvn clean install
java -cp target/productManagementSystem-1.0-SNAPSHOT.jar org.alamin.Main
```

## Usage

### First-Time Setup

When you run the application for the first time:
1. The database is automatically initialized with default tables
2. A default admin account is created
3. The login screen appears

### Login/Sign Up

- **Login Mode**: Enter username and password to access existing account
- **Sign Up Mode**: Create a new user account with your credentials
- **Role Selection**: Choose an appropriate role during registration

### Main Application

After successful login, you can:
- **Manage Products**: Add, edit, delete, and view product inventory
- **Track Sales**: Record and monitor sales transactions
- **View Data**: Browse all products, sales, and user information
- **Manage Users**: Depending on your role, manage user accounts

## Database Schema

The application uses SQLite with the following main tables:

- **users**: Stores user credentials and roles (id, username, password_hash, role)
- **products**: Maintains product inventory (id, product_id, product_name, unit, price, total, sold_by, sold_at)
- **sales**: Records sales transactions (id, product_id, quantity, amount, date, user_id)

## Configuration

### Database Connection

Database connection settings are managed in `DBConnection.java`. The default database file is `product_app.db` located in the project root.

### Build Configuration

Maven properties in `pom.xml`:
- **Java Version**: 23
- **Source Encoding**: UTF-8
- **Kotlin Version**: 2.3.10

## Security Features

- **Password Hashing**: User passwords are hashed using BCrypt for secure storage
- **Role-Based Access**: Different user roles have different permission levels
- **Database Encryption**: SQLite can be configured with encryption if needed

## Development

### Technologies Used

- **Language**: Java
- **UI Framework**: Java Swing
- **Database**: SQLite
- **Build Tool**: Maven
- **Password Security**: BCrypt

### Code Structure

The application follows the MVC (Model-View-Controller) pattern:
- **Model**: Entity classes in `model/` package
- **View**: UI components in `ui/` package
- **Controller**: DAO classes in `dao/` package

## Troubleshooting

### Application Won't Start
- Ensure Java 23 or higher is installed: `java -version`
- Check that Maven is installed: `mvn -version`
- Verify all dependencies are downloaded: `mvn dependency:resolve`

### Database Connection Issues
- Ensure `product_app.db` file has proper read/write permissions
- Check if the database file is corrupted (delete and let the app reinitialize)
- Verify SQLite JDBC driver is properly downloaded

### Login Issues
- Ensure default admin account is initialized (check `DBInitializer.java`)
- Default credentials might be set during first initialization
- Check user table in database for existing accounts

## Future Enhancements

- Multi-user concurrent access with locking mechanisms
- Report generation and export functionality
- Advanced search and filtering options
- Backup and restore capabilities
- Email notifications for low inventory
- REST API for remote access
- Mobile app integration

## License

This project is provided as-is for educational and commercial use.

## Author

Created by Alamin

## Support

For issues or questions, please refer to the source code documentation or contact the development team.

---

**Note**: This application is designed for desktop use. Ensure adequate permissions for database file access and backup your `product_app.db` file regularly.
