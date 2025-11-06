# Boutique Inventory Management System

A comprehensive Java Swing application for managing boutique inventory with AI-powered analytics.

## Prerequisites

Before running the application, make sure you have:

1. **Java 11 or higher** installed
2. **MySQL Server** installed and running
3. **Maven** installed

## Database Setup

### Option 1: Automatic Setup (Recommended)
The application will automatically create the database and tables when you first run it.

### Option 2: Manual Setup
If you prefer to set up the database manually:

1. Start MySQL server
2. Create a database named `boutique_inventory`
3. Update the database credentials in `DatabaseConnection.java` if needed

## Configuration

Update the database configuration in `src/main/java/com/boutique/database/DatabaseConnection.java`:

```java
private static final String USERNAME = "root"; // Your MySQL username
private static final String PASSWORD = ""; // Your MySQL password (empty for no password)
```

## Running the Application

### Method 1: Using Maven (Recommended)
```bash
# Compile the project
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass="com.boutique.BoutiqueInventoryApp"
```

### Method 2: Using Maven with exec plugin
```bash
mvn clean compile exec:java
```

### Method 3: Build JAR and run
```bash
# Build the JAR file
mvn clean package

# Run the JAR file
java -jar target/boutique-inventory-1.0-SNAPSHOT.jar
```

## First Time Setup

When you first run the application:

1. The database and tables will be created automatically
2. You'll see the login screen
3. Click "Sign Up" to create your first user account
4. Choose "admin" as the role to get full access to all features

## Features

- **User Management:** Login, signup, password reset
- **Product Management:** Add, update, delete products with images
- **Category Management:** Organize products by categories
- **Inventory Tracking:** Monitor stock levels and status
- **AI Analytics:** Sales predictions and trending analysis
- **Responsive Design:** Adapts to different screen sizes

## Troubleshooting

### Database Connection Issues
1. Make sure MySQL server is running
2. Check if the username and password are correct
3. Ensure the MySQL JDBC driver is included in dependencies

### Login Issues
1. Make sure you've created a user account first using the "Sign Up" button
2. Ensure your password meets the minimum requirements (6+ characters)
3. Check the database connection if signup/login fails

### Build Issues
1. Make sure Java 11+ is installed
2. Ensure Maven is properly configured
3. Check internet connection for downloading dependencies

## Project Structure

```
src/main/java/com/boutique/
├── BoutiqueInventoryApp.java    # Main application entry point
├── ai/                          # AI analytics components
├── dao/                         # Data Access Objects
├── database/                    # Database connection and setup
├── gui/                         # Swing GUI components
├── model/                       # Data models
└── util/                        # Utility classes
```

## Development

To contribute to this project:

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is for educational purposes.