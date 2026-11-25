package com.ironanddeal.inventory;

import com.ironanddeal.model.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class InventoryManager {
    // Storage
    private ArrayList<Product> products;
    private ArrayList<StockTransaction> transactions;

    // Constructor
    public InventoryManager() {
        this.products = new ArrayList<>();
        this.transactions = new ArrayList<>();
    }

    // --- 1. CRUD Operations ---

    public boolean addProduct(Product product) {
        // Check for duplicate IDs
        if (findProductById(product.getId()) != null) {
            throw new IllegalArgumentException("Product with ID " + product.getId() + " already exists.");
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

    public boolean updateProduct(String id, String newName, double newPrice, int newQty, int newReorder, String newDetails) {
        Product p = findProductById(id);
        if (p == null) return false;

        p.setName(newName);
        p.setUnitPrice(newPrice);
        p.setQuantity(newQty);
        p.setReorderLevel(newReorder);

        // Note: For category-specific fields, you'd need to cast or use a generic setter
        // For now, the abstract methods handle the logic, but we might need a setter in Product
        // to update the specific category field if the user wants to change it.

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
            throw new IllegalArgumentException("Not enough stock. Available: " + p.getQuantity());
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
        Collections.sort(products, comp);
    }

    public void sortByPrice(boolean ascending) {
        Comparator<Product> comp = Comparator.comparingDouble(Product::getUnitPrice);
        if (!ascending) comp = comp.reversed();
        Collections.sort(products, comp);
    }

    public void sortByQuantity(boolean ascending) {
        Comparator<Product> comp = Comparator.comparingInt(Product::getQuantity);
        if (!ascending) comp = comp.reversed();
        Collections.sort(products, comp);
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
}