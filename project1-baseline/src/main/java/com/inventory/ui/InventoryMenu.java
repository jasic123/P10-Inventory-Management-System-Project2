package com.inventory.ui;

import com.inventory.model.Product;
import com.inventory.model.StockMovement;
import com.inventory.service.InventoryException;
import com.inventory.service.InventoryService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public final class InventoryMenu {
    private final InventoryService service;
    private final Scanner scanner;

    public InventoryMenu(InventoryService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void run() {
        System.out.println("==============================================");
        System.out.println("       Inventory Management System");
        System.out.println("==============================================");
        while (true) {
            printMainMenu();
            String choice = readText("Select an option: ");
            try {
                switch (choice) {
                    case "1" -> showProducts();
                    case "2" -> searchProducts();
                    case "3" -> addProduct();
                    case "4" -> updateProduct();
                    case "5" -> deleteProduct();
                    case "6" -> stockIn();
                    case "7" -> stockOut();
                    case "8" -> showLowStock();
                    case "9" -> showMovements();
                    case "0" -> {
                        System.out.println("Thank you for using Inventory Management System.");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please enter a number from 0 to 9.");
                }
            } catch (InventoryException exception) {
                System.out.println("Error: " + exception.getMessage());
            } catch (NumberFormatException exception) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("1. View all products");
        System.out.println("2. Search products");
        System.out.println("3. Add a product");
        System.out.println("4. Update a product");
        System.out.println("5. Delete a product");
        System.out.println("6. Stock in");
        System.out.println("7. Stock out");
        System.out.println("8. View low-stock products");
        System.out.println("9. View stock movements");
        System.out.println("0. Exit");
    }

    private void showProducts() {
        List<Product> products = service.getProducts();
        if (products.isEmpty()) {
            System.out.println("No products have been added yet.");
            return;
        }
        printProducts(products);
    }

    private void searchProducts() {
        String keyword = readText("Enter a product ID, name, or category: ");
        List<Product> products = service.searchProducts(keyword);
        if (products.isEmpty()) {
            System.out.println("No matching products were found.");
            return;
        }
        printProducts(products);
    }

    private void addProduct() throws InventoryException {
        String name = readText("Product name: ");
        String category = readText("Category: ");
        BigDecimal unitPrice = readBigDecimal("Unit price: ");
        int quantity = readInt("Initial quantity: ");
        int safetyStock = readInt("Safety stock: ");
        Product product = service.addProduct(name, category, unitPrice, quantity, safetyStock);
        System.out.println("Product added successfully. Generated ID: " + product.getId());
    }

    private void updateProduct() throws InventoryException {
        String id = readText("Product ID: ");
        String name = readText("New product name: ");
        String category = readText("New category: ");
        BigDecimal unitPrice = readBigDecimal("New unit price: ");
        int safetyStock = readInt("New safety stock: ");
        service.updateProduct(id, name, category, unitPrice, safetyStock);
        System.out.println("Product updated successfully.");
    }

    private void deleteProduct() throws InventoryException {
        String id = readText("Product ID to delete: ");
        Product deleted = service.deleteProduct(id);
        System.out.println("Deleted product: " + deleted.getName());
    }

    private void stockIn() throws InventoryException {
        String id = readText("Product ID: ");
        int quantity = readInt("Quantity to add: ");
        String note = readOptionalText("Note: ");
        service.stockIn(id, quantity, note);
        System.out.println("Stock-in recorded successfully.");
    }

    private void stockOut() throws InventoryException {
        String id = readText("Product ID: ");
        int quantity = readInt("Quantity to remove: ");
        String note = readOptionalText("Note: ");
        service.stockOut(id, quantity, note);
        System.out.println("Stock-out recorded successfully.");
    }

    private void showLowStock() {
        List<Product> products = service.getLowStockProducts();
        if (products.isEmpty()) {
            System.out.println("No products are currently below their safety stock.");
            return;
        }
        printProducts(products);
    }

    private void showMovements() {
        List<StockMovement> movements = service.getMovements();
        if (movements.isEmpty()) {
            System.out.println("No stock movements have been recorded yet.");
            return;
        }
        System.out.printf("%-12s %-10s %-9s %6s %-19s %s%n",
                "Movement", "Product", "Type", "Qty", "Timestamp", "Note");
        for (StockMovement movement : movements) {
            System.out.println(movement);
        }
    }

    private void printProducts(List<Product> products) {
        System.out.printf("%-10s %-24s %-14s %9s %8s %8s %s%n",
                "ID", "Name", "Category", "Price", "Qty", "Safety", "Status");
        for (Product product : products) {
            System.out.println(product);
        }
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        while (value.isEmpty()) {
            System.out.print("Input cannot be empty. " + prompt);
            value = scanner.nextLine().trim();
        }
        return value;
    }

    private String readOptionalText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        return Integer.parseInt(readText(prompt));
    }

    private BigDecimal readBigDecimal(String prompt) {
        return new BigDecimal(readText(prompt));
    }
}
