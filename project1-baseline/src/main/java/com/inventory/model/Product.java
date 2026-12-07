package com.inventory.model;

import java.math.BigDecimal;
import java.util.Objects;

public final class Product {
    private final String id;
    private String name;
    private String category;
    private BigDecimal unitPrice;
    private int quantity;
    private int safetyStock;

    public Product(String id, String name, String category, BigDecimal unitPrice, int quantity, int safetyStock) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.category = Objects.requireNonNull(category, "category");
        this.unitPrice = Objects.requireNonNull(unitPrice, "unitPrice");
        this.quantity = quantity;
        this.safetyStock = safetyStock;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getSafetyStock() {
        return safetyStock;
    }

    public void setSafetyStock(int safetyStock) {
        this.safetyStock = safetyStock;
    }

    public boolean isLowStock() {
        return quantity <= safetyStock;
    }

    public String toCsv() {
        return String.join("|", id, name, category, unitPrice.toPlainString(),
                Integer.toString(quantity), Integer.toString(safetyStock));
    }

    public static Product fromCsv(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid product record: " + line);
        }
        return new Product(parts[0], parts[1], parts[2], new BigDecimal(parts[3]),
                Integer.parseInt(parts[4]), Integer.parseInt(parts[5]));
    }

    @Override
    public String toString() {
        return String.format("%-10s %-24s %-14s %9.2f %8d %8d %s",
                id, name, category, unitPrice, quantity, safetyStock,
                isLowStock() ? "LOW STOCK" : "OK");
    }
}
