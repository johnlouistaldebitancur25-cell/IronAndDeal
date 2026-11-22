package com.ironanddeal.model;

public class PowerTool extends Product {
    // 2. Inheritance: Extra private field specific to this category
    private int wattage;

    // Constructor using super() to call the Parent's constructor
    public PowerTool(String id, String name, double unitPrice, int quantity, int reorderLevel, int wattage) {
        super(id, name, unitPrice, quantity, reorderLevel);
        this.wattage = validateWattage(wattage);
    }

    // Getter for the extra field
    public int getWattage() {
        return wattage;
    }

    // Setter with validation
    public void setWattage(int wattage) {
        this.wattage = validateWattage(wattage);
    }

    private int validateWattage(int wattage) {
        if (wattage < 0) {
            throw new IllegalArgumentException("Wattage cannot be negative.");
        }
        return wattage;
    }

    // 3. Polymorphism: Override the first abstract method
    @Override
    public String getCategoryDetails() {
        return wattage + "W Motor";
    }

    // 3. Polymorphism: Override the second abstract method
    @Override
    public double calculateValue() {
        // Power tools usually have a higher markup (20%)
        return getUnitPrice() * 1.2;
    }
}