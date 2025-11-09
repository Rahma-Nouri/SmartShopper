# 🛒 SmartShopper - Personal Shopping List Manager

![Java](https://img.shields.io/badge/Java-23-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-17.0.6-blue)
![Maven](https://img.shields.io/badge/Maven-Project-red)
![License](https://img.shields.io/badge/License-MIT-green)

A simple and intuitive shopping list management application built with Java and JavaFX. Manage your shopping items efficiently with features like categorization, cost tracking, and purchase status management.

---

## 📋 Table of Contents

- [Features](#features)
- [Technologies Used](#technologies-used)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [How to Run](#how-to-run)
- [Usage Guide](#usage-guide)
- [Project Structure](#project-structure)
- [Author](#author)

---

## Features

- **Add Items**: Create new shopping items with name, quantity, category, and price
- **Edit Items**: Modify existing item details
- **Delete Items**: Remove items from your list
- **Mark as Purchased**: Track which items you've already bought
- **Filter Items**: View all items, only purchased, or only unpurchased
- **Cost Tracking**: Automatic calculation of total and unpurchased costs
- **Data Persistence**: Automatically saves your list to a file
- **Category Organization**: Organize items by categories (Dairy, Fruits, Vegetables, etc.)
- **User-Friendly Interface**: Clean and intuitive GUI with color-coded buttons

---

## 🛠️ Technologies Used

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 23 | Core programming language |
| JavaFX | 17.0.6 | GUI framework |
| Maven | Latest | Build and dependency management |
| SQLite | 3.45.0.0 | Database |
| JUnit | 5.10.2 | Unit testing framework |

---

## 📦 Prerequisites

Before running this application, ensure you have the following installed:

1. **Java Development Kit (JDK) 11 or higher**
    - Download from: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
    - Verify installation: `java -version`

2. **Apache Maven** (Usually bundled with IntelliJ IDEA)
    - Download from: [Maven](https://maven.apache.org/download.cgi)
    - Verify installation: `mvn -version`

3. **IntelliJ IDEA** (Recommended IDE)
    - Download from: [JetBrains IntelliJ IDEA](https://www.jetbrains.com/idea/download/)
    - Community Edition is free and sufficient

---

## 🚀 Installation

### Clone/Download the Project

1. **Download or clone this repository**
   ```bash
   git clone https://github.com/Rahma-Nouri/SmartShopper.git
   cd smartshopper
   ```

2. **Open in IntelliJ IDEA**
    - Open IntelliJ IDEA
    - Click **File** → **Open**
    - Navigate to the project folder and click **OK**

3. **Load Maven Dependencies**
    - IntelliJ will automatically detect the `pom.xml` file
    - Click **Load Maven Changes** when prompted (or the refresh icon in the Maven panel)
    - Wait for dependencies to download


---

## ▶️ How to Run

### Option 1: Run from IntelliJ IDEA (Easiest)

1. Open the project in IntelliJ IDEA
2. Navigate to `src/main/java/com/smartshopper/SmartShopperApp.java`
3. Right-click on the file and select **Run 'SmartShopperApp.main()'**
4. Or click the green play button (▶️) next to the class name

### Option 2: Run via Maven

1. Open the **Maven** panel (View → Tool Windows → Maven)
2. Expand: **SmartShopper** → **Plugins** → **javafx**
3. Double-click **javafx:run**

### Option 3: Run from Command Line

```bash
mvn clean javafx:run
```

### Option 4: Build Executable JAR

```bash
mvn clean package
java -jar target/SmartShopper-1.0-SNAPSHOT.jar
```

---

## 📖 Usage Guide

### Adding a New Item

1. Click the **➕ Add Item** button
2. Fill in the item details:
    - **Name**: Product name (e.g., "Milk")
    - **Quantity**: Number of units (e.g., 2)
    - **Category**: Select from dropdown (Dairy, Fruits, etc.)
    - **Price**: Price per unit in Ft (e.g., 500.00)
3. Click **Add**

### Editing an Item

1. Select an item from the table
2. Click **✏️ Edit Item**
3. Modify the details
4. Click **Save**

### Deleting an Item

1. Select an item from the table
2. Click **🗑️ Delete Item**
3. Confirm the deletion

### Marking as Purchased

1. Select an item from the table
2. Click **✓ Mark Purchased**
3. The item's status will toggle between purchased/not purchased

### Filtering Items

- Use the dropdown menu at the top to filter:
    - **All Items**: Show everything
    - **Purchased**: Show only purchased items
    - **Not Purchased**: Show only items still needed

### Saving Your List

- The list **auto-saves** when you close the application
- You can also click **💾 Save List** to manually save anytime

---

## 📁 Project Structure

```
SmartShopper/
├── src/
│   └── main/
│       └── java/
│           ├── module-info.java              # Java module configuration
│           └── com/
│               └── smartshopper/
│                   ├── SmartShopperApp.java  # Main application & GUI
│                   ├── model/
│                   │   ├── Item.java         # Item data model
│                   │   └── ShoppingList.java # Shopping list manager
│                   └── storage/
│                       └── StorageManager.java # File I/O operations
├── pom.xml                                   # Maven configuration
├── shopping_list.txt                         # Data file (auto-created)
└── README.md                                 # This file
```
---

##  Testing

### Running Unit Tests

```bash
mvn test
```

### Test Coverage

- Unit tests for `Item` class
- Unit tests for `ShoppingList` class
- Integration tests for `StorageManager`

*(Tests to be implemented as part of the project requirements)*

---

## Troubleshooting

### Problem: Application won't start

**Solution:**
- Check that Java 11+ is installed: `java -version`
- Reload Maven project: Right-click `pom.xml` → Maven → Reload Project
- Clean and rebuild: `mvn clean install`

### Problem: "Module not found" error

**Solution:**
- Verify `module-info.java` is correctly configured
- Check that all packages are properly named
- Ensure `pom.xml` has correct module path

### Problem: Number format error with prices

**Solution:**
- Use dot (`.`) instead of comma (`,`) for decimal separator
- Example: `500.00` not `500,00`
- The latest version handles both formats automatically

### Problem: Data not persisting

**Solution:**
- Check write permissions in project directory
- Click the **💾 Save List** button manually

---

## 📄 License

This project is licensed under the MIT License. See [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

**Rahma Nouri**
- Software Technology Student
- University of Dunaújváros