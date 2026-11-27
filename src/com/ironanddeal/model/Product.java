package com.ironanddeal.model;

public abstract class Product implements Sellable {
    // 1. Abstraction: Private fields for core data
    private final String id;
    private String name;
    private double unitPrice;
    private int quantity;
    private int reorderLevel;

    // Constructor using super in subclasses later
    public Product(String id, String name, double unitPrice, int quantity, int reorderLevel) {
        // 4. Encapsulation: Validate input in the constructor
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }
        this.id = id;
        this.name = name.trim();
        this.unitPrice = validatePrice(unitPrice);
        this.quantity = validateQuantity(quantity);
        this.reorderLevel = validateReorder(reorderLevel);
    }

    // --- Getters & Setters with Validation ---

    public String getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) this.name = name.trim();
    }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) {
        this.unitPrice = validatePrice(unitPrice);
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = validateQuantity(quantity);
    }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = validateReorder(reorderLevel);
    }

    // --- Validation Helpers (Encapsulation) ---
    private double validatePrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        return price;
    }

    private int validateQuantity(int qty) {
        if (qty < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        return qty;
    }

    private int validateReorder(int level) {
        if (level < 0) throw new IllegalArgumentException("Reorder level cannot be negative.");
        return level;
    }

    // 1. Abstraction: Two Abstract Methods
    // These force every subclass to define its own specific behavior
    public abstract String getCategoryDetails();
    public abstract double calculateValue();
    public abstract String getCategoryName();

    // Shared Logic: Inventory Value
    public double getInventoryValue() {
        return unitPrice * quantity;
    }

    public void setCategoryDetails(String details) {
        // This will be overridden in subclasses to update wattage, material, etc.
        // For now, it's a placeholder.
    }

    // Helper for the Menu to display the "Core" info
    @Override
    public String toString() {
        return String.format("%-10s | %-20s | $%.2f | Qty: %d | Reorder: %d",
                id, name, unitPrice, quantity, reorderLevel);
    }

    @Override
    public double getRetailValue() {
        return calculateValue();
    }
}