package com.inventory.service;

import com.inventory.dao.DerbyProductDAO;
import com.inventory.dao.DerbyStockMovementDAO;
import com.inventory.model.Product;
import com.inventory.model.StockMovement;
import com.inventory.persistence.Database;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class InventoryService {
    private final Database database;
    private final DerbyProductDAO products;
    private final DerbyStockMovementDAO movements;

    public InventoryService(Database database, DerbyProductDAO products,
                            DerbyStockMovementDAO movements) {
        this.database = database;
        this.products = products;
        this.movements = movements;
    }

    public List<Product> getProducts() { return products.findAll(); }
    public List<Product> searchProducts(String keyword) {
        return products.search(keyword == null ? "" : keyword.trim());
    }
    public List<Product> getLowStockProducts() { return products.findLowStock(); }
    public List<StockMovement> getMovements() { return movements.findAllNewestFirst(); }

    public Product addProduct(String name, String category, BigDecimal price,
                              int quantity, int safetyStock) throws InventoryException {
        validateProduct(name, category, price, quantity, safetyStock);
        String id = createProductId(name);
        Product product = new Product(id, name.trim(), category.trim(), price, quantity, safetyStock);
        try {
            database.transaction(connection -> {
                products.insert(connection, product);
                if (quantity > 0) {
                    movements.insert(connection, newMovement(id,
                            StockMovement.MovementType.STOCK_IN, quantity, "Initial stock"));
                }
                return null;
            });
            return product;
        } catch (RuntimeException exception) {
            throw new InventoryException("Unable to add product: " + exception.getMessage());
        }
    }

    public Product updateProduct(String id, String name, String category,
                                 BigDecimal price, int safetyStock) throws InventoryException {
        Product product = requireProduct(id);
        validateProduct(name, category, price, product.getQuantity(), safetyStock);
        product.setName(name.trim());
        product.setCategory(category.trim());
        product.setUnitPrice(price);
        product.setSafetyStock(safetyStock);
        try {
            products.update(product);
            return product;
        } catch (RuntimeException exception) {
            throw new InventoryException("Unable to update product: " + exception.getMessage());
        }
    }

    public void deleteProduct(String id) throws InventoryException {
        Product product = requireProduct(id);
        if (movements.hasMovements(product.getId())) {
            throw new InventoryException("This product has stock history and cannot be deleted.");
        }
        products.deleteById(product.getId());
    }

    public Product stockIn(String id, int quantity, String note) throws InventoryException {
        return changeStock(id, quantity, note, StockMovement.MovementType.STOCK_IN);
    }

    public Product stockOut(String id, int quantity, String note) throws InventoryException {
        return changeStock(id, quantity, note, StockMovement.MovementType.STOCK_OUT);
    }

    private Product changeStock(String id, int quantity, String note,
                                StockMovement.MovementType type) throws InventoryException {
        Product current = requireProduct(id);
        if (quantity <= 0) throw new InventoryException("Movement quantity must be greater than zero.");
        String normalizedNote = normalizeNote(note);
        validateSingleLine(normalizedNote, "Movement note", 500);
        if (type == StockMovement.MovementType.STOCK_OUT && quantity > current.getQuantity()) {
            throw new InventoryException("Insufficient stock. Available quantity: " + current.getQuantity() + ".");
        }
        if (type == StockMovement.MovementType.STOCK_IN
                && quantity > Integer.MAX_VALUE - current.getQuantity()) {
            throw new InventoryException("Stock-in quantity exceeds the supported limit.");
        }

        int expectedQuantity = type == StockMovement.MovementType.STOCK_IN
                ? current.getQuantity() + quantity : current.getQuantity() - quantity;
        Product expected = new Product(current.getId(), current.getName(), current.getCategory(),
                current.getUnitPrice(), expectedQuantity, current.getSafetyStock());
        try {
            database.transaction(connection -> {
                Product latest = products.findById(connection, current.getId())
                        .orElseThrow(() -> new SQLException("Product no longer exists."));
                if (type == StockMovement.MovementType.STOCK_OUT
                        && quantity > latest.getQuantity()) {
                    throw new SQLException("Insufficient stock. Available quantity: "
                            + latest.getQuantity() + ".");
                }
                int changedQuantity = type == StockMovement.MovementType.STOCK_IN
                        ? Math.addExact(latest.getQuantity(), quantity)
                        : latest.getQuantity() - quantity;
                Product changed = new Product(latest.getId(), latest.getName(), latest.getCategory(),
                        latest.getUnitPrice(), changedQuantity, latest.getSafetyStock());
                products.update(connection, changed);
                movements.insert(connection, newMovement(latest.getId(), type, quantity, normalizedNote));
                return null;
            });
            return expected;
        } catch (RuntimeException exception) {
            throw new InventoryException("Unable to record stock movement: " + exception.getMessage());
        }
    }

    private Product requireProduct(String id) throws InventoryException {
        if (id == null || id.isBlank()) throw new InventoryException("Product ID is required.");
        return products.findById(id.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new InventoryException("No product was found with ID " + id + "."));
    }

    private StockMovement newMovement(String productId, StockMovement.MovementType type,
                                      int quantity, String note) {
        return new StockMovement(UUID.randomUUID().toString(), productId, type, quantity,
                LocalDateTime.now(), normalizeNote(note));
    }

    private String normalizeNote(String note) {
        return note == null ? "" : note.trim();
    }

    private String createProductId(String name) {
        String prefix = name.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT);
        prefix = prefix.length() < 3 ? "PRD" : prefix.substring(0, 3);
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    private void validateProduct(String name, String category, BigDecimal price,
                                 int quantity, int safetyStock) throws InventoryException {
        if (name == null || name.trim().isEmpty()) throw new InventoryException("Product name is required.");
        if (category == null || category.trim().isEmpty()) throw new InventoryException("Category is required.");
        validateSingleLine(name, "Product name", 120);
        validateSingleLine(category, "Category", 80);
        if (price == null || price.signum() < 0) throw new InventoryException("Unit price cannot be negative.");
        BigDecimal normalizedPrice = price.stripTrailingZeros();
        if (normalizedPrice.scale() > 2) {
            throw new InventoryException("Unit price supports at most 2 decimal places.");
        }
        int integerDigits = normalizedPrice.signum() == 0 ? 1
                : normalizedPrice.precision() - normalizedPrice.scale();
        if (integerDigits > 10) {
            throw new InventoryException("Unit price cannot exceed 9999999999.99.");
        }
        if (quantity < 0 || safetyStock < 0) throw new InventoryException("Quantity and safety stock cannot be negative.");
    }

    private void validateSingleLine(String value, String field, int maxLength) throws InventoryException {
        if (value != null && (value.contains("\n") || value.contains("\r"))) {
            throw new InventoryException(field + " cannot contain line breaks.");
        }
        if (value != null && value.trim().length() > maxLength) {
            throw new InventoryException(field + " cannot exceed " + maxLength + " characters.");
        }
    }
}
