package com.ironanddeal.app;

import com.ironanddeal.inventory.InventoryManager;
import com.ironanddeal.model.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Iron & Deal Inventory Management System - GUI
 * Adapted from Stanley Catalog 1900s aesthetic.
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
    private static final Font FONT_MASTHEAD = pickFont(Font.BOLD, 28);
    private static final Font FONT_SUBHEAD = pickFont(Font.ITALIC, 13);
    private static final Font FONT_SECTION = pickFont(Font.BOLD, 16);
    private static final Font FONT_TITLE = pickFont(Font.BOLD, 20);
    private static final Font FONT_BODY = pickFont(Font.PLAIN, 13);
    private static final Font FONT_BOLD = pickFont(Font.BOLD, 13);
    private static final Font FONT_ITALIC = pickFont(Font.ITALIC, 12);
    private static final Font FONT_SMALL_CAPS = pickFont(Font.BOLD, 11);

    private final InventoryManager manager = new InventoryManager();
    private final Map<String, ProductItem> items = new LinkedHashMap<>();
    private final JList<ProductItem> productList = new JList<>();

    // Detail Panel Components
    private final JLabel idLabel = new JLabel();
    private final JLabel nameLabel = new JLabel();
    private final JLabel subtitleLabel = new JLabel();
    private final JTextArea descriptionArea = new JTextArea();
    private final JTextArea specsArea = new JTextArea();
    private final JLabel priceLabel = new JLabel();
    private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JLabel totalLabel = new JLabel();
    private final JLabel statusLabel = new JLabel("Inventory Status: Ready");

    public IronAndDealGUI() {
        super("Iron & Deal — Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 660);
        setLocationRelativeTo(null);

        // Load Data
        manager.loadFromCSV("products.csv");
        if (manager.getAllProducts().isEmpty()) {
            seedInitialData();
        }
        refreshList();
        configureProductList();

        // Build UI
        JPanel root = new ParchmentPanel(PAPER_BG, true);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(14, 18, 14, 18));

        root.add(buildMasthead(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buildIndexPanel(),
                buildDetailSheetPanel()
        );
        splitPane.setDividerLocation(300);
        splitPane.setDividerSize(8);
        splitPane.setOpaque(false);
        splitPane.setBorder(null);
        root.add(splitPane, BorderLayout.CENTER);

        root.add(buildFooter(), BorderLayout.SOUTH);

        // Inject list into scroll pane
        JScrollPane indexScroll = (JScrollPane) ((JPanel) splitPane.getLeftComponent()).getClientProperty("indexScroll");
        indexScroll.setViewportView(productList);

        if (!items.isEmpty()) {
            productList.setSelectedIndex(0);
        }
        setContentPane(root);
    }

    private void seedInitialData() {
        manager.addProduct(new PowerTool("PT-01", "Circular Saw", 150.00, 10, 5, 1500));
        manager.addProduct(new HandTool("HT-01", "Chisel Set", 45.00, 20, 10, "High-Carbon Steel"));
        manager.addProduct(new Accessories("AC-01", "Saw Blade", 25.00, 30, 15, "7-inch Circular"));
        manager.addProduct(new SafetyGear("SG-01", "Safety Goggles", 10.00, 100, 20, "ANSI Z87.1"));
    }

    private void refreshList() {
        items.clear();
        DefaultListModel<ProductItem> listModel = new DefaultListModel<>();

        for (Product p : manager.getAllProducts()) {
            String type = mapToCategoryType(p.getCategoryName());
            ProductItem item = new ProductItem(p, type);
            items.put(p.getId(), item);
            listModel.addElement(item);
        }
        productList.setModel(listModel);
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
        JPanel panel = new ParchmentPanel(PAPER_CARD, false);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new DoubleRuleBorder(RULE_DARK, ACCENT_CRIMSON, new Insets(10, 16, 10, 16)));

        JLabel centerTitle = new JLabel("IRON & DEAL", SwingConstants.CENTER);
        centerTitle.setFont(FONT_MASTHEAD);
        centerTitle.setForeground(INK_PRIMARY);

        JLabel tagline = new JLabel("Woodworking & Hardware Supply", SwingConstants.CENTER);
        tagline.setFont(FONT_SUBHEAD);
        tagline.setForeground(INK_MUTED);
        tagline.setBorder(new EmptyBorder(4, 0, 0, 0));

        panel.add(centerTitle, BorderLayout.CENTER);
        panel.add(tagline, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildIndexPanel() {
        JPanel panel = new ParchmentPanel(PAPER_CARD, false);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new DoubleRuleBorder(RULE_DARK, null, new Insets(12, 12, 12, 12)));

        JLabel header = new JLabel("INVENTORY INDEX");
        header.setFont(FONT_SECTION);
        header.setForeground(INK_PRIMARY);
        header.setHorizontalAlignment(SwingConstants.CENTER);

        JScrollPane scroll = new JScrollPane();
        scroll.setBorder(BorderFactory.createLineBorder(RULE_DARK, 1));
        scroll.getViewport().setBackground(PAPER_CARD);
        panel.putClientProperty("indexScroll", scroll);

        JLabel note = new JLabel("Select a product to inspect details.");
        note.setFont(FONT_ITALIC);
        note.setForeground(INK_MUTED);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(note, BorderLayout.SOUTH);
        return panel;
    }

    private void configureProductList() {
        productList.setFont(FONT_BODY);
        productList.setBackground(PAPER_CARD);
        productList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        productList.setCellRenderer((_, value, index, isSelected, _) -> {
            JPanel row = new JPanel(new BorderLayout(8, 2));
            row.setBorder(new EmptyBorder(7, 8, 7, 8));
            row.setBackground(isSelected ? PAPER_SELECTED : (index % 2 == 0 ? PAPER_CARD : new Color(243, 234, 213)));

            JLabel id = new JLabel(value.id);
            id.setFont(FONT_BOLD);
            id.setForeground(ACCENT_CRIMSON);
            id.setPreferredSize(new Dimension(56, 18));

            JLabel name = new JLabel(value.name);
            name.setFont(isSelected ? FONT_BOLD : FONT_BODY);
            name.setForeground(INK_PRIMARY);

            JLabel price = new JLabel(formatCurrency(value.price));
            price.setFont(FONT_BOLD);
            price.setForeground(INK_PRIMARY);

            row.add(id, BorderLayout.WEST);
            row.add(name, BorderLayout.CENTER);
            row.add(price, BorderLayout.EAST);

            if (isSelected) {
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 1, 0, RULE_DARK),
                        new EmptyBorder(6, 8, 6, 8)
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
        JPanel topHeader = new JPanel(new BorderLayout(0, 2));
        topHeader.setOpaque(false);

        idLabel.setFont(FONT_SECTION);
        idLabel.setForeground(ACCENT_CRIMSON);

        nameLabel.setFont(FONT_TITLE);
        nameLabel.setForeground(INK_PRIMARY);
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);

        subtitleLabel.setFont(FONT_SUBHEAD);
        subtitleLabel.setForeground(INK_MUTED);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        topHeader.add(idLabel, BorderLayout.WEST);
        topHeader.add(nameLabel, BorderLayout.CENTER);
        topHeader.add(new JSeparator(), BorderLayout.SOUTH);

        // Middle
        JPanel middle = new JPanel();
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.setOpaque(false);

        EngravingPlatePanel engravingPlate = new EngravingPlatePanel(productList);
        engravingPlate.setAlignmentX(Component.CENTER_ALIGNMENT);
        engravingPlate.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));
        engravingPlate.setPreferredSize(new Dimension(480, 165));

        descriptionArea.setFont(FONT_BODY);
        descriptionArea.setForeground(INK_PRIMARY);
        descriptionArea.setBackground(PAPER_CARD);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);
        descriptionArea.setFocusable(false);

        JLabel specsHeading = new JLabel("INVENTORY DETAILS");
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

        middle.add(engravingPlate);
        middle.add(descriptionArea);
        middle.add(specsHeading);
        middle.add(Box.createVerticalStrut(4));
        middle.add(specsArea);

        // Bottom: Stock Movement
        JPanel orderBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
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

        JButton stockInButton = new JButton("Stock In");
        stockInButton.setFont(FONT_BOLD);
        stockInButton.setBackground(new Color(46, 125, 50)); // Green
        stockInButton.setForeground(Color.WHITE);
        stockInButton.setFocusPainted(false);
        stockInButton.addActionListener(_ -> stockMovement("STOCK_IN"));

        JButton stockOutButton = new JButton("Stock Out");
        stockOutButton.setFont(FONT_BOLD);
        stockOutButton.setBackground(ACCENT_CRIMSON);
        stockOutButton.setForeground(Color.WHITE);
        stockOutButton.setFocusPainted(false);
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

        JLabel terms = new JLabel("System Status: All systems operational.");
        terms.setFont(FONT_ITALIC);
        terms.setForeground(INK_MUTED);

        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(terms, BorderLayout.EAST);
        return footer;
    }

    private void displayProduct(ProductItem item) {
        idLabel.setText(item.id.toUpperCase(Locale.ROOT));
        nameLabel.setText(item.name.toUpperCase(Locale.ROOT));
        subtitleLabel.setText(item.categoryDetails);
        descriptionArea.setText(item.description);
        specsArea.setText(item.specifications);
        priceLabel.setText("Unit Price: " + formatCurrency(item.price) + " each");
        qtySpinner.setValue(1);
        refreshTotal();
        repaint();
    }

    private void refreshTotal() {
        ProductItem selected = productList.getSelectedValue();
        if (selected == null) return;
        int qty = (Integer) qtySpinner.getValue();
        totalLabel.setText("Total Value: " + formatCurrency(selected.price * qty));
    }

    private void stockMovement(String type) {
        ProductItem selected = productList.getSelectedValue();
        if (selected == null) return;

        int index = productList.getSelectedIndex();
        int qty = (Integer) qtySpinner.getValue();

        try {
            if ("STOCK_IN".equals(type)) {
                manager.stockIn(selected.id, qty);
                statusLabel.setText("Stocked In: " + qty + " × " + selected.name);
            } else {
                manager.stockOut(selected.id, qty);
                statusLabel.setText("Stocked Out: " + qty + " × " + selected.name);
            }
            // Refresh list to show new quantities
            refreshList();
            // Re-select the same item
            if (index >= 0 && index < productList.getModel().getSize()) {
                productList.setSelectedIndex(index);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Stock Error", JOptionPane.ERROR_MESSAGE);
        }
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
            String categoryDetails,
            String categoryType,
            String description,
            String specifications
    ) {
        public ProductItem(Product p, String type) {
            this(p.getId(), p.getName(), p.getCategoryName(), p.getUnitPrice(), p.getQuantity(),
                    p.getCategoryDetails(), type,
                    "Category: " + p.getCategoryName() + "\nDetails: " + p.getCategoryDetails(),
                    "ID: " + p.getId() + "\nQty: " + p.getQuantity() + "\nReorder: " + p.getReorderLevel());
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
            int w = getWidth(), h = getHeight();
            g2.setColor(INK_PRIMARY);
            g2.setStroke(new BasicStroke(2.2f));
            switch (item.categoryType()) {
                case "POWER" -> drawPowerIcon(g2, w, h);
                case "HAND" -> drawHandIcon(g2, w, h);
                case "ACCESSORY" -> drawAccessoryIcon(g2, w, h);
                case "SAFETY" -> drawSafetyIcon(g2, w, h);
            }
            g2.setFont(FONT_SMALL_CAPS);
            g2.setColor(INK_MUTED);
            g2.drawString("ITEM: " + item.id.toUpperCase(Locale.ROOT), 14, 18);
            g2.dispose();
        }

        private void drawPowerIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2, cy = h / 2;
            g2.drawOval(cx - 20, cy - 20, 40, 40);
        }

        private void drawHandIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2, cy = h / 2;
            g2.fillRect(cx - 5, cy - 20, 10, 30);
            g2.fillRect(cx - 15, cy - 25, 30, 10);
        }

        private void drawAccessoryIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2, cy = h / 2;
            g2.drawOval(cx - 10, cy - 10, 20, 20);
        }

        private void drawSafetyIcon(Graphics2D g2, int w, int h) {
            int cx = w / 2, cy = h / 2;
            g2.drawRoundRect(cx - 20, cy - 10, 40, 20, 10, 10);
        }
    }

    static void main() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            new IronAndDealGUI().setVisible(true);
        });
    }
}