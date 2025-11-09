package com.smartshopper.model;

import java.time.LocalDate;

public class Item {
    private String name;
    private int quantity;
    private String category;
    private double price;
    private String unit; // "per kg" or "per piece"
    private boolean purchased;
    private LocalDate dateAdded;

    public Item(String name, int quantity, String category, double price, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.category = category;
        this.price = price;
        this.unit = unit;
        this.purchased = false;
        this.dateAdded = LocalDate.now();
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isPurchased() {
        return purchased;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public String getUnit() {
        return unit;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setPurchased(boolean purchased) {
        this.purchased = purchased;
    }

    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }

    public double getTotalPrice() {
        return quantity * price;
    }

    @Override
    public String toString() {
        return String.format("%s (x%d) - %s - %.2f Ft/%s - %s",
                name, quantity, category, price, unit, purchased ? "Purchased" : "Not Purchased");
    }
}