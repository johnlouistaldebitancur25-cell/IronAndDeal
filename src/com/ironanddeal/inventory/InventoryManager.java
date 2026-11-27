package com.ironanddeal.inventory;

import com.ironanddeal.model.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.ironanddeal.exception.DuplicateIdException;
import com.ironanddeal.exception.InsufficientStockException;

public class InventoryManager {
    // Storage
    private final ArrayList<Product> products;
    private final ArrayList<StockTransaction> transactions;

    // Constructor
    public InventoryManager() {
        this.products = new ArrayList<>();
        this.transactions = new ArrayList<>();
    }

    // --- 1. CRUD Operations ---

    public boolean addProduct(Product product) {
        // Check for duplicate IDs
        if (findProductById(product.getId()) != null) {
            throw new DuplicateIdException("Product with ID " + product.getId() + " already exists.");
        }
        products.add(product);
        logTransaction("ADD", product.getId(), product.getQuantity());
        return true;
    }

    public Product findProductById(String id) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    public List<Product> searchByName(String name) {
        List<Product> results = new ArrayList<>();
        String lowerName = name.toLowerCase();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(lowerName)) {
                results.add(p);
            }
        }
        return results;
    }

    // --- Updated Update Method ---
    public boolean updateProduct(String id, String newName, double newPrice, int newQty, int newReorder, String categoryDetails) {
        Product p = findProductById(id);
        if (p == null) return false;

        p.setName(newName);
        p.setUnitPrice(newPrice);
        p.setQuantity(newQty);
        p.setReorderLevel(newReorder);

        // This calls the subclass's override to update wattage/material/etc.
        p.setCategoryDetails(categoryDetails);

        logTransaction("UPDATE", id, 0);
        return true;
    }

    public boolean deleteProduct(String id) {
        Product p = findProductById(id);
        if (p == null) return false;

        products.remove(p);
        logTransaction("DELETE", id, 0);
        return true;
    }

    // --- 2. Stock Operations ---

    public boolean stockIn(String id, int quantity) {
        Product p = findProductById(id);
        if (p == null) return false;

        p.setQuantity(p.getQuantity() + quantity);
        logTransaction("STOCK_IN", id, quantity);
        return true;
    }

    public boolean stockOut(String id, int quantity) {
        Product p = findProductById(id);
        if (p == null) return false;

        if (p.getQuantity() < quantity) {
            throw new InsufficientStockException("Not enough stock. Available: " + p.getQuantity());
        }

        p.setQuantity(p.getQuantity() - quantity);
        logTransaction("STOCK_OUT", id, quantity);
        return true;
    }

    // --- 3. Reporting & Sorting ---

    public List<Product> getAllProducts() {
        return new ArrayList<>(products); // Return a copy to prevent external modification
    }

    public List<StockTransaction> getTransactionHistory() {
        return new ArrayList<>(transactions);
    }

    // Sorting methods
    public void sortByName(boolean ascending) {
        Comparator<Product> comp = Comparator.comparing(Product::getName);
        if (!ascending) comp = comp.reversed();
        products.sort(comp);
    }

    public void sortByPrice(boolean ascending) {
        Comparator<Product> comp = Comparator.comparingDouble(Product::getUnitPrice);
        if (!ascending) comp = comp.reversed();
        products.sort(comp);
    }

    public void sortByQuantity(boolean ascending) {
        Comparator<Product> comp = Comparator.comparingInt(Product::getQuantity);
        if (!ascending) comp = comp.reversed();
        products.sort(comp);
    }

    // --- 4. The Recursive Method (Low Stock Alert) ---

    // This is a helper that builds a list of low-stock items
    public List<Product> getLowStockProducts() {
        List<Product> lowStockItems = new ArrayList<>();
        findLowStockRecursive(products, 0, lowStockItems);
        return lowStockItems;
    }

    private void findLowStockRecursive(ArrayList<Product> list, int index, List<Product> result) {
        // Base case
        if (index >= list.size()) {
            return;
        }

        // Logic
        Product current = list.get(index);
        if (current.getQuantity() <= current.getReorderLevel()) {
            result.add(current);
        }

        // Recursive step
        findLowStockRecursive(list, index + 1, result);
    }

    // --- 5. Transaction Logging ---

    private void logTransaction(String type, String productId, int quantity) {
        transactions.add(new StockTransaction(type, productId, quantity));
    }

    // --- Summary Report Logic ---
    public String getSummaryReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== INVENTORY SUMMARY ===\n");

        int totalUnits = 0;
        double totalValue = 0;
        double totalCalculatedValue = 0; // This uses calculateValue()

        // Use Maps to automatically group by category name
        java.util.Map<String, Integer> catCount = new java.util.LinkedHashMap<>();
        java.util.Map<String, Double> catValue = new java.util.LinkedHashMap<>();
        java.util.Map<String, Double> catCalculatedValue = new java.util.LinkedHashMap<>();

        for (Product p : products) {
            totalUnits += p.getQuantity();
            totalValue += p.getInventoryValue();
            totalCalculatedValue += p.getRetailValue(); // ✅ This silences the warning!

            // Pure Polymorphism: No instanceof, no switch
            String cat = p.getCategoryName();

            catCount.merge(cat, 1, Integer::sum);
            catValue.merge(cat, p.getInventoryValue(), Double::sum);
            catCalculatedValue.merge(cat, p.getRetailValue(), Double::sum); // ✅ Also uses it here!
        }

        report.append(String.format("Total Products: %d\n", products.size()));
        report.append(String.format("Total Units: %d\n", totalUnits));
        report.append(String.format("Total Inventory Value (Cost): $%.2f\n", totalValue));
        report.append(String.format("Total Inventory Value (Retail): $%.2f\n", totalCalculatedValue));

        report.append("\n--- Per Category ---\n");
        for (String cat : catCount.keySet()) {
            report.append(String.format("%s: %d items | Cost: $%.2f | Retail: $%.2f\n",
                    cat,
                    catCount.get(cat),
                    catValue.get(cat),
                    catCalculatedValue.get(cat)));
        }

        return report.toString();
    }
}