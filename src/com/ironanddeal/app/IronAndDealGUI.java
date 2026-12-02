package com.ironanddeal.app;

import com.ironanddeal.inventory.InventoryManager;
import com.ironanddeal.model.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Iron & Deal Inventory Management System - GUI
 * Adapted from Stanley Catalog 1900s aesthetic with full CLI feature parity
 * and custom woodcut-style category illustrations.
 */
public class IronAndDealGUI extends JFrame {

    // Aged Newsprint Palette
    private static final Color PAPER_BG = new Color(242, 232, 209);
    private static final Color PAPER_CARD = new Color(248, 241, 224);
    private static final Color PAPER_SELECTED = new Color(224, 206, 168);
    private static final Color INK_PRIMARY = new Color(36, 28, 22);
    private static final Color INK_MUTED = new Color(92, 76, 60);
    private static final Color ACCENT_CRIMSON = new Color(138, 36, 28);
    private static final Color RULE_DARK = new Color(58, 45, 34);

    // Fonts
    private static final Font FONT_MASTHEAD = pickFont(Font.BOLD, 26);
    private static final Font FONT_SUBHEAD = pickFont(Font.ITALIC, 13);
    private static final Font FONT_SECTION = pickFont(Font.BOLD, 15);
    private static final Font FONT_TITLE = pickFont(Font.BOLD, 19);
    private static final Font FONT_BODY = pickFont(Font.PLAIN, 13);
    private static final Font FONT_BOLD = pickFont(Font.BOLD, 12);
    private static final Font FONT_ITALIC = pickFont(Font.ITALIC, 12);
    private static final Font FONT_SMALL_CAPS = pickFont(Font.BOLD, 11);

    private static final String CSV_FILE = "products.csv";

    private final InventoryManager manager = new InventoryManager();
    private final Map<String, ProductItem> items = new LinkedHashMap<>();
    private final JList<ProductItem> productList = new JList<>();

    // Filter & Sort Controls
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> categoryFilterBox = new JComboBox<>(
            new String[]{"All Categories", "Power Tools", "Hand Tools", "Accessories", "Safety Gear"});
    private final JComboBox<String> stockFilterBox = new JComboBox<>(
            new String[]{"All Stock", "Low Stock", "Out of Stock", "In-Stock"});
    private final JComboBox<String> sortBox = new JComboBox<>(
            new String[]{"Default Order", "Name (A-Z)", "Name (Z-A)", "Price (Low-High)", "Price (High-Low)", "Qty (Low-High)", "Qty (High-Low)"});

    // Detail Panel Components
    private final JLabel idLabel = new JLabel();
    private final JLabel nameLabel = new JLabel();
    private final JLabel subtitleLabel = new JLabel();
    private final JTextArea descriptionArea = new JTextArea();
    private final JTextArea specsArea = new JTextArea();
    private final JLabel priceLabel = new JLabel();
    private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JLabel totalLabel = new JLabel();
    private final JLabel statusLabel = new JLabel("Inventory Status: Ready");

    public IronAndDealGUI() {
        super("Iron & Deal — Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null);

        // Load Data
        manager.loadFromCSV(CSV_FILE);
        if (manager.getAllProducts().isEmpty()) {
            seedInitialData();
            saveDataQuietly();
        }

        // Build UI
        JPanel root = new ParchmentPanel(PAPER_BG, true);
        root.setLayout(new BorderLayout(0, 10));
        root.setBorder(new EmptyBorder(12, 16, 12, 16));

        root.add(buildMasthead(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buildIndexPanel(),
                buildDetailSheetPanel()
        );
        splitPane.setDividerLocation(340);
        splitPane.setDividerSize(8);
        splitPane.setOpaque(false);
        splitPane.setBorder(null);
        root.add(splitPane, BorderLayout.CENTER);

        root.add(buildFooter(), BorderLayout.SOUTH);

        configureProductList();
        refreshList();

        if (!items.isEmpty()) {
            productList.setSelectedIndex(0);
        }
        setContentPane(root);
    }

    private void seedInitialData() {
        manager.addProduct(new PowerTool("PT-01", "Circular Saw", 150.00, 10, 5, 1500));
        manager.addProduct(new PowerTool("PT-02", "Cordless Drill", 90.00, 15, 5, 18));
        manager.addProduct(new HandTool("HT-01", "Chisel Set", 45.00, 20, 10, "High-Carbon Steel"));
        manager.addProduct(new HandTool("HT-02", "Tape Measure", 12.00, 50, 10, "Stainless Steel"));
        manager.addProduct(new Accessories("AC-01", "Saw Blade", 25.00, 30, 15, "7-inch Circular"));
        manager.addProduct(new Accessories("AC-02", "Drill Bits", 15.00, 40, 20, "1/4\" Hex Shank"));
        manager.addProduct(new SafetyGear("SG-01", "Safety Goggles", 10.00, 100, 20, "ANSI Z87.1"));
        manager.addProduct(new SafetyGear("SG-02", "Ear Plugs", 5.00, 200, 50, "NRR 30"));
    }

    private void saveDataQuietly() {
        try {
            manager.saveToCSV(CSV_FILE);
        } catch (IOException e) {
            statusLabel.setText("Warning: Could not auto-save CSV (" + e.getMessage() + ")");
        }
    }

    private static String formatCategoryDetails(Product p) {
        return switch (p) {
            case PowerTool pt -> pt.getCategoryDetails() + "W motor";
            case HandTool ht -> "Material: " + ht.getCategoryDetails();
            case Accessories ac -> "Compatibility: " + ac.getCategoryDetails();
            case SafetyGear sg -> "Certification: " + sg.getCategoryDetails();
            default -> p.getCategoryDetails();
        };
    }

    private void refreshList() {
        String selectedId = productList.getSelectedValue() != null ? productList.getSelectedValue().id : null;

        // Apply sorting
        String sortChoice = (String) sortBox.getSelectedItem();
        if (sortChoice != null) {
            switch (sortChoice) {
                case "Name (A-Z)" -> manager.sortByName(true);
                case "Name (Z-A)" -> manager.sortByName(false);
                case "Price (Low-High)" -> manager.sortByPrice(true);
                case "Price (High-Low)" -> manager.sortByPrice(false);
                case "Qty (Low-High)" -> manager.sortByQuantity(true);
                case "Qty (High-Low)" -> manager.sortByQuantity(false);
            }
        }

        // Apply category & stock filters via InventoryManager
        String cat = (String) categoryFilterBox.getSelectedItem();
        String catParam = (cat == null || "All Categories".equals(cat)) ? null : cat;

        String stockChoice = (String) stockFilterBox.getSelectedItem();
        String stockParam = "";
        if ("Low Stock".equals(stockChoice)) stockParam = "Low";
        else if ("Out of Stock".equals(stockChoice)) stockParam = "Out";
        else if ("In-Stock".equals(stockChoice)) stockParam = "In-Stock";

        List<Product> filtered = manager.filterProducts(catParam, 0, Double.MAX_VALUE, stockParam);
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);

        items.clear();
        DefaultListModel<ProductItem> listModel = new DefaultListModel<>();

        int reselectIndex = -1;
        int idx = 0;
        for (Product p : filtered) {
            if (!query.isEmpty()
                    && !p.getName().toLowerCase(Locale.ROOT).contains(query)
                    && !p.getId().toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            String type = mapToCategoryType(p.getCategoryName());
            ProductItem item = new ProductItem(p, type);
            items.put(p.getId(), item);
            listModel.addElement(item);
            if (p.getId().equalsIgnoreCase(selectedId)) {
                reselectIndex = idx;
            }
            idx++;
        }

        productList.setModel(listModel);
        if (reselectIndex >= 0) {
            productList.setSelectedIndex(reselectIndex);
        } else if (!listModel.isEmpty()) {
            productList.setSelectedIndex(0);
        } else {
            clearDetailDisplay();
        }
    }

    private String mapToCategoryType(String catName) {
        return switch (catName) {
            case "Power Tools" -> "POWER";
            case "Hand Tools" -> "HAND";
            case "Accessories" -> "ACCESSORY";
            case "Safety Gear" -> "SAFETY";
            default -> "OTHER";
        };
    }

    // --- UI Builders ---

    private JComponent buildMasthead() {
        JPanel wrapper = new ParchmentPanel(PAPER_CARD, false);
        wrapper.setLayout(new BorderLayout(0, 8));
        wrapper.setBorder(new DoubleRuleBorder(RULE_DARK, ACCENT_CRIMSON, new Insets(8, 14, 8, 14)));

        JPanel titleBlock = new JPanel(new BorderLayout());
        titleBlock.setOpaque(false);

        JLabel centerTitle = new JLabel("IRON & DEAL", SwingConstants.CENTER);
        centerTitle.setFont(FONT_MASTHEAD);
        centerTitle.setForeground(INK_PRIMARY);

        JLabel tagline = new JLabel("Woodworking & Hardware Supply — Complete Inventory Ledger", SwingConstants.CENTER);
        tagline.setFont(FONT_SUBHEAD);
        tagline.setForeground(INK_MUTED);

        titleBlock.add(centerTitle, BorderLayout.CENTER);
        titleBlock.add(tagline, BorderLayout.SOUTH);

        // Action Toolbar (CRUD + Reports + History + Undo)
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
        toolbar.setOpaque(false);

        JButton addBtn = createStyledButton("+ Add Product", new Color(46, 125, 50), Color.WHITE);
        addBtn.addActionListener(_ -> showAddProductDialog());

        JButton editBtn = createStyledButton("Edit Selected", RULE_DARK, Color.WHITE);
        editBtn.addActionListener(_ -> showEditProductDialog());

        JButton deleteBtn = createStyledButton("Delete", ACCENT_CRIMSON, Color.WHITE);
        deleteBtn.addActionListener(_ -> deleteSelectedProduct());

        JButton lowStockBtn = createStyledButton("Low Stock Alerts", new Color(180, 95, 6), Color.WHITE);
        lowStockBtn.addActionListener(_ -> showLowStockDialog());

        JButton summaryBtn = createStyledButton("Summary Report", PAPER_SELECTED, INK_PRIMARY);
        summaryBtn.addActionListener(_ -> showSummaryDialog());

        JButton historyBtn = createStyledButton("History", PAPER_SELECTED, INK_PRIMARY);
        historyBtn.addActionListener(_ -> showHistoryDialog());

        JButton undoBtn = createStyledButton("Undo Last", PAPER_SELECTED, INK_PRIMARY);
        undoBtn.addActionListener(_ -> performUndo());

        JButton exportBtn = createStyledButton("Export Report", PAPER_SELECTED, INK_PRIMARY);
        exportBtn.addActionListener(_ -> performExportReport());

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(lowStockBtn);
        toolbar.add(summaryBtn);
        toolbar.add(historyBtn);
        toolbar.add(undoBtn);
        toolbar.add(exportBtn);

        wrapper.add(titleBlock, BorderLayout.NORTH);
        wrapper.add(toolbar, BorderLayout.SOUTH);
        return wrapper;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RULE_DARK, 1),
                new EmptyBorder(4, 9, 4, 9)
        ));
        return btn;
    }

    private JPanel buildIndexPanel() {
        JPanel panel = new ParchmentPanel(PAPER_CARD, false);
        panel.setLayout(new BorderLayout(0, 6));
        panel.setBorder(new DoubleRuleBorder(RULE_DARK, null, new Insets(10, 10, 10, 10)));

        JPanel topControls = new JPanel();
        topControls.setLayout(new BoxLayout(topControls, BoxLayout.Y_AXIS));
        topControls.setOpaque(false);

        JLabel header = new JLabel("INVENTORY INDEX");
        header.setFont(FONT_SECTION);
        header.setForeground(INK_PRIMARY);
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Search row
        JPanel searchRow = new JPanel(new BorderLayout(4, 0));
        searchRow.setOpaque(false);
        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(FONT_BOLD);
        searchLbl.setForeground(INK_PRIMARY);
        searchField.setFont(FONT_BODY);
        searchField.setToolTipText("Search by ID or Name");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshList(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshList(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshList(); }
        });
        searchRow.add(searchLbl, BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);

        // Filter row
        JPanel filterRow = new JPanel(new GridLayout(1, 2, 4, 0));
        filterRow.setOpaque(false);
        categoryFilterBox.setFont(FONT_SMALL_CAPS);
        stockFilterBox.setFont(FONT_SMALL_CAPS);
        categoryFilterBox.addActionListener(_ -> refreshList());
        stockFilterBox.addActionListener(_ -> refreshList());
        filterRow.add(categoryFilterBox);
        filterRow.add(stockFilterBox);

        // Sort row
        JPanel sortRow = new JPanel(new BorderLayout(4, 0));
        sortRow.setOpaque(false);
        JLabel sortLbl = new JLabel("Sort:");
        sortLbl.setFont(FONT_BOLD);
        sortLbl.setForeground(INK_PRIMARY);
        sortBox.setFont(FONT_SMALL_CAPS);
        sortBox.addActionListener(_ -> refreshList());
        sortRow.add(sortLbl, BorderLayout.WEST);
        sortRow.add(sortBox, BorderLayout.CENTER);

        topControls.add(header);
        topControls.add(Box.createVerticalStrut(6));
        topControls.add(searchRow);
        topControls.add(Box.createVerticalStrut(4));
        topControls.add(filterRow);
        topControls.add(Box.createVerticalStrut(4));
        topControls.add(sortRow);

        JScrollPane scroll = new JScrollPane(productList);
        scroll.setBorder(BorderFactory.createLineBorder(RULE_DARK, 1));
        scroll.getViewport().setBackground(PAPER_CARD);

        JLabel note = new JLabel("Select a product to inspect or adjust stock.");
        note.setFont(FONT_ITALIC);
        note.setForeground(INK_MUTED);

        panel.add(topControls, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(note, BorderLayout.SOUTH);
        return panel;
    }

    private void configureProductList() {
        productList.setFont(FONT_BODY);
        productList.setBackground(PAPER_CARD);
        productList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        productList.setCellRenderer((_, value, index, isSelected, _) -> {
            JPanel row = new JPanel(new BorderLayout(6, 2));
            row.setBorder(new EmptyBorder(6, 8, 6, 8));
            row.setBackground(isSelected ? PAPER_SELECTED : (index % 2 == 0 ? PAPER_CARD : new Color(243, 234, 213)));

            JLabel id = new JLabel(value.id);
            id.setFont(FONT_BOLD);
            id.setForeground(ACCENT_CRIMSON);
            id.setPreferredSize(new Dimension(52, 18));

            String lowTag = value.isLowStock ? " [LOW]" : "";
            JLabel name = new JLabel(value.name + lowTag);
            name.setFont(isSelected ? FONT_BOLD : FONT_BODY);
            name.setForeground(value.isLowStock ? ACCENT_CRIMSON : INK_PRIMARY);

            JLabel price = new JLabel(formatCurrency(value.price));
            price.setFont(FONT_BOLD);
            price.setForeground(INK_PRIMARY);

            row.add(id, BorderLayout.WEST);
            row.add(name, BorderLayout.CENTER);
            row.add(price, BorderLayout.EAST);

            if (isSelected) {
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 1, 0, RULE_DARK),
                        new EmptyBorder(5, 8, 5, 8)
                ));
            }
            return row;
        });

        productList.addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                ProductItem selected = productList.getSelectedValue();
                if (selected != null) {
                    displayProduct(selected);
                }
            }
        });
    }

    private JPanel buildDetailSheetPanel() {
        JPanel sheet = new ParchmentPanel(PAPER_CARD, false);
        sheet.setLayout(new BorderLayout(0, 10));
        sheet.setBorder(new DoubleRuleBorder(RULE_DARK, ACCENT_CRIMSON, new Insets(14, 18, 14, 18)));

        // Header
        JPanel topHeader = new JPanel(new BorderLayout(0, 4));
        topHeader.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        idLabel.setFont(FONT_SECTION);
        idLabel.setForeground(ACCENT_CRIMSON);

        nameLabel.setFont(FONT_TITLE);
        nameLabel.setForeground(INK_PRIMARY);
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);

        titleRow.add(idLabel, BorderLayout.WEST);
        titleRow.add(nameLabel, BorderLayout.CENTER);

        subtitleLabel.setFont(FONT_SUBHEAD);
        subtitleLabel.setForeground(INK_MUTED);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        topHeader.add(titleRow, BorderLayout.NORTH);
        topHeader.add(subtitleLabel, BorderLayout.CENTER);
        topHeader.add(new JSeparator(), BorderLayout.SOUTH);

        // Middle
        JPanel middle = new JPanel();
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.setOpaque(false);

        EngravingPlatePanel engravingPlate = new EngravingPlatePanel(productList);
        engravingPlate.setAlignmentX(Component.LEFT_ALIGNMENT);
        engravingPlate.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        engravingPlate.setPreferredSize(new Dimension(480, 155));

        descriptionArea.setFont(FONT_BODY);
        descriptionArea.setForeground(INK_PRIMARY);
        descriptionArea.setBackground(PAPER_CARD);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);
        descriptionArea.setFocusable(false);
        descriptionArea.setBorder(new EmptyBorder(8, 2, 8, 2));
        descriptionArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));

        JLabel specsHeading = new JLabel("INVENTORY LEDGER DETAILS");
        specsHeading.setFont(FONT_SMALL_CAPS);
        specsHeading.setForeground(ACCENT_CRIMSON);
        specsHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        specsArea.setFont(FONT_BODY);
        specsArea.setForeground(INK_PRIMARY);
        specsArea.setBackground(new Color(243, 234, 213));
        specsArea.setEditable(false);
        specsArea.setFocusable(false);
        specsArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RULE_DARK, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        specsArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        specsArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        middle.add(engravingPlate);
        middle.add(descriptionArea);
        middle.add(specsHeading);
        middle.add(Box.createVerticalStrut(4));
        middle.add(specsArea);

        // Bottom: Stock Movement
        JPanel orderBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        orderBar.setOpaque(true);
        orderBar.setBackground(new Color(236, 224, 198));
        orderBar.setBorder(BorderFactory.createLineBorder(RULE_DARK, 1));

        priceLabel.setFont(FONT_BOLD);
        priceLabel.setForeground(INK_PRIMARY);

        JLabel qtyLabel = new JLabel("Qty:");
        qtyLabel.setFont(FONT_BOLD);
        qtyLabel.setForeground(INK_PRIMARY);

        ((JSpinner.DefaultEditor) qtySpinner.getEditor()).getTextField().setFont(FONT_BOLD);
        qtySpinner.addChangeListener(_ -> refreshTotal());

        totalLabel.setFont(FONT_BOLD);
        totalLabel.setForeground(ACCENT_CRIMSON);

        JButton stockInButton = createStyledButton("Stock In", new Color(46, 125, 50), Color.WHITE);
        stockInButton.addActionListener(_ -> stockMovement("STOCK_IN"));

        JButton stockOutButton = createStyledButton("Stock Out", ACCENT_CRIMSON, Color.WHITE);
        stockOutButton.addActionListener(_ -> stockMovement("STOCK_OUT"));

        orderBar.add(priceLabel);
        orderBar.add(qtyLabel);
        orderBar.add(qtySpinner);
        orderBar.add(totalLabel);
        orderBar.add(stockInButton);
        orderBar.add(stockOutButton);

        sheet.add(topHeader, BorderLayout.NORTH);
        sheet.add(middle, BorderLayout.CENTER);
        sheet.add(orderBar, BorderLayout.SOUTH);
        return sheet;
    }

    private JComponent buildFooter() {
        JPanel footer = new ParchmentPanel(PAPER_CARD, false);
        footer.setLayout(new BorderLayout());
        footer.setBorder(new DoubleRuleBorder(RULE_DARK, null, new Insets(6, 14, 6, 14)));

        statusLabel.setFont(FONT_BOLD);
        statusLabel.setForeground(INK_PRIMARY);

        JLabel terms = new JLabel("Auto-Saved to " + CSV_FILE);
        terms.setFont(FONT_ITALIC);
        terms.setForeground(INK_MUTED);

        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(terms, BorderLayout.EAST);
        return footer;
    }

    private void displayProduct(ProductItem item) {
        idLabel.setText(item.id.toUpperCase(Locale.ROOT));
        nameLabel.setText(item.name.toUpperCase(Locale.ROOT));
        subtitleLabel.setText(item.category + " — " + item.formattedDetails);
        descriptionArea.setText(item.description);
        specsArea.setText(item.specifications);
        priceLabel.setText("Unit: " + formatCurrency(item.price));
        qtySpinner.setValue(1);
        refreshTotal();
        repaint();
    }

    private void clearDetailDisplay() {
        idLabel.setText("—");
        nameLabel.setText("NO MATCHING PRODUCTS");
        subtitleLabel.setText("Adjust your search or filter criteria");
        descriptionArea.setText("");
        specsArea.setText("");
        priceLabel.setText("Unit: $0.00");
        totalLabel.setText("Batch Value: $0.00");
        repaint();
    }

    private void refreshTotal() {
        ProductItem selected = productList.getSelectedValue();
        if (selected == null) return;
        int qty = (Integer) qtySpinner.getValue();
        totalLabel.setText("Batch Value: " + formatCurrency(selected.price * qty));
    }

    // --- CLI Feature Parity Actions ---

    private void stockMovement(String type) {
        ProductItem selected = productList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a product first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qty = (Integer) qtySpinner.getValue();
        try {
            if ("STOCK_IN".equals(type)) {
                manager.stockIn(selected.id, qty);
                statusLabel.setText("Stocked In: " + qty + " × " + selected.name);
            } else {
                manager.stockOut(selected.id, qty);
                statusLabel.setText("Stocked Out: " + qty + " × " + selected.name);
            }
            saveDataQuietly();
            refreshList();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Stock Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddProductDialog() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField qtyField = new JTextField();
        JTextField reorderField = new JTextField();
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Power Tools", "Hand Tools", "Accessories", "Safety Gear"});
        JLabel extraLabel = new JLabel("Wattage (W):");
        JTextField extraField = new JTextField();

        categoryBox.addActionListener(_ -> {
            String sel = (String) categoryBox.getSelectedItem();
            if ("Power Tools".equals(sel)) extraLabel.setText("Wattage (W):");
            else if ("Hand Tools".equals(sel)) extraLabel.setText("Material:");
            else if ("Accessories".equals(sel)) extraLabel.setText("Compatibility:");
            else extraLabel.setText("Certification:");
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.add(new JLabel("Product ID:")); form.add(idField);
        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Unit Price ($):")); form.add(priceField);
        form.add(new JLabel("Initial Quantity:")); form.add(qtyField);
        form.add(new JLabel("Reorder Level:")); form.add(reorderField);
        form.add(new JLabel("Category:")); form.add(categoryBox);
        form.add(extraLabel); form.add(extraField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());
            int reorder = Integer.parseInt(reorderField.getText().trim());
            String extra = extraField.getText().trim();
            String cat = (String) categoryBox.getSelectedItem();

            Product p = switch (cat) {
                case "Power Tools" -> new PowerTool(id, name, price, qty, reorder, Integer.parseInt(extra));
                case "Hand Tools" -> new HandTool(id, name, price, qty, reorder, extra);
                case "Accessories" -> new Accessories(id, name, price, qty, reorder, extra);
                case "Safety Gear" -> new SafetyGear(id, name, price, qty, reorder, extra);
                default -> throw new IllegalArgumentException("Invalid category.");
            };

            manager.addProduct(p);
            saveDataQuietly();
            refreshList();
            statusLabel.setText("Added product: " + p.getId() + " — " + p.getName());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values for price, quantity, reorder level, and wattage.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Add Product Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditProductDialog() {
        ProductItem selected = productList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a product to edit first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Product p = manager.findProductById(selected.id);
        if (p == null) return;

        JTextField nameField = new JTextField(p.getName());
        JTextField priceField = new JTextField(String.valueOf(p.getUnitPrice()));
        JTextField qtyField = new JTextField(String.valueOf(p.getQuantity()));
        JTextField reorderField = new JTextField(String.valueOf(p.getReorderLevel()));

        String extraPrompt = switch (p) {
            case PowerTool _ -> "Wattage (W):";
            case HandTool _ -> "Material:";
            case Accessories _ -> "Compatibility:";
            case SafetyGear _ -> "Certification:";
            default -> "Category Detail:";
        };
        JTextField extraField = new JTextField(p.getCategoryDetails());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.add(new JLabel("Product ID (Locked):")); form.add(new JLabel(p.getId()));
        form.add(new JLabel("Category:")); form.add(new JLabel(p.getCategoryName()));
        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Unit Price ($):")); form.add(priceField);
        form.add(new JLabel("Quantity:")); form.add(qtyField);
        form.add(new JLabel("Reorder Level:")); form.add(reorderField);
        form.add(new JLabel(extraPrompt)); form.add(extraField);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Product — " + p.getId(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String newName = nameField.getText().trim();
            double newPrice = Double.parseDouble(priceField.getText().trim());
            int newQty = Integer.parseInt(qtyField.getText().trim());
            int newReorder = Integer.parseInt(reorderField.getText().trim());
            String newDetail = extraField.getText().trim();

            if (p instanceof PowerTool && Integer.parseInt(newDetail) < 0) {
                throw new IllegalArgumentException("Wattage cannot be negative.");
            }

            manager.updateProduct(p.getId(), newName, newPrice, newQty, newReorder, newDetail);
            saveDataQuietly();
            refreshList();
            statusLabel.setText("Updated product: " + p.getId());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Update Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedProduct() {
        ProductItem selected = productList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a product to delete first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete " + selected.id + " (" + selected.name + ") from inventory?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            if (manager.deleteProduct(selected.id)) {
                saveDataQuietly();
                refreshList();
                statusLabel.setText("Deleted product: " + selected.id);
            }
        }
    }

    private void showLowStockDialog() {
        List<Product> lowStock = manager.getLowStockProducts();
        if (lowStock.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All stock levels are healthy.", "Low Stock Check", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder("The following items are at or below reorder level:\n\n");
        for (Product p : lowStock) {
            sb.append(String.format("• %s — %s | Qty: %d (Reorder: %d) | %s%n",
                    p.getId(), p.getName(), p.getQuantity(), p.getReorderLevel(), formatCategoryDetails(p)));
        }
        showTextReportDialog("Low Stock Alerts (" + lowStock.size() + " items)", sb.toString());
    }

    private void showSummaryDialog() {
        showTextReportDialog("Inventory Summary Report", manager.getSummaryReport());
    }

    private void showHistoryDialog() {
        List<StockTransaction> history = manager.getTransactionHistory();
        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No transactions recorded in this session yet.", "Transaction History", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder("=== SESSION TRANSACTION LOG ===\n\n");
        for (StockTransaction t : history) {
            sb.append(t.toString()).append("\n");
        }
        showTextReportDialog("Transaction History", sb.toString());
    }

    private void performUndo() {
        if (manager.getTransactionHistory().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No transactions to undo.", "Undo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        manager.undoLastTransaction();
        saveDataQuietly();
        refreshList();
        statusLabel.setText("Undo executed on last transaction.");
    }

    private void performExportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("inventory_summary_report.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            manager.exportSummaryReport(path);
            statusLabel.setText("Exported report to: " + path);
            JOptionPane.showMessageDialog(this, "Report exported to:\n" + path, "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showTextReportDialog(String title, String content) {
        JTextArea area = new JTextArea(content, 16, 48);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        area.setBackground(PAPER_CARD);
        area.setForeground(INK_PRIMARY);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.PLAIN_MESSAGE);
    }

    private static String formatCurrency(double amount) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(amount);
    }

    @SuppressWarnings("MagicConstant")
    private static Font pickFont(int style, int size) {
        Font f = new Font("Georgia", style, size);
        return "Dialog".equals(f.getFamily()) ? new Font(Font.SERIF, style, size) : f;
    }

    // --- Inner Classes for Aesthetics ---

    private record ProductItem(
            String id,
            String name,
            String category,
            double price,
            int quantity,
            boolean isLowStock,
            String formattedDetails,
            String categoryType,
            String description,
            String specifications
    ) {
        public ProductItem(Product p, String type) {
            this(
                    p.getId(),
                    p.getName(),
                    p.getCategoryName(),
                    p.getUnitPrice(),
                    p.getQuantity(),
                    p.getQuantity() <= p.getReorderLevel(),
                    formatCategoryDetails(p),
                    type,
                    "Category: " + p.getCategoryName() + "\nSpecification: " + formatCategoryDetails(p),
                    "ID: " + p.getId()
                            + "\nIn Stock: " + p.getQuantity() + " units (Reorder Level: " + p.getReorderLevel() + ")"
                            + "\nCost Inventory Value: " + formatCurrency(p.getInventoryValue())
                            + "\nRetail Unit Price: " + formatCurrency(p.getRetailValue())
            );
        }
    }

    private static class ParchmentPanel extends JPanel {
        private final boolean speckled;

        ParchmentPanel(Color bg, boolean speckled) {
            this.speckled = speckled;
            setBackground(bg);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!speckled) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(120, 95, 65, 22));
            int w = getWidth(), h = getHeight();
            for (int y = 6; y < h; y += 19) {
                for (int x = 11; x < w; x += 29) {
                    int dx = ((x * 37 + y * 17) % 13) - 6;
                    int dy = ((x * 13 + y * 29) % 11) - 5;
                    g2.fillRect(x + dx, y + dy, 2, 1);
                }
            }
            g2.dispose();
        }
    }

    private record DoubleRuleBorder(Color outerColor, Color innerColor, Insets padding) implements Border {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(outerColor);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(x + 1, y + 1, width - 3, height - 3);
            if (innerColor != null) {
                g2.setColor(innerColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRect(x + 5, y + 5, width - 11, height - 11);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int inset = innerColor != null ? 8 : 4;
            return new Insets(padding.top + inset, padding.left + inset, padding.bottom + inset, padding.right + inset);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    private static class EngravingPlatePanel extends JPanel {
        private final JList<ProductItem> list;

        EngravingPlatePanel(JList<ProductItem> list) {
            this.list = list;
            setBackground(new Color(250, 245, 232));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(RULE_DARK, 1),
                    new EmptyBorder(6, 10, 6, 10)
            ));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (list == null || list.getSelectedValue() == null) return;
            ProductItem item = list.getSelectedValue();

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int w = getWidth(), h = getHeight();

            // Subtle catalog engraving frame & baseline
            g2.setColor(new Color(185, 168, 140, 120));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRect(8, 8, w - 16, h - 16);
            g2.drawLine(w / 2 - 90, h - 22, w / 2 + 90, h - 22);

            g2.setColor(INK_PRIMARY);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (item.categoryType()) {
                case "POWER" -> drawPowerIcon(g2, w, h);
                case "HAND" -> drawHandIcon(g2, w, h);
                case "ACCESSORY" -> drawAccessoryIcon(g2, w, h);
                case "SAFETY" -> drawSafetyIcon(g2, w, h);
            }

            // Catalog plate labels
            g2.setFont(FONT_SMALL_CAPS);
            g2.setColor(INK_MUTED);
            g2.drawString("FIG. " + item.id.toUpperCase(Locale.ROOT), 16, 22);

            String plateCaption = switch (item.categoryType()) {
                case "POWER" -> "PLATE I — POWERED MACHINERY";
                case "HAND" -> "PLATE II — FORGED HAND TOOLS";
                case "ACCESSORY" -> "PLATE III — CUTTING & BORING";
                case "SAFETY" -> "PLATE IV — PROTECTIVE EQUIPMENT";
                default -> "CATALOG SPECIMEN";
            };
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(plateCaption, w - fm.stringWidth(plateCaption) - 16, 22);

            g2.dispose();
        }

        private void drawPowerIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2, cy = h / 2 + 6;

            // Circular saw blade (bottom half exposed)
            int r = 34;
            g2.setColor(new Color(225, 215, 195));
            g2.fillOval(cx - r, cy - r + 8, r * 2, r * 2);
            g2.setColor(INK_PRIMARY);
            g2.drawOval(cx - r, cy - r + 8, r * 2, r * 2);

            // Saw teeth around lower edge
            for (int deg = 0; deg < 360; deg += 20) {
                double rad = Math.toRadians(deg);
                int x1 = cx + (int) (Math.cos(rad) * r);
                int y1 = (cy + 8) + (int) (Math.sin(rad) * r);
                int x2 = cx + (int) (Math.cos(rad + 0.12) * (r + 5));
                int y2 = (cy + 8) + (int) (Math.sin(rad + 0.12) * (r + 5));
                g2.drawLine(x1, y1, x2, y2);
            }

            // Upper blade guard (woodcut shaded)
            g2.setColor(new Color(70, 56, 44));
            g2.fillArc(cx - r - 3, cy - r + 5, (r + 3) * 2, (r + 3) * 2, 0, 185);
            g2.setColor(INK_PRIMARY);
            g2.drawArc(cx - r - 3, cy - r + 5, (r + 3) * 2, (r + 3) * 2, 0, 185);

            // Base shoe plate
            g2.setStroke(new BasicStroke(3f));
            g2.drawLine(cx - 52, cy + 16, cx + 52, cy + 16);
            g2.setStroke(new BasicStroke(2f));

            // Motor housing & top grip handle
            g2.setColor(PAPER_CARD);
            g2.fillRoundRect(cx - 38, cy - 34, 48, 24, 8, 8);
            g2.setColor(INK_PRIMARY);
            g2.drawRoundRect(cx - 38, cy - 34, 48, 24, 8, 8);
            // Motor cooling vents
            g2.drawLine(cx - 30, cy - 28, cx - 30, cy - 16);
            g2.drawLine(cx - 24, cy - 28, cx - 24, cy - 16);
            g2.drawLine(cx - 18, cy - 28, cx - 18, cy - 16);

            // Top D-handle
            g2.drawArc(cx - 8, cy - 46, 36, 26, 0, 180);
            // Arbor bolt
            g2.fillOval(cx - 4, cy + 4, 8, 8);
        }

        private void drawHandIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2, cy = h / 2 + 4;

            // --- Left: Carpenter's Claw Hammer ---
            Graphics2D gh = (Graphics2D) g2.create();
            gh.rotate(Math.toRadians(-28), cx - 12, cy);
            // Wooden handle
            gh.setColor(new Color(216, 194, 158));
            gh.fillRoundRect(cx - 16, cy - 32, 8, 72, 4, 4);
            gh.setColor(INK_PRIMARY);
            gh.drawRoundRect(cx - 16, cy - 32, 8, 72, 4, 4);
            // Forged steel hammer head & curved claw
            gh.setColor(INK_PRIMARY);
            gh.fillRect(cx - 26, cy - 38, 26, 11);
            gh.drawArc(cx - 36, cy - 38, 18, 16, 90, 130);
            gh.dispose();

            // --- Right: Woodworking Chisel ---
            Graphics2D gc = (Graphics2D) g2.create();
            gc.rotate(Math.toRadians(28), cx + 12, cy);
            // Turned wooden handle
            gc.setColor(new Color(195, 165, 122));
            gc.fillRoundRect(cx + 6, cy + 4, 12, 34, 8, 8);
            gc.setColor(INK_PRIMARY);
            gc.drawRoundRect(cx + 6, cy + 4, 12, 34, 8, 8);
            // Brass ferrule ring
            gc.fillRect(cx + 7, cy, 10, 5);
            // Steel blade & beveled edge
            gc.setColor(new Color(235, 230, 220));
            gc.fillRect(cx + 8, cy - 36, 8, 36);
            gc.setColor(INK_PRIMARY);
            gc.drawRect(cx + 8, cy - 36, 8, 36);
            gc.drawLine(cx + 8, cy - 29, cx + 16, cy - 29);
            gc.dispose();
        }

        private void drawAccessoryIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2 - 18, cy = h / 2 + 4;

            // --- Circular Saw Blade ---
            int r = 32;
            g2.setColor(new Color(232, 224, 208));
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2.setColor(INK_PRIMARY);
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);
            g2.drawOval(cx - 18, cy - 18, 36, 36);

            // Saw teeth
            for (int deg = 0; deg < 360; deg += 22) {
                double rad = Math.toRadians(deg);
                int x1 = cx + (int) (Math.cos(rad) * r);
                int y1 = cy + (int) (Math.sin(rad) * r);
                int x2 = cx + (int) (Math.cos(rad + 0.14) * (r + 6));
                int y2 = cy + (int) (Math.sin(rad + 0.14) * (r + 6));
                g2.drawLine(x1, y1, x2, y2);
            }
            // Arbor hole
            g2.setColor(PAPER_CARD);
            g2.fillOval(cx - 6, cy - 6, 12, 12);
            g2.setColor(INK_PRIMARY);
            g2.drawOval(cx - 6, cy - 6, 12, 12);

            // --- Twist Drill Bit beside blade ---
            int bx = cx + 56;
            // Shank
            g2.drawRect(bx - 5, cy + 8, 10, 24);
            // Fluted body
            g2.drawRect(bx - 5, cy - 28, 10, 36);
            // Drill point tip
            g2.drawLine(bx - 5, cy - 28, bx, cy - 36);
            g2.drawLine(bx + 5, cy - 28, bx, cy - 36);
            // Helical spiral flutes
            for (int y = cy - 24; y <= cy + 2; y += 8) {
                g2.drawLine(bx - 5, y, bx + 5, y + 5);
            }
        }

        private void drawSafetyIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2, cy = h / 2 + 4;

            // Head strap arcs
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawArc(cx - 56, cy - 16, 26, 28, 90, 180);
            g2.drawArc(cx + 30, cy - 16, 26, 28, -90, 180);
            g2.setStroke(new BasicStroke(2f));

            // Goggle outer frame
            g2.setColor(new Color(228, 218, 198));
            g2.fillRoundRect(cx - 44, cy - 20, 88, 38, 16, 16);
            g2.setColor(INK_PRIMARY);
            g2.drawRoundRect(cx - 44, cy - 20, 88, 38, 16, 16);

            // Left & Right Protective Lenses
            g2.setColor(new Color(250, 248, 242));
            g2.fillRoundRect(cx - 38, cy - 14, 33, 26, 10, 10);
            g2.fillRoundRect(cx + 5, cy - 14, 33, 26, 10, 10);
            g2.setColor(INK_PRIMARY);
            g2.drawRoundRect(cx - 38, cy - 14, 33, 26, 10, 10);
            g2.drawRoundRect(cx + 5, cy - 14, 33, 26, 10, 10);

            // Nose bridge cutout
            g2.drawArc(cx - 6, cy + 4, 12, 14, 0, 180);

            // Vintage glass reflection hatch lines
            g2.setColor(INK_MUTED);
            g2.drawLine(cx - 31, cy - 8, cx - 23, cy);
            g2.drawLine(cx - 26, cy - 8, cx - 18, cy);
            g2.drawLine(cx + 12, cy - 8, cx + 20, cy);
            g2.drawLine(cx + 17, cy - 8, cx + 25, cy);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            new IronAndDealGUI().setVisible(true);
        });
    }
}