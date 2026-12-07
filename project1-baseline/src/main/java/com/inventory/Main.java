package com.inventory;

import com.inventory.service.InventoryService;
import com.inventory.storage.MovementTextRepository;
import com.inventory.storage.ProductTextRepository;
import com.inventory.ui.InventoryMenu;

import java.nio.file.Path;
import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        Path dataDirectory = Path.of("data");
        ProductTextRepository productRepository =
                new ProductTextRepository(dataDirectory.resolve("products.txt"));
        MovementTextRepository movementRepository =
                new MovementTextRepository(dataDirectory.resolve("stock_movements.txt"));
        InventoryService service = new InventoryService(productRepository, movementRepository);

        try (Scanner scanner = new Scanner(System.in)) {
            new InventoryMenu(service, scanner).run();
        }
    }
}
