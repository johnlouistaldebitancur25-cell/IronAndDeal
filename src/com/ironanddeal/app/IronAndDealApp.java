package com.ironanddeal.app;

import com.ironanddeal.exception.DuplicateIdException;
import com.ironanddeal.exception.InsufficientStockException;
import com.ironanddeal.inventory.InventoryManager;
import com.ironanddeal.model.*;

import java.io.IOException;
import java.util.Scanner;

public class IronAndDealApp {
    private static final InventoryManager manager = new InventoryManager();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        manager.loadFromCSV("products.csv");
        if (manager.getAllProducts().isEmpty()) {
            loadSampleData();
        }

        int choice;
        do {
            System.out.println(MENU_TEXT);
            choice = getValidInt("Select an option: ");

            try {
                switch (choice) {
                    case 1: addProduct(); break;
                    case 2: viewAllProducts(); break;
                    case 3: searchProduct(); break;
                    case 4: stockMovement(); break;
                    case 5: showLowStock(); break;
                    case 6: showSummary(); break;
                    case 7: showHistory(); break;
                    case 8: updateProduct(); break;
                    case 9: deleteProduct(); break;
                    case 10: sortProducts(); break;
                    case 11: exportReport(); break;
                    case 12: undoTransaction(); break;
                    case 13: filterProducts(); break;
                    case 0:
                        try {
                            manager.saveToCSV("products.csv");
                            System.out.println("Saving data... Goodbye!");
                        } catch (IOException e) {
                            System.out.println("Could not save: " + e.getMessage());
                        }
                        break;
                    default:
                        System.out.println("Invalid option. Try again.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 0);
    }

    // --- Text Block for Menu ---
    private static final String MENU_TEXT = """
        ========================================
             IRON & DEAL INVENTORY SYSTEM
        ========================================
        1. Add Product
        2. View All Products
        3. Search Product
        4. Stock In / Stock Out
        5. Low Stock Alerts
        6. Summary Report
        7. Transaction History
        8. Update Product
        9. Delete Product
        10. Sort Products
        11. Export Summary Report
        12. Undo Last Transaction
        13. Advanced Search and Filters
        0. Exit
        ========================================
        """;

    // --- Input Validation Helpers ---

    private static int getValidInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int val = scanner.nextInt();
                scanner.nextLine(); // Consume trailing newline
                return val;
            } else {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // Clear bad input
            }
        }
    }

