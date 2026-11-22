# Iron & Deal - Inventory Management System

**Course:** CS 108 - Object-Oriented Programming  
**Group Name:** Group 6
**Members:**
- Art O. Andes
- John Louis T. Bitancur
- Krisdinand B. Ordiz

**GitHub Repository:** [https://github.com/johnlouistaldebitancur25-cell/IronAndDeal.git]

---

## Project Overview
**Iron & Deal** is an Management System tailored for a woodworking and hardware supply store. The application allows staff to record products, track inventory levels, process stock movements, and review reports through an intuitive menu-driven interface.

The system is built strictly adhering to **Object-Oriented Programming (OOP)** principles, including:
-   **Abstraction:** An abstract `Product` base class handling common logic.
-   **Inheritance:** Four distinct product categories (`PowerTool`, `HandTool`, `Accessories`, `SafetyGear`) extending the base class.
-   **Polymorphism:** Dynamic method resolution for category-specific details and value calculations without `instanceof` checks.
-   **Encapsulation:** Private fields with validation in all getters/setters.

The "deal" part of the project name comes from the traditional term used in the UK and US for dimensioned softwood lumber, so 'Iron & Deal' means tools and wood together, which is what our store sells. The name is also a homage to the archaic term ironmonger that is the former name for hardware stores since monger is a hyponym of the word deal.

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