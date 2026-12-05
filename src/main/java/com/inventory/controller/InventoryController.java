package com.inventory.controller;

import com.inventory.model.Product;
import com.inventory.model.StockMovement;
import com.inventory.service.InventoryException;
import com.inventory.service.InventoryService;

import java.math.BigDecimal;
import java.util.List;

public final class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    public List<Product> products() { return service.getProducts(); }
    public List<Product> search(String keyword) { return service.searchProducts(keyword); }
    public List<Product> lowStock() { return service.getLowStockProducts(); }
    public List<StockMovement> movements() { return service.getMovements(); }

    public void addProduct(String name, String category, String price,
                           String quantity, String safetyStock) throws InventoryException {
        try {
            service.addProduct(name, category, new BigDecimal(price),
                    Integer.parseInt(quantity), Integer.parseInt(safetyStock));
        } catch (NumberFormatException exception) {
            throw new InventoryException("Enter valid numbers for price, quantity, and safety stock.");
        }
    }

    public void updateProduct(String id, String name, String category, String price,
                              String safetyStock) throws InventoryException {
        try {
            service.updateProduct(id, name, category, new BigDecimal(price),
                    Integer.parseInt(safetyStock));
        } catch (NumberFormatException exception) {
            throw new InventoryException("Enter valid numbers for price and safety stock.");
        }
    }

    public void deleteProduct(String id) throws InventoryException { service.deleteProduct(id); }

    public void stockIn(String id, String quantity, String note) throws InventoryException {
        service.stockIn(id, parseQuantity(quantity), note);
    }

    public void stockOut(String id, String quantity, String note) throws InventoryException {
        service.stockOut(id, parseQuantity(quantity), note);
    }

    private int parseQuantity(String value) throws InventoryException {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException exception) {
            throw new InventoryException("Enter a whole number for quantity.");
        }
    }
}
