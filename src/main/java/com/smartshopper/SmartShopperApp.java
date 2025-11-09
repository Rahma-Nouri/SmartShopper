package com.smartshopper;

import com.smartshopper.model.Item;
import com.smartshopper.model.ShoppingList;
import com.smartshopper.storage.DatabaseManager;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SmartShopperApp extends Application {
    private ShoppingList shoppingList;
    private ObservableList<Item> itemObservableList;
    private TableView<Item> tableView;
    private Label totalCostLabel;
    private Label unpurchasedCostLabel;
    private ComboBox<String> filterComboBox;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() {
        // Initialize database connection
        DatabaseManager.initialize();
    }

    @Override
    public void start(Stage primaryStage) {
        shoppingList = DatabaseManager.loadShoppingList();
        itemObservableList = FXCollections.observableArrayList(shoppingList.getItems());

        primaryStage.setTitle("SmartShopper - Shopping List Manager");

        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(15));

        // Top section - Title and filters
        VBox topSection = createTopSection();
        mainLayout.setTop(topSection);

        // Center - Table
        tableView = createTableView();
        mainLayout.setCenter(tableView);

        // Right - Action buttons
        VBox rightPanel = createRightPanel();
        mainLayout.setRight(rightPanel);

        // Bottom - Cost summary
        HBox bottomSection = createBottomSection();
        mainLayout.setBottom(bottomSection);

        Scene scene = new Scene(mainLayout, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        primaryStage.setOnCloseRequest(e -> {
            DatabaseManager.saveShoppingList(shoppingList);
            DatabaseManager.close();
        });
    }

    private VBox createTopSection() {
        VBox topSection = new VBox(10);
        topSection.setPadding(new Insets(0, 0, 15, 0));

        Label titleLabel = new Label("🛒 SmartShopper");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        Label filterLabel = new Label("Filter:");
        filterComboBox = new ComboBox<>();
        filterComboBox.getItems().addAll("All Items", "Purchased", "Not Purchased");
        filterComboBox.setValue("All Items");
        filterComboBox.setOnAction(e -> applyFilter());
        filterBox.getChildren().addAll(filterLabel, filterComboBox);

        topSection.getChildren().addAll(titleLabel, filterBox);
        return topSection;
    }

    private TableView<Item> createTableView() {
        TableView<Item> table = new TableView<>();
        table.setItems(itemObservableList);

        TableColumn<Item, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);

        TableColumn<Item, Integer> quantityCol = new TableColumn<>("Quantity");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityCol.setPrefWidth(80);

        TableColumn<Item, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryCol.setPrefWidth(120);

        TableColumn<Item, Double> priceCol = new TableColumn<>("Price (Ft)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(100);

        TableColumn<Item, String> unitCol = new TableColumn<>("Unit");
        unitCol.setCellValueFactory(new PropertyValueFactory<>("unit"));
        unitCol.setPrefWidth(80);

        TableColumn<Item, Double> totalCol = new TableColumn<>("Total (Ft)");
        totalCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getTotalPrice()).asObject());
        totalCol.setPrefWidth(100);

        TableColumn<Item, Boolean> purchasedCol = new TableColumn<>("Purchased");
        purchasedCol.setCellValueFactory(new PropertyValueFactory<>("purchased"));
        purchasedCol.setPrefWidth(100);

        table.getColumns().addAll(nameCol, quantityCol, categoryCol, priceCol, unitCol, totalCol, purchasedCol);
        return table;
    }

    private VBox createRightPanel() {
        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(0, 0, 0, 15));
        rightPanel.setPrefWidth(180);

        Button addButton = new Button("➕ Add Item");
        addButton.setPrefWidth(160);
        addButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        addButton.setOnAction(e -> showAddItemDialog());

        Button editButton = new Button("✏️ Edit Item");
        editButton.setPrefWidth(160);
        editButton.setOnAction(e -> showEditItemDialog());

        Button deleteButton = new Button("🗑️ Delete Item");
        deleteButton.setPrefWidth(160);
        deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteButton.setOnAction(e -> deleteSelectedItem());

        Button markPurchasedButton = new Button("✓ Mark Purchased");
        markPurchasedButton.setPrefWidth(160);
        markPurchasedButton.setOnAction(e -> markAsPurchased());

        Button saveButton = new Button("💾 Save to DB");
        saveButton.setPrefWidth(160);
        saveButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        saveButton.setOnAction(e -> {
            DatabaseManager.saveShoppingList(shoppingList);
            showAlert("Success", "Shopping list saved to database!", Alert.AlertType.INFORMATION);
        });

        Button statsButton = new Button("📊 Statistics");
        statsButton.setPrefWidth(160);
        statsButton.setOnAction(e -> showStatistics());

        rightPanel.getChildren().addAll(addButton, editButton, deleteButton, markPurchasedButton,
                new Separator(), saveButton, statsButton);
        return rightPanel;
    }

    private HBox createBottomSection() {
        HBox bottomSection = new HBox(30);
        bottomSection.setPadding(new Insets(15, 0, 0, 0));
        bottomSection.setAlignment(Pos.CENTER_LEFT);

        totalCostLabel = new Label("Total Cost: 0.00 Ft");
        totalCostLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        unpurchasedCostLabel = new Label("Unpurchased Cost: 0.00 Ft");
        unpurchasedCostLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Label dbLabel = new Label("💾 Database: SQLite");
        dbLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: green;");

        bottomSection.getChildren().addAll(totalCostLabel, unpurchasedCostLabel, dbLabel);
        updateCostLabels();
        return bottomSection;
    }

    private void showAddItemDialog() {
        Dialog<Item> dialog = new Dialog<>();
        dialog.setTitle("Add New Item");
        dialog.setHeaderText("Enter item details:");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("Milk");
        TextField quantityField = new TextField();
        quantityField.setPromptText("2");
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Dairy", "Fruits", "Vegetables", "Meat", "Bakery", "Beverages", "Other");
        categoryCombo.setValue("Other");
        TextField priceField = new TextField();
        priceField.setPromptText("500.00");
        ComboBox<String> unitCombo = new ComboBox<>();
        unitCombo.getItems().addAll("per piece", "per kg", "per liter", "per box", "per pack");
        unitCombo.setValue("per piece");

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Quantity:"), 0, 1);
        grid.add(quantityField, 1, 1);
        grid.add(new Label("Category:"), 0, 2);
        grid.add(categoryCombo, 1, 2);
        grid.add(new Label("Price (Ft):"), 0, 3);
        grid.add(priceField, 1, 3);
        grid.add(new Label("Unit:"), 0, 4);
        grid.add(unitCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    String name = nameField.getText().trim();
                    int quantity = Integer.parseInt(quantityField.getText().trim());
                    String category = categoryCombo.getValue();
                    // Handle both comma and dot decimal separators
                    String priceStr = priceField.getText().trim().replace(",", ".");
                    double price = Double.parseDouble(priceStr);
                    String unit = unitCombo.getValue();

                    if (name.isEmpty()) {
                        showAlert("Error", "Name cannot be empty!", Alert.AlertType.ERROR);
                        return null;
                    }

                    return new Item(name, quantity, category, price, unit);
                } catch (NumberFormatException e) {
                    showAlert("Error", "Please enter valid numbers for quantity and price!", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(item -> {
            shoppingList.addItem(item);
            itemObservableList.add(item);
            updateCostLabels();
        });
    }

    private void showEditItemDialog() {
        Item selectedItem = tableView.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to edit!", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Item> dialog = new Dialog<>();
        dialog.setTitle("Edit Item");
        dialog.setHeaderText("Edit item details:");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField(selectedItem.getName());
        TextField quantityField = new TextField(String.valueOf(selectedItem.getQuantity()));
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Dairy", "Fruits", "Vegetables", "Meat", "Bakery", "Beverages", "Other");
        categoryCombo.setValue(selectedItem.getCategory());
        TextField priceField = new TextField(String.valueOf(selectedItem.getPrice()));
        ComboBox<String> unitCombo = new ComboBox<>();
        unitCombo.getItems().addAll("per piece", "per kg", "per liter", "per box", "per pack");
        unitCombo.setValue(selectedItem.getUnit());

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Quantity:"), 0, 1);
        grid.add(quantityField, 1, 1);
        grid.add(new Label("Category:"), 0, 2);
        grid.add(categoryCombo, 1, 2);
        grid.add(new Label("Price (Ft):"), 0, 3);
        grid.add(priceField, 1, 3);
        grid.add(new Label("Unit:"), 0, 4);
        grid.add(unitCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    selectedItem.setName(nameField.getText().trim());
                    selectedItem.setQuantity(Integer.parseInt(quantityField.getText().trim()));
                    selectedItem.setCategory(categoryCombo.getValue());
                    String priceStr = priceField.getText().trim().replace(",", ".");
                    selectedItem.setPrice(Double.parseDouble(priceStr));
                    selectedItem.setUnit(unitCombo.getValue());
                    return selectedItem;
                } catch (NumberFormatException e) {
                    showAlert("Error", "Please enter valid numbers!", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(item -> {
            tableView.refresh();
            updateCostLabels();
        });
    }

    private void deleteSelectedItem() {
        Item selectedItem = tableView.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to delete!", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Deletion");
        confirmAlert.setHeaderText("Delete Item");
        confirmAlert.setContentText("Are you sure you want to delete: " + selectedItem.getName() + "?");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                shoppingList.removeItem(selectedItem);
                itemObservableList.remove(selectedItem);
                updateCostLabels();
            }
        });
    }

    private void markAsPurchased() {
        Item selectedItem = tableView.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to mark as purchased!", Alert.AlertType.WARNING);
            return;
        }

        selectedItem.setPurchased(!selectedItem.isPurchased());
        tableView.refresh();
        updateCostLabels();
    }

    private void applyFilter() {
        String filter = filterComboBox.getValue();
        if ("All Items".equals(filter)) {
            itemObservableList.setAll(shoppingList.getItems());
        } else if ("Purchased".equals(filter)) {
            itemObservableList.setAll(shoppingList.filterByPurchaseStatus(true));
        } else if ("Not Purchased".equals(filter)) {
            itemObservableList.setAll(shoppingList.filterByPurchaseStatus(false));
        }
    }

    private void updateCostLabels() {
        totalCostLabel.setText(String.format("Total Cost: %.2f Ft", shoppingList.getTotalCost()));
        unpurchasedCostLabel.setText(String.format("Unpurchased Cost: %.2f Ft", shoppingList.getUnpurchasedCost()));
    }

    private void showStatistics() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Shopping Statistics");
        alert.setHeaderText("Current Shopping List Statistics");

        String stats = String.format("""
            Total Items: %d
            Purchased Items: %d
            Remaining Items: %d
            
            Total Cost: %.2f Ft
            Unpurchased Cost: %.2f Ft
            Savings (Purchased): %.2f Ft
            
            Owner: %s
            Last Modified: %s
            """,
                shoppingList.getItems().size(),
                shoppingList.filterByPurchaseStatus(true).size(),
                shoppingList.filterByPurchaseStatus(false).size(),
                shoppingList.getTotalCost(),
                shoppingList.getUnpurchasedCost(),
                shoppingList.getTotalCost() - shoppingList.getUnpurchasedCost(),
                shoppingList.getOwnerName(),
                shoppingList.getLastModified()
        );

        alert.setContentText(stats);
        alert.showAndWait();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}