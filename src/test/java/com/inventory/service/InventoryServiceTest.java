package com.inventory.service;

import com.inventory.dao.DerbyProductDAO;
import com.inventory.dao.DerbyStockMovementDAO;
import com.inventory.dao.ProductDao;
import com.inventory.dao.StockMovementDao;
import com.inventory.model.Product;
import com.inventory.persistence.Database;
import com.inventory.persistence.PersistenceException;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class InventoryServiceTest {
    @Rule public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private Path databasePath;
    private Database database;
    private InventoryService service;
    private ProductDao productDAO;
    private StockMovementDao movementDAO;

    @Before
    public void setUp() throws Exception {
        databasePath = temporaryFolder.newFolder("derby").toPath().resolve("inventory");
        openService();
    }

    @After
    public void tearDown() {
        if (database != null) database.close();
    }

    @Test
    public void addProductStoresInitialStockAndMovement() throws Exception {
        Product product = service.addProduct("Keyboard", "Accessories", new BigDecimal("49.90"), 8, 3);

        assertEquals(8, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals(1, service.getMovements().size());
        assertEquals("Initial stock", service.getMovements().get(0).getNote());
    }

    @Test
    public void stockInChangesQuantityAndAddsMovement() throws Exception {
        Product product = addSample(5, 2);
        service.stockIn(product.getId(), 4, "delivery");

        assertEquals(9, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals(2, movementDAO.findAllNewestFirst().size());
    }

    @Test
    public void stockOutRejectsInsufficientQuantityWithoutChangingData() throws Exception {
        Product product = addSample(3, 1);

        assertThrows(InventoryException.class,
                () -> service.stockOut(product.getId(), 4, "order"));

        assertEquals(3, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals(1, movementDAO.findAllNewestFirst().size());
    }

    @Test
    public void lowStockIncludesQuantityEqualToSafetyStock() throws Exception {
        Product product = addSample(4, 4);

        assertEquals(product.getId(), service.getLowStockProducts().get(0).getId());
    }

    @Test
    public void searchFindsIdNameAndCategory() throws Exception {
        Product product = addSample(5, 1);

        assertEquals(product.getId(), service.searchProducts(product.getId()).get(0).getId());
        assertEquals(1, service.searchProducts("Keyboard").size());
        assertEquals(1, service.searchProducts("Accessories").size());
    }

    @Test
    public void productWithMovementHistoryCannotBeDeleted() throws Exception {
        Product product = addSample(1, 0);

        assertThrows(InventoryException.class, () -> service.deleteProduct(product.getId()));
        assertTrue(productDAO.findById(product.getId()).isPresent());
    }

    @Test
    public void derbyDataSurvivesReopeningDatabase() throws Exception {
        Product product = addSample(6, 2);
        database.close();
        database = null;

        openService();

        assertEquals(6, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertFalse(service.getMovements().isEmpty());
    }

    @Test
    public void overlongMovementNoteIsRejectedClearlyAndLeavesStockUnchanged() throws Exception {
        Product product = addSample(5, 1);

        InventoryException error = assertThrows(InventoryException.class,
                () -> service.stockOut(product.getId(), 2, "n".repeat(501)));

        assertTrue(error.getMessage().contains("Movement note cannot exceed 500 characters."));
        assertEquals(5, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals(1, movementDAO.findAllNewestFirst().size());
    }

    @Test
    public void productNameBeyondDatabaseLimitGetsValidationMessage() {
        InventoryException error = assertThrows(InventoryException.class,
                () -> service.addProduct("N".repeat(121), "Accessories",
                        new BigDecimal("1.00"), 0, 0));

        assertTrue(error.getMessage().contains("Product name cannot exceed 120 characters."));
    }

    @Test
    public void schemaBoundaryValuesAreAccepted() throws Exception {
        String maxName = "N".repeat(120);
        String maxCategory = "C".repeat(80);
        Product product = service.addProduct(maxName, maxCategory,
                new BigDecimal("9999999999.99"), 0, 0);

        assertEquals(120, product.getName().length());
        assertEquals(80, product.getCategory().length());
        assertEquals(0, service.getMovements().size());
    }

    @Test
    public void rejectsPriceWithMoreThanTwoMeaningfulDecimalPlaces() {
        InventoryException error = assertThrows(InventoryException.class,
                () -> service.addProduct("Keyboard", "Accessories",
                        new BigDecimal("1.001"), 0, 0));

        assertTrue(error.getMessage().contains("at most 2 decimal places"));
    }

    @Test
    public void stockInAtIntegerLimitIsAcceptedButOverflowIsRejected() throws Exception {
        Product product = addSample(Integer.MAX_VALUE - 1, 0);

        service.stockIn(product.getId(), 1, "boundary");
        assertEquals(Integer.MAX_VALUE, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertThrows(InventoryException.class, () -> service.stockIn(product.getId(), 1, "overflow"));
        assertEquals(Integer.MAX_VALUE, productDAO.findById(product.getId()).orElseThrow().getQuantity());
    }

    @Test
    public void noteAtDatabaseLengthLimitIsAccepted() throws Exception {
        Product product = addSample(1, 0);
        service.stockIn(product.getId(), 1, "n".repeat(500));

        assertEquals(2, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals(2, movementDAO.findAllNewestFirst().size());
    }

    @Test
    public void noteAtLengthLimitWithTrailingSpacesIsTrimmedAndAccepted() throws Exception {
        Product product = addSample(1, 0);
        String note = "n".repeat(500) + "     ";

        service.stockIn(product.getId(), 1, note);

        assertEquals(2, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals("n".repeat(500), movementDAO.findAllNewestFirst().get(0).getNote());
    }

    @Test
    public void databaseFieldsCanContainTheTextFileDelimiter() throws Exception {
        Product product = service.addProduct("Cable | Adapter", "USB | HDMI",
                new BigDecimal("12.50"), 0, 0);

        assertEquals("Cable | Adapter", productDAO.findById(product.getId()).orElseThrow().getName());
        assertEquals("USB | HDMI", productDAO.findById(product.getId()).orElseThrow().getCategory());
    }

    @Test
    public void transactionRollsBackStockUpdateWhenMovementInsertFails() throws Exception {
        Product product = addSample(5, 1);
        var existingMovement = movementDAO.findAllNewestFirst().get(0);
        Product changed = new Product(product.getId(), product.getName(), product.getCategory(),
                product.getUnitPrice(), 1, product.getSafetyStock());

        assertThrows(PersistenceException.class, () -> database.transaction(connection -> {
            productDAO.update(connection, changed);
            movementDAO.insert(connection, existingMovement);
            return null;
        }));

        assertEquals(5, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals(1, movementDAO.findAllNewestFirst().size());
    }

    @Test
    public void stockOutCanReduceInventoryExactlyToZero() throws Exception {
        Product product = addSample(3, 1);

        service.stockOut(product.getId(), 3, "exact depletion");

        assertEquals(0, productDAO.findById(product.getId()).orElseThrow().getQuantity());
        assertEquals(2, movementDAO.findAllNewestFirst().size());
    }

    @Test
    public void zeroMovementQuantityIsRejected() throws Exception {
        Product product = addSample(3, 1);

        assertThrows(InventoryException.class, () -> service.stockIn(product.getId(), 0, "invalid"));
        assertThrows(InventoryException.class, () -> service.stockOut(product.getId(), 0, "invalid"));
        assertEquals(3, productDAO.findById(product.getId()).orElseThrow().getQuantity());
    }

    private Product addSample(int quantity, int safetyStock) throws InventoryException {
        return service.addProduct("Keyboard", "Accessories", new BigDecimal("49.90"),
                quantity, safetyStock);
    }

    private void openService() {
        database = new Database(databasePath);
        productDAO = new DerbyProductDAO(database);
        movementDAO = new DerbyStockMovementDAO(database);
        service = new InventoryService(database, productDAO, movementDAO);
    }
}
