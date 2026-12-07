package com.inventory.service;

import com.inventory.model.Product;
import com.inventory.model.StockMovement;
import com.inventory.storage.DataRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class InventoryService {
    private final DataRepository<Product> productRepository;
    private final DataRepository<StockMovement> movementRepository;
    private final Map<String, Product> products = new LinkedHashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    public InventoryService(DataRepository<Product> productRepository,
                            DataRepository<StockMovement> movementRepository) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        for (Product product : productRepository.loadAll()) {
            products.put(product.getId(), product);
        }
        movements.addAll(movementRepository.loadAll());
    }

    public List<Product> getProducts() {
        return products.values().stream()
                .sorted(Comparator.comparing(Product::getId))
                .toList();
    }

    public List<StockMovement> getMovements() {
        return movements.stream()
                .sorted(Comparator.comparing(StockMovement::getTimestamp).reversed())
                .toList();
    }

    public Product addProduct(String name, String category, BigDecimal unitPrice,
                              int quantity, int safetyStock) throws InventoryException {
        validateProductValues(name, category, unitPrice, quantity, safetyStock);
        String id = createProductId(name);
        Product product = new Product(id, name.trim(), category.trim(), unitPrice, quantity, safetyStock);
        products.put(id, product);
        save();
        return product;
    }

    public Product updateProduct(String id, String name, String category,
                                 BigDecimal unitPrice, int safetyStock) throws InventoryException {
        Product product = requireProduct(id);
        validateProductValues(name, category, unitPrice, product.getQuantity(), safetyStock);
        product.setName(name.trim());
        product.setCategory(category.trim());
        product.setUnitPrice(unitPrice);
        product.setSafetyStock(safetyStock);
        save();
        return product;
    }

    public Product deleteProduct(String id) throws InventoryException {
        Product product = products.remove(normalizeId(id));
        if (product == null) {
            throw new InventoryException("No product was found with ID " + id + ".");
        }
        save();
        return product;
    }

    public Product stockIn(String id, int quantity, String note) throws InventoryException {
        Product product = requireProduct(id);
        if (quantity <= 0) {
            throw new InventoryException("Stock-in quantity must be greater than zero.");
        }
        product.setQuantity(product.getQuantity() + quantity);
        movements.add(new StockMovement(UUID.randomUUID().toString().substring(0, 8),
                product.getId(), StockMovement.MovementType.STOCK_IN, quantity,
                LocalDateTime.now(), note));
        save();
        return product;
    }

    public Product stockOut(String id, int quantity, String note) throws InventoryException {
        Product product = requireProduct(id);
        if (quantity <= 0) {
            throw new InventoryException("Stock-out quantity must be greater than zero.");
        }
        if (product.getQuantity() < quantity) {
            throw new InventoryException("Insufficient stock. Available quantity: " + product.getQuantity() + ".");
        }
        product.setQuantity(product.getQuantity() - quantity);
        movements.add(new StockMovement(UUID.randomUUID().toString().substring(0, 8),
                product.getId(), StockMovement.MovementType.STOCK_OUT, quantity,
                LocalDateTime.now(), note));
        save();
        return product;
    }

    public List<Product> searchProducts(String keyword) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return getProducts().stream()
                .filter(product -> product.getId().toLowerCase(Locale.ROOT).contains(query)
                        || product.getName().toLowerCase(Locale.ROOT).contains(query)
                        || product.getCategory().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public List<Product> getLowStockProducts() {
        return getProducts().stream().filter(Product::isLowStock).toList();
    }

    private Product requireProduct(String id) throws InventoryException {
        Product product = products.get(normalizeId(id));
        if (product == null) {
            throw new InventoryException("No product was found with ID " + id + ".");
        }
        return product;
    }

    private String normalizeId(String id) {
        return id == null ? "" : id.trim().toUpperCase(Locale.ROOT);
    }

    private String createProductId(String name) {
        String prefix = name.trim().replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT);
        if (prefix.length() < 3) {
            prefix = "PRD";
        } else {
            prefix = prefix.substring(0, 3);
        }
        String candidate;
        do {
            candidate = prefix + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase(Locale.ROOT);
        } while (products.containsKey(candidate));
        return candidate;
    }

    private void validateProductValues(String name, String category, BigDecimal unitPrice,
                                       int quantity, int safetyStock) throws InventoryException {
        if (name == null || name.trim().isEmpty()) {
            throw new InventoryException("Product name is required.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new InventoryException("Product category is required.");
        }
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new InventoryException("Unit price cannot be negative.");
        }
        if (quantity < 0 || safetyStock < 0) {
            throw new InventoryException("Quantity and safety stock cannot be negative.");
        }
    }

    private void save() {
        productRepository.saveAll(getProducts());
        movementRepository.saveAll(movements);
    }
}
