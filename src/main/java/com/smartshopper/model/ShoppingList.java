package com.smartshopper.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ShoppingList {
    private List<Item> items;
    private String ownerName;
    private LocalDate lastModified;

    public ShoppingList(String ownerName) {
        this.items = new ArrayList<>();
        this.ownerName = ownerName;
        this.lastModified = LocalDate.now();
    }

    public void addItem(Item item) {
        items.add(item);
        updateLastModified();
    }

    public void removeItem(Item item) {
        items.remove(item);
        updateLastModified();
    }

    public void updateItem(int index, Item newItem) {
        if (index >= 0 && index < items.size()) {
            items.set(index, newItem);
            updateLastModified();
        }
    }

    public List<Item> getItems() {
        return items;
    }

    public List<Item> filterByCategory(String category) {
        return items.stream()
                .filter(item -> item.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<Item> filterByPurchaseStatus(boolean purchased) {
        return items.stream()
                .filter(item -> item.isPurchased() == purchased)
                .collect(Collectors.toList());
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public LocalDate getLastModified() {
        return lastModified;
    }

    private void updateLastModified() {
        this.lastModified = LocalDate.now();
    }

    public double getTotalCost() {
        return items.stream()
                .mapToDouble(Item::getTotalPrice)
                .sum();
    }

    public double getUnpurchasedCost() {
        return items.stream()
                .filter(item -> !item.isPurchased())
                .mapToDouble(Item::getTotalPrice)
                .sum();
    }
}