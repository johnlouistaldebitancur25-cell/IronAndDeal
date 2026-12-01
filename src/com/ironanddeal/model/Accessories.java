package com.ironanddeal.model;

public class Accessories extends Product {
    // Extra field specific to Accessories
    private String compatibility;

    public Accessories(String id, String name, double unitPrice, int quantity, int reorderLevel, String compatibility) {
        super(id, name, unitPrice, quantity, reorderLevel);
        this.compatibility = validateCompatibility(compatibility);
    }

    public String getCompatibility() {
        return compatibility;
    }

    public void setCompatibility(String compatibility) {
        this.compatibility = validateCompatibility(compatibility);
    }

    private String validateCompatibility(String compatibility) {
        if (compatibility == null || compatibility.trim().isEmpty()) {
            throw new IllegalArgumentException("Compatibility cannot be empty.");
        }
        return compatibility.trim();
    }

    @Override
    public String getCategoryDetails() {
        return compatibility;
    }

    @Override
    public double calculateValue() {
        // Accessories usually have lower margins (5%)
        return getUnitPrice() * 1.05;
    }

    @Override
    public void setCategoryDetails(String details) {
        this.compatibility = validateCompatibility(details);
    }

    @Override
    public String getCategoryName() {
        return "Accessories";
    }

    @Override
    public double getRetailValue() {
        return calculateValue();
    }
}