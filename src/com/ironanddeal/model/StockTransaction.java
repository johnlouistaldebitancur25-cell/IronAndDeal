package com.ironanddeal.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StockTransaction {
    // Private fields with getters only — transactions are immutable records
    private final String type;        // "ADD", "STOCK_IN", "STOCK_OUT", "UPDATE", "DELETE"
    private final String productId;
    private final int quantity;
    private final String timestamp;

    public StockTransaction(String type, String productId, int quantity) {
        this.type = type;
        this.productId = productId;
        this.quantity = quantity;
        // Auto-generate a readable timestamp so you don't have to pass one in
        this.timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getType()      { return type; }
    public String getProductId() { return productId; }
    public int getQuantity()     { return quantity; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("%s | %-10s | Product: %-8s | Qty: %d",
                             timestamp, type, productId, quantity);
    }
}
