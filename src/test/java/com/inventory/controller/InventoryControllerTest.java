package com.inventory.controller;

import com.inventory.dao.DerbyProductDAO;
import com.inventory.dao.DerbyStockMovementDAO;
import com.inventory.model.Product;
import com.inventory.persistence.Database;
import com.inventory.service.InventoryException;
import com.inventory.service.InventoryService;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;

public class InventoryControllerTest {
    @Rule public final TemporaryFolder folder = new TemporaryFolder();
    private Database database;
    private InventoryController controller;

    @Before public void setUp() throws Exception {
        database = new Database(folder.newFolder("ui-test").toPath().resolve("db"));
        controller = new InventoryController(new InventoryService(database,
                new DerbyProductDAO(database), new DerbyStockMovementDAO(database)));
    }

    @After public void tearDown() { database.close(); }

    @Test public void productAndStockWorkflowReturnsUpdatedResults() throws Exception {
        controller.addProduct("Mouse", "Accessories", "12.50", "5", "3");
        Product product = controller.search("mouse").get(0);
        controller.updateProduct(product.getId(), "Wireless Mouse", "Peripherals", "15.00", "4");
        controller.stockIn(product.getId(), "2", "delivery");
        controller.stockOut(product.getId(), "3", "order");

        Product updated = controller.products().get(0);
        assertEquals("Wireless Mouse", updated.getName());
        assertEquals(4, updated.getQuantity());
        assertEquals(1, controller.lowStock().size());
        assertEquals(3, controller.movements().size());
    }

    @Test public void invalidNumberReportsErrorAndDoesNotCreateProduct() {
        InventoryException error = assertThrows(InventoryException.class,
                () -> controller.addProduct("Mouse", "Accessories", "abc", "5", "3"));
        assertTrue(error.getMessage().contains("valid numbers"));
        assertTrue(controller.products().isEmpty());
    }

    @Test public void insufficientStockLeavesQuantityAndHistoryUnchanged() throws Exception {
        controller.addProduct("Cable", "Accessories", "2.00", "2", "1");
        String id = controller.products().get(0).getId();
        InventoryException error = assertThrows(InventoryException.class,
                () -> controller.stockOut(id, "3", "order"));
        assertTrue(error.getMessage().contains("Insufficient stock"));
        assertEquals(2, controller.products().get(0).getQuantity());
        assertEquals(1, controller.movements().size());
    }

    @Test public void deleteProductWithoutHistoryRemovesIt() throws Exception {
        controller.addProduct("Empty item", "Accessories", "1.00", "0", "0");
        controller.deleteProduct(controller.products().get(0).getId());
        assertTrue(controller.products().isEmpty());
    }
}
