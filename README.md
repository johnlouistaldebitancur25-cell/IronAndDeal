# Iron & Deal - Inventory Management System

**Course:** CS 108 - Object-Oriented Programming  
**Group Name:** Group 6

**Members:**
- Art O. Andes
- John Louis T. Bitancur
- Krisdinand B. Ordiz

**GitHub Repository:** https://github.com/johnlouistaldebitancur25-cell/IronAndDeal.git

---

## Project Overview
**Iron & Deal** is a Management System tailored for a woodworking and hardware supply store. The application allows staff to record products, track inventory levels, process stock movements, and review reports through an intuitive menu-driven interface.

The system is built strictly adhering to **Object-Oriented Programming (OOP)** principles, including:
-   **Abstraction:** An abstract `Product` base class handling common logic.
-   **Inheritance:** Four distinct product categories (`PowerTool`, `HandTool`, `Accessories`, `SafetyGear`) extending the base class.
-   **Polymorphism:** Dynamic method resolution for category-specific details and value calculations without `instanceof` checks.
-   **Encapsulation:** Private fields with validation in all getters/setters.

The "deal" part of the project name comes from the traditional term used in the UK and US for dimensioned softwood lumber, so 'Iron & Deal' means tools and wood together, which is what our store sells. The name is also a homage to the archaic term ironmonger that is the former name for hardware stores since monger is a hyponym of the word deal.

---

### Core Components
- **`Product` (Abstract Class) & `Sellable` (Interface):** Defines the blueprint for all inventory items, enforcing input validation and retail value computation (`getRetailValue()`).
- **`PowerTool`, `HandTool`, `Accessories`, `SafetyGear`:** Concrete subclasses implementing category-specific valuation rules and attributes.
- **`StockTransaction`:** Immutable-style record capturing transaction type, product ID, quantity, and timestamp for auditing and undo support.
- **`InventoryManager`:** The headless "brain" of the system containing zero UI code. Manages `ArrayList<Product>` and `ArrayList<StockTransaction>`, CRUD operations, recursive low-stock detection, multi-criteria filtering, sorting, reporting, undo logic, and CSV I/O.
- **`IronAndDealApp` (CLI) & `IronAndDealGUI` (Swing):** Dual user interfaces acting purely as wrappers around `InventoryManager`, handling user input, validation, and custom `Graphics2D` vector catalog illustrations.

---

### Required Features Checklist (12/12 Implemented)
- [✔] **Add Product:** Choose category, enter details, and reject duplicate IDs (`DuplicateIdException`).
- [✔] **View All Products:** Displays ID, name, category, price, quantity, and category-specific details in an aligned layout.
- [✔] **Search Product:** Exact match by Product ID and case-insensitive partial match by Name.
- [✔] **Update Product:** Edit name, unit price, quantity, reorder level, and category-specific attributes.
- [✔] **Delete Product:** Removes product after explicit user confirmation (`Y/N`).
- [✔] **Stock In / Stock Out:** Processes restocks and sales/issues while blocking stock-outs exceeding available quantity (`InsufficientStockException`).
- [✔] **Low-Stock Alerts:** Lists all items at or below reorder level using recursion and triggers immediate warnings after low-stock deductions.
- [✔] **Sort Products:** Sorts inventory by Name, Price, or Quantity in both Ascending and Descending order.
- [✔] **Summary Report:** Displays total products, total units, total inventory value, category breakdown, and low-stock items.
- [✔] **Transaction History:** Records every Add, Update, Delete, Stock-In, Stock-Out, and Undo action in `StockTransaction` objects.
- [✔] **Input Validation:** Handles non-numeric entries, negative numbers, blank strings, and out-of-range choices gracefully without crashing.
- [✔] **Preloaded Sample Data:** Starts with 8 preloaded products across all 4 categories (`PT-01` to `SG-02`).

---

### Bonus Features Checklist (Capped at +20 Points)
*(Total implemented: +32 points — qualifies for the maximum **+20 bonus cap**)*
- [✔] **File Persistence (+6 pts):** Automatically saves and loads products to/from `products.csv` with graceful missing-file handling.
- [x] **User Login and Roles (+5 pts):** Admin and Staff login roles.
- [x] **Point-of-Sale Module (+5 pts):** Multi-item cart with discounts and receipt computation.
- [✔] **Custom Exceptions (+3 pts):** `DuplicateIdException` and `InsufficientStockException` handled via `try-catch` in the UI.
- [✔] **Interfaces (+3 pts):** `Sellable` interface implemented across the product hierarchy.
- [x] **Supplier Management (+4 pts):** Supplier linking and per-supplier restock lists.
- [x] **Expiry and Warranty Alerts (+3 pts):** Date-based expiration/warranty tracking.
- [✔] **Advanced Search and Filters (+3 pts):** Combined filtering by category, price range, and stock status (`Low`, `Out`, `In-Stock`).
- [✔] **Report Export (+3 pts):** Exports formatted inventory summary reports to `.txt` files.
- [✔] **Undo Last Transaction (+4 pts):** Reverses the most recent stock movement and logs the reversal.
- [x] **Analytics Dashboard (+3 pts):** Top-N best sellers and slow movers analytics.
- [✔] **Graphical Interface (+10 pts):** Complete Java Swing desktop GUI (`IronAndDealGUI`) with full CLI feature parity and custom `Graphics2D` illustrations.

---

## How to Run
1.  **Prerequisites:** Java JDK 26 or higher.
2.  **Setup:** Open the project in **IntelliJ IDEA**.
3.  **Run:** Locate `IronAndDealApp.java` in the `src/com/ironanddeal/app/` directory and click the **Run** button.
4.  **Alternative:** Run from the terminal:
    ```bash
    javac -d out src/com/ironanddeal/app/IronAndDealApp.java
    java -cp out com.ironanddeal.app.IronAndDealApp
    ```

---

## Project Structure
The code is separated by responsibility to ensure clean architecture:

```text
src/com/ironanddeal/
├── model/      # Data Classes (Product hierarchy & Transaction records)
├── inventory/  # Business Logic (InventoryManager)
└── app/        # User Interfaces (CLI Menu & Swing GUI)
