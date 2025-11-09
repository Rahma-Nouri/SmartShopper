package com.smartshopper.storage;

import com.smartshopper.model.Item;
import com.smartshopper.model.ShoppingList;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:smartshopper.db";
    private static Connection connection;

    // Initialize database connection and create tables
    public static void initialize() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
            System.out.println("Database initialized successfully!");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    // Create necessary tables
    private static void createTables() throws SQLException {
        String createShoppingListTable = """
            CREATE TABLE IF NOT EXISTS shopping_list (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_name TEXT NOT NULL,
                last_modified DATE NOT NULL
            )
            """;

        String createItemsTable = """
            CREATE TABLE IF NOT EXISTS items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                list_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                quantity INTEGER NOT NULL,
                category TEXT NOT NULL,
                price REAL NOT NULL,
                unit TEXT NOT NULL,
                purchased BOOLEAN NOT NULL,
                date_added DATE NOT NULL,
                FOREIGN KEY (list_id) REFERENCES shopping_list(id) ON DELETE CASCADE
            )
            """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createShoppingListTable);
            stmt.execute(createItemsTable);

            // Check if unit column exists, if not add it (for migration from old database)
            try {
                ResultSet rs = stmt.executeQuery("PRAGMA table_info(items)");
                boolean hasUnitColumn = false;
                while (rs.next()) {
                    String columnName = rs.getString("name");
                    if ("unit".equals(columnName)) {
                        hasUnitColumn = true;
                        break;
                    }
                }

                // Add unit column if it doesn't exist
                if (!hasUnitColumn) {
                    System.out.println("Adding 'unit' column to existing database...");
                    stmt.execute("ALTER TABLE items ADD COLUMN unit TEXT DEFAULT 'per piece'");
                    System.out.println("Database migrated successfully!");
                }
            } catch (SQLException e) {
                // Column already exists or other error, continue
                System.out.println("Database schema check completed.");
            }
        }
    }

    // Save shopping list to database
    public static void saveShoppingList(ShoppingList shoppingList) {
        try {
            // Delete existing data
            deleteAllData();

            // Insert shopping list
            String insertList = "INSERT INTO shopping_list (owner_name, last_modified) VALUES (?, ?)";
            int listId;

            try (PreparedStatement pstmt = connection.prepareStatement(insertList, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, shoppingList.getOwnerName());
                pstmt.setString(2, shoppingList.getLastModified().toString());
                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    listId = rs.getInt(1);
                } else {
                    throw new SQLException("Failed to get list ID");
                }
            }

            // Insert items
            String insertItem = "INSERT INTO items (list_id, name, quantity, category, price, unit, purchased, date_added) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = connection.prepareStatement(insertItem)) {
                for (Item item : shoppingList.getItems()) {
                    pstmt.setInt(1, listId);
                    pstmt.setString(2, item.getName());
                    pstmt.setInt(3, item.getQuantity());
                    pstmt.setString(4, item.getCategory());
                    pstmt.setDouble(5, item.getPrice());
                    pstmt.setString(6, item.getUnit());
                    pstmt.setBoolean(7, item.isPurchased());
                    pstmt.setString(8, item.getDateAdded().toString());
                    pstmt.executeUpdate();
                }
            }

            System.out.println("Shopping list saved to database successfully!");
        } catch (SQLException e) {
            System.err.println("Error saving shopping list: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Load shopping list from database
    public static ShoppingList loadShoppingList() {
        try {
            // Get shopping list info
            String selectList = "SELECT owner_name, last_modified FROM shopping_list ORDER BY id DESC LIMIT 1";
            String ownerName = "User";

            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(selectList)) {
                if (rs.next()) {
                    ownerName = rs.getString("owner_name");
                }
            }

            ShoppingList shoppingList = new ShoppingList(ownerName);

            // Get items
            String selectItems = """
                SELECT i.* FROM items i
                INNER JOIN shopping_list sl ON i.list_id = sl.id
                ORDER BY sl.id DESC, i.id
                """;

            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(selectItems)) {

                List<Item> items = new ArrayList<>();
                int lastListId = -1;

                while (rs.next()) {
                    int currentListId = rs.getInt("list_id");

                    // Only get items from the most recent list
                    if (lastListId == -1) {
                        lastListId = currentListId;
                    }

                    if (currentListId != lastListId) {
                        break;
                    }

                    String name = rs.getString("name");
                    int quantity = rs.getInt("quantity");
                    String category = rs.getString("category");
                    double price = rs.getDouble("price");
                    String unit = rs.getString("unit");
                    boolean purchased = rs.getBoolean("purchased");
                    LocalDate dateAdded = LocalDate.parse(rs.getString("date_added"));

                    Item item = new Item(name, quantity, category, price, unit);
                    item.setPurchased(purchased);
                    item.setDateAdded(dateAdded);
                    items.add(item);
                }

                // Add all items to shopping list
                for (Item item : items) {
                    shoppingList.addItem(item);
                }
            }

            System.out.println("Shopping list loaded from database successfully!");
            return shoppingList;

        } catch (SQLException e) {
            System.err.println("Error loading shopping list: " + e.getMessage());
            return new ShoppingList("User");
        }
    }

    // Delete all data (for clean save)
    private static void deleteAllData() throws SQLException {
        String deleteItems = "DELETE FROM items";
        String deleteList = "DELETE FROM shopping_list";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(deleteItems);
            stmt.execute(deleteList);
        }
    }

    // Get statistics
    public static void printStatistics(ShoppingList list) {
        System.out.println("\n=== Shopping List Statistics ===");
        System.out.println("Total Items: " + list.getItems().size());
        System.out.println("Purchased Items: " + list.filterByPurchaseStatus(true).size());
        System.out.println("Remaining Items: " + list.filterByPurchaseStatus(false).size());
        System.out.println("Total Cost: " + String.format("%.2f Ft", list.getTotalCost()));
        System.out.println("Unpurchased Cost: " + String.format("%.2f Ft", list.getUnpurchasedCost()));
        System.out.println("================================\n");
    }

    // Close database connection
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database: " + e.getMessage());
        }
    }

    // Clear all data (utility method)
    public static void clearAllData() {
        try {
            deleteAllData();
            System.out.println("All data cleared from database.");
        } catch (SQLException e) {
            System.err.println("Error clearing data: " + e.getMessage());
        }
    }

    // Get all shopping lists history (for future feature)
    public static List<ShoppingList> getShoppingHistory() {
        List<ShoppingList> history = new ArrayList<>();

        try {
            String selectLists = "SELECT id, owner_name, last_modified FROM shopping_list ORDER BY last_modified DESC";

            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(selectLists)) {

                while (rs.next()) {
                    int listId = rs.getInt("id");
                    String ownerName = rs.getString("owner_name");

                    ShoppingList list = new ShoppingList(ownerName);

                    // Get items for this list
                    String selectItems = "SELECT * FROM items WHERE list_id = ? ORDER BY id";
                    try (PreparedStatement pstmt = connection.prepareStatement(selectItems)) {
                        pstmt.setInt(1, listId);
                        ResultSet itemRs = pstmt.executeQuery();

                        while (itemRs.next()) {
                            String name = itemRs.getString("name");
                            int quantity = itemRs.getInt("quantity");
                            String category = itemRs.getString("category");
                            double price = itemRs.getDouble("price");
                            String unit = itemRs.getString("unit");
                            boolean purchased = itemRs.getBoolean("purchased");
                            LocalDate dateAdded = LocalDate.parse(itemRs.getString("date_added"));

                            Item item = new Item(name, quantity, category, price, unit);
                            item.setPurchased(purchased);
                            item.setDateAdded(dateAdded);
                            list.addItem(item);
                        }
                    }

                    history.add(list);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting shopping history: " + e.getMessage());
        }

        return history;
    }
}