    private static double getValidDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextDouble()) {
                double val = scanner.nextDouble();
                scanner.nextLine(); // Consume trailing newline
                return val;
            } else {
                System.out.println("Invalid input. Please enter a price.");
                scanner.nextLine(); // Clear bad input
            }
        }
    }

    private static String getValidString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    // --- CLI Formatting Helper (Preserves raw values for CSV persistence) ---

    private static String formatCategoryDetails(Product p) {
        return switch (p) {
            case PowerTool pt -> pt.getCategoryDetails() + "W motor";
            case HandTool ht -> "Material: " + ht.getCategoryDetails();
            case Accessories ac -> "Compatibility: " + ac.getCategoryDetails();
            case SafetyGear sg -> "Certification: " + sg.getCategoryDetails();
            default -> p.getCategoryDetails();
        };
    }

    // --- Feature Implementations ---

    private static void addProduct() {
        System.out.println("\n--- ADD PRODUCT ---");
        String id = getValidString("Enter ID: ");
        String name = getValidString("Enter Name: ");
        double price = getValidDouble("Enter Price: ");
        int qty = getValidInt("Enter Quantity: ");
        int reorder = getValidInt("Enter Reorder Level: ");

        System.out.println("""
            Choose Category:
            1. Power Tool
            2. Hand Tool
            3. Accessories
            4. Safety Gear
            """);

        try {
            int catChoice = getValidInt("Category: ");

            Product p;
            switch (catChoice) {
                case 1:
                    int wattage = getValidInt("Enter Wattage: ");
                    p = new PowerTool(id, name, price, qty, reorder, wattage);
                    System.out.println("Added: " + ((PowerTool) p).getWattage() + "W motor " + name);
                    break;
                case 2:
                    String material = getValidString("Enter Material: ");
                    p = new HandTool(id, name, price, qty, reorder, material);
                    System.out.println("Added: Material: " + ((HandTool) p).getMaterial() + " " + name);
                    break;
                case 3:
                    String compat = getValidString("Enter Compatibility: ");
                    p = new Accessories(id, name, price, qty, reorder, compat);
                    System.out.println("Added: Compatibility: " + ((Accessories) p).getCompatibility() + " " + name);
                    break;
                case 4:
                    String cert = getValidString("Enter Certification: ");
                    p = new SafetyGear(id, name, price, qty, reorder, cert);
                    System.out.println("Added: Certification: " + ((SafetyGear) p).getCertification() + " " + name);
                    break;
                default:
                    System.out.println("Invalid category.");
                    return;
            }

            boolean success = manager.addProduct(p);
            if (success) {
                System.out.println("Product added successfully!");
            } else {
                System.out.println("Failed to add product.");
            }
        } catch (DuplicateIdException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewAllProducts() {
        System.out.println("\n--- ALL PRODUCTS ---");
        for (Product p : manager.getAllProducts()) {
            System.out.printf("%-10s | %-20s | $%.2f | Qty: %d | %s (%s)%n",
                    p.getId(), p.getName(), p.getUnitPrice(), p.getQuantity(),
                    p.getCategoryName(), formatCategoryDetails(p));
        }
    }

    private static void searchProduct() {
        String term = getValidString("Search by name: ");
        var results = manager.searchByName(term);
        if (results.isEmpty()) {
            System.out.println("No products found.");
        } else {
            results.forEach(p -> System.out.println(p + " | " + formatCategoryDetails(p)));
        }
    }

    private static void stockMovement() {
        String id = getValidString("Enter Product ID: ");
        int type = getValidInt("1. Stock In | 2. Stock Out: ");
        int qty = getValidInt("Quantity: ");

        try {
            boolean success;
            if (type == 1) {
                success = manager.stockIn(id, qty);
            } else {
                success = manager.stockOut(id, qty);
            }

            if (success) {
                System.out.println("Stock updated successfully.");
            } else {
                System.out.println("Error: Product not found.");
            }
        } catch (InsufficientStockException e) {
            System.out.println("Stock movement failed: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
        }
    }

    private static void showLowStock() {
        var lowStock = manager.getLowStockProducts();
        if (lowStock.isEmpty()) {
            System.out.println("All stock levels are healthy.");
        } else {
            lowStock.forEach(p -> System.out.println("LOW STOCK: " + p.getName() + " (" + formatCategoryDetails(p) + ")"));
        }
    }

    private static void showSummary() {
        System.out.println(manager.getSummaryReport());
    }

    private static void showHistory() {
        System.out.println("\n--- TRANSACTION HISTORY ---");
        for (StockTransaction t : manager.getTransactionHistory()) {
            System.out.printf("%-20s | %-10s | %-8s | Qty: %d%n",
                    t.getTimestamp(),
                    t.getType(),
                    t.getProductId(),
                    t.getQuantity());
        }
    }

    private static void loadSampleData() {
        manager.addProduct(new PowerTool("PT-01", "Circular Saw", 150.00, 10, 5, 1500));
        manager.addProduct(new PowerTool("PT-02", "Cordless Drill", 90.00, 15, 5, 18));
        manager.addProduct(new HandTool("HT-01", "Chisel Set", 45.00, 20, 10, "High-Carbon Steel"));
        manager.addProduct(new HandTool("HT-02", "Tape Measure", 12.00, 50, 10, "Stainless Steel"));
        manager.addProduct(new Accessories("AC-01", "Saw Blade", 25.00, 30, 15, "7-inch Circular"));
        manager.addProduct(new Accessories("AC-02", "Drill Bits", 15.00, 40, 20, "1/4\" Hex Shank"));
        manager.addProduct(new SafetyGear("SG-01", "Safety Goggles", 10.00, 100, 20, "ANSI Z87.1"));
        manager.addProduct(new SafetyGear("SG-02", "Ear Plugs", 5.00, 200, 50, "NRR 30"));
    }

    private static void updateProduct() {
        System.out.println("\n--- UPDATE PRODUCT ---");
        String id = getValidString("Enter Product ID to update: ");

        Product p = manager.findProductById(id);
        if (p == null) {
            System.out.println("Error: Product not found.");
            return;
        }

        System.out.println("Current: " + p + " | " + formatCategoryDetails(p));
        System.out.println("(Press Enter to keep current value)\n");

        System.out.print("New Name [" + p.getName() + "]: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = p.getName();

        double price = getValidDouble("New Price [" + p.getUnitPrice() + "]: ");
        int qty = getValidInt("New Quantity [" + p.getQuantity() + "]: ");
        int reorder = getValidInt("New Reorder Level [" + p.getReorderLevel() + "]: ");

        try {
            switch (p) {
                case PowerTool pt -> {
                    int wattage = getValidInt("New Wattage [" + pt.getWattage() + "]: ");
                    if (wattage >= 0) {
                        pt.setWattage(wattage);
                    }
                }
                case HandTool ht -> {
                    String material = getValidString("New Material [" + ht.getMaterial() + "]: ");
                    if (!material.trim().isEmpty()) {
                        ht.setMaterial(material);
                    }
                }
                case Accessories ac -> {
                    String compat = getValidString("New Compatibility [" + ac.getCompatibility() + "]: ");
                    if (!compat.trim().isEmpty()) {
                        ac.setCompatibility(compat);
                    }
                }
                case SafetyGear sg -> {
                    String cert = getValidString("New Certification [" + sg.getCertification() + "]: ");
                    if (!cert.trim().isEmpty()) {
                        sg.setCertification(cert);
                    }
                }
                default -> throw new IllegalStateException("Unexpected value: " + p);
            }
        } catch (Exception e) {
            System.out.println("Error updating category details: " + e.getMessage());
            return;
        }

        try {
            boolean success = manager.updateProduct(id, name, price, qty, reorder, p.getCategoryDetails());
            if (success) {
                System.out.println("Product updated successfully!");
                System.out.println("Updated: " + p + " | " + formatCategoryDetails(p));
            } else {
                System.out.println("Error: Product not found.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Update failed: " + e.getMessage());
        }
    }

    private static void deleteProduct() {
        System.out.println("\n--- DELETE PRODUCT ---");
        String id = getValidString("Enter Product ID to delete: ");

        Product p = manager.findProductById(id);
        if (p == null) {
            System.out.println("Error: Product not found.");
            return;
        }

        System.out.println("You are about to delete: " + p + " | " + formatCategoryDetails(p));
        String confirm = getValidString("Are you sure? (Y/N): ");

        if (confirm.equalsIgnoreCase("Y")) {
            boolean success = manager.deleteProduct(id);
            if (success) {
                System.out.println("Product deleted successfully.");
            } else {
                System.out.println("Error: Product not found.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static void sortProducts() {
        System.out.println("""
            Sort by:
            1. Name
            2. Price
            3. Quantity
            """);
        int field = getValidInt("Choose field: ");
        int order = getValidInt("1. Ascending | 2. Descending: ");
        boolean ascending = (order == 1);

        switch (field) {
            case 1: manager.sortByName(ascending); break;
            case 2: manager.sortByPrice(ascending); break;
            case 3: manager.sortByQuantity(ascending); break;
            default: System.out.println("Invalid option."); return;
        }
        System.out.println("Products sorted.\n");
        viewAllProducts();
    }

    private static void exportReport() {
        System.out.println("\n--- EXPORT REPORT ---");
        String filename = getValidString("Enter filename (e.g., report.txt): ");
        manager.exportSummaryReport(filename);
    }

    private static void undoTransaction() {
        System.out.println("\n--- UNDO LAST TRANSACTION ---");
        manager.undoLastTransaction();
    }

    private static void filterProducts() {
        System.out.println("\n--- ADVANCED SEARCH / FILTER ---");
        System.out.print("Category (leave empty for all): ");
        String category = scanner.nextLine().trim();
        double minPrice = getValidDouble("Min Price (0 for none): ");
        double maxPrice = getValidDouble("Max Price (999999 for none): ");
        System.out.println("""
            Stock Status:
            1. Low Stock
            2. Out of Stock
            3. In Stock
            """);
        int stockChoice = getValidInt("Choose status (0 for none): ");
        String stockStatus = switch (stockChoice) {
            case 1 -> "Low";
            case 2 -> "Out";
            case 3 -> "In-Stock";
            default -> "";
        };

        var results = manager.filterProducts(category.isEmpty() ? null : category, minPrice, maxPrice, stockStatus);

        if (results.isEmpty()) {
            System.out.println("No products match your filters.");
        } else {
            System.out.println("\n--- MATCHED PRODUCTS ---");
            for (Product p : results) {
                System.out.printf("%-10s | %-20s | $%.2f | Qty: %d | %s (%s)%n",
                        p.getId(), p.getName(), p.getUnitPrice(), p.getQuantity(),
                        p.getCategoryName(), formatCategoryDetails(p));
            }
        }
    }
}