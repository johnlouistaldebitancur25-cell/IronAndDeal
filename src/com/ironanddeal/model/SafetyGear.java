package com.ironanddeal.model;

public class SafetyGear extends Product {
    // Extra field specific to Safety Gear
    private String certification;

    public SafetyGear(String id, String name, double unitPrice, int quantity, int reorderLevel, String certification) {
        super(id, name, unitPrice, quantity, reorderLevel);
        this.certification = validateCertification(certification);
    }

    public String getCertification() {
        return certification;
    }

    public void setCertification(String certification) {
        this.certification = validateCertification(certification);
    }

    private String validateCertification(String certification) {
        if (certification == null || certification.trim().isEmpty()) {
            throw new IllegalArgumentException("Certification cannot be empty.");
        }
        return certification.trim();
    }

    @Override
    public String getCategoryDetails() {
        return certification + " Certified";
    }

    @Override
    public double calculateValue() {
        // Safety gear has the lowest markup (5%) — sold on volume
        return getUnitPrice() * 1.05;
    }

    @Override
    public void setCategoryDetails(String details) {
        this.certification = validateCertification(details);
    }

    @Override
    public String getCategoryName() { return "Safety Gear"; }

}