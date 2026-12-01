// project
package com.ironanddeal.inventory;
import com.ironanddeal.model.*;
// java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
// custom exceptions
import com.ironanddeal.exception.DuplicateIdException;
import com.ironanddeal.exception.InsufficientStockException;
// File IO for data persistence
import java.io.PrintWriter;
import java.io.File;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;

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

    // Data Persistence Section

    public void saveToCSV(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(filename)) {
            // Header row
            writer.println("id,name,price,quantity,reorder,categoryName,categoryValue");

            for (Product p : products) {
                // Escape commas in text fields by wrapping in quotes
                String name = "\"" + p.getName().replace("\"", "\"\"") + "\"";
                String catName = "\"" + p.getCategoryName().replace("\"", "\"\"") + "\"";
                String catVal = "\"" + p.getCategoryDetails().replace("\"", "\"\"") + "\"";

                writer.printf("%s,%s,%.2f,%d,%d,%s,%s%n",
                        p.getId(),
                        name,
                        p.getUnitPrice(),
                        p.getQuantity(),
                        p.getReorderLevel(),
                        catName,
                        catVal);
            }
        }
    }

    // private helper method for string cleaning
    private String cleanCSVField(String field) {
        return field.replaceAll("^\"|\"$", "");
    }

    public void loadFromCSV(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("No saved data found. Loading sample data.");
            return; // Caller should load samples if this returns empty
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; } // Skip header

                try {
                    // Split by comma, but respect quoted strings
                    String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                    String id = parts[0];

                    Product p = getP(parts, id);

                    if (p != null && findProductById(id) == null) {
                        products.add(p);
                    }
                } catch (Exception e) {
                    System.out.println("Skipping malformed line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    private Product getP(String[] parts, String id) {
        String name = cleanCSVField(parts[1]);
        double price = Double.parseDouble(parts[2]);
        int qty = Integer.parseInt(parts[3]);
        int reorder = Integer.parseInt(parts[4]);
        String catName = cleanCSVField(parts[5]);
        String catVal = cleanCSVField(parts[6]);

        return switch (catName) {
            case "Power Tools" -> new PowerTool(id, name, price, qty, reorder, Integer.parseInt(catVal));
            case "Hand Tools" -> new HandTool(id, name, price, qty, reorder, catVal);
            case "Accessories" -> new Accessories(id, name, price, qty, reorder, catVal);
            case "Safety Gear" -> new SafetyGear(id, name, price, qty, reorder, catVal);
            default -> null;
        };
    }

    // Report Export feature
    public void exportSummaryReport(String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            // Write the exact same string that the console report uses
            writer.print(getSummaryReport());
            System.out.println("Report exported successfully to: " + filename);
        } catch (IOException e) {
            System.out.println("Error exporting report: " + e.getMessage());
        }
    }

    // Undo Last Transaction
    public void undoLastTransaction() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions to undo.");
            return;
        }

        // Get the last transaction
        StockTransaction lastTx = transactions.getLast();

        // If it's already an undo, we can't undo it further
        if (lastTx.getType().equals("UNDO")) {
            System.out.println("Cannot undo an undo.");
            return;
        }

        Product p = findProductById(lastTx.getProductId());
        if (p == null) {
            System.out.println("Error: Product not found for undo.");
            return;
        }

        // Reverse the action
        try {
            if (lastTx.getType().equals("STOCK_OUT")) {
                // If we took stock out, we put it back in
                stockIn(lastTx.getProductId(), lastTx.getQuantity());
                System.out.println("Undid STOCK_OUT for " + p.getName() + ". Stock returned.");
            } else if (lastTx.getType().equals("STOCK_IN")) {
                // If we put stock in, we take it out
                stockOut(lastTx.getProductId(), lastTx.getQuantity());
                System.out.println("Undid STOCK_IN for " + p.getName() + ". Stock removed.");
            } else {
                System.out.println("Cannot undo " + lastTx.getType() + " transactions.");
            }
        } catch (Exception e) {
            System.out.println("Undo failed: " + e.getMessage());
        }
    }

    // Advanced Search and Filters
    public List<Product> filterProducts(String category, double minPrice, double maxPrice, String stockStatus) {
        List<Product> results = new ArrayList<>();

        for (Product p : products) {
            // Filter by Category
            if (category != null && !category.isEmpty()) {
                if (!p.getCategoryName().equalsIgnoreCase(category)) {
                    continue;
                }
            }

            // Filter by Price Range
            if (minPrice > 0 || maxPrice < p.getUnitPrice()) {
                if (p.getUnitPrice() < minPrice || p.getUnitPrice() > maxPrice) {
                    continue;
                }
            }

            // Filter by Stock Status
            if (stockStatus != null && !stockStatus.isEmpty()) {
                boolean isLow = p.getQuantity() <= p.getReorderLevel();
                boolean isOutOf = p.getQuantity() == 0;

                switch (stockStatus.toLowerCase()) {
                    case "low":
                        if (!isLow) continue;
                        break;
                    case "out":
                        if (!isOutOf) continue;
                        break;
                    case "in-stock":
                        if (isOutOf || isLow) continue;
                        break;
                    default:
                        continue;
                }
            }

            results.add(p);
        }

        return results;
    }
}