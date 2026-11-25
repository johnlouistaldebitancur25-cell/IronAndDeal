package com.ironanddeal.model;

public class HandTool extends Product {
    // Extra field specific to HandTools
    private String material;

    // Constructor using super()
    public HandTool(String id, String name, double unitPrice, int quantity, int reorderLevel, String material) {
        super(id, name, unitPrice, quantity, reorderLevel);
        this.material = validateMaterial(material);
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = validateMaterial(material);
    }

    private String validateMaterial(String material) {
        if (material == null || material.trim().isEmpty()) {
            throw new IllegalArgumentException("Material cannot be empty.");
        }
        return material.trim();
    }

    // Polymorphism: Override Category Details
    @Override
    public String getCategoryDetails() {
        return material + " Material";
    }

    // Polymorphism: Override Value Calculation
    @Override
    public double calculateValue() {
        // Hand tools have a standard 10% markup
        return getUnitPrice() * 1.1;
    }

    @Override
    public void setCategoryDetails(String details) {
        this.material = validateMaterial(details);
    }

    @Override
    public String getCategoryName() { return "Hand Tools"; }

}