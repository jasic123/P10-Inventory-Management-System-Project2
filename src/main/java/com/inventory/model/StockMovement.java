package com.inventory.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class StockMovement {
    public enum MovementType {
        STOCK_IN,
        STOCK_OUT
    }

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final String movementId;
    private final String productId;
    private final MovementType type;
    private final int quantity;
    private final LocalDateTime timestamp;
    private final String note;

    public StockMovement(String movementId, String productId, MovementType type, int quantity,
                         LocalDateTime timestamp, String note) {
        this.movementId = Objects.requireNonNull(movementId, "movementId");
        this.productId = Objects.requireNonNull(productId, "productId");
        this.type = Objects.requireNonNull(type, "type");
        this.quantity = quantity;
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.note = note == null ? "" : note;
    }

    public String getMovementId() {
        return movementId;
    }

    public String getProductId() {
        return productId;
    }

    public MovementType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getNote() {
        return note;
    }

    public String toCsv() {
        return String.join("|", movementId, productId, type.name(),
                Integer.toString(quantity), timestamp.format(FORMAT), note);
    }

    public static StockMovement fromCsv(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid movement record: " + line);
        }
        return new StockMovement(parts[0], parts[1], MovementType.valueOf(parts[2]),
                Integer.parseInt(parts[3]), LocalDateTime.parse(parts[4], FORMAT), parts[5]);
    }

    @Override
    public String toString() {
        return String.format("%-12s %-10s %-9s %6d %s %s",
                movementId, productId, type, quantity, timestamp.format(FORMAT), note);
    }
}
