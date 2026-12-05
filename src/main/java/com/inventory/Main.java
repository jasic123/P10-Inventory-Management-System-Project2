package com.inventory;

import com.inventory.controller.InventoryController;
import com.inventory.dao.DerbyProductDAO;
import com.inventory.dao.DerbyStockMovementDAO;
import com.inventory.persistence.Database;
import com.inventory.service.InventoryService;
import com.inventory.ui.InventoryFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        try {
            Path path = Path.of(System.getProperty("inventory.db.path", "data/inventory-db"));
            Database database = new Database(path);
            Runtime.getRuntime().addShutdownHook(new Thread(database::close));
            InventoryService service = new InventoryService(database,
                    new DerbyProductDAO(database), new DerbyStockMovementDAO(database));
            InventoryController controller = new InventoryController(service);
            SwingUtilities.invokeLater(() -> new InventoryFrame(controller).setVisible(true));
        } catch (RuntimeException exception) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "The inventory database could not be opened.\n" + exception.getMessage(),
                    "Startup error", JOptionPane.ERROR_MESSAGE));
        }
    }
}
