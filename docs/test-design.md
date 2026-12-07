# Project 2 Test Design

## Test environment

- Framework: JUnit 4.13.2
- Test class: `com.inventory.service.InventoryServiceTest`
- Database: a fresh embedded Derby database in a JUnit `TemporaryFolder` for each test
- Setup: the test opens `Database`, `DerbyProductDAO`, `DerbyStockMovementDAO`, and `InventoryService`
- Teardown: the database is closed after each test

Run the suite with:

```text
mvn clean test
```

Current result: **18 tests, 0 failures, 0 errors, 0 skipped**.

## Test matrix

| # | Test method | Feature tested | Case type | Main assertion |
|---|---|---|---|---|
| 1 | `addProductStoresInitialStockAndMovement` | Add a product and create its initial movement | Normal | Stored quantity is 8 and one `Initial stock` movement exists. |
| 2 | `stockInChangesQuantityAndAddsMovement` | Stock-in quantity update | Normal | Quantity changes from 5 to 9 and a second movement is stored. |
| 3 | `stockOutRejectsInsufficientQuantityWithoutChangingData` | Stock-out validation | Invalid | Stock-out of 4 from quantity 3 is rejected and leaves data unchanged. |
| 4 | `lowStockIncludesQuantityEqualToSafetyStock` | Low-stock boundary | Boundary | A product at exactly its safety stock is included. |
| 5 | `searchFindsIdNameAndCategory` | Search by ID, name, and category | Normal | Each supported search field finds the product. |
| 6 | `productWithMovementHistoryCannotBeDeleted` | Delete rule / audit trail | Invalid | A product with movement history remains in the database. |
| 7 | `derbyDataSurvivesReopeningDatabase` | Persistence across restart | Normal | Quantity and movement records survive closing and reopening Derby. |
| 8 | `overlongMovementNoteIsRejectedClearlyAndLeavesStockUnchanged` | Movement-note maximum length | Invalid | A 501-character note is rejected and stock is unchanged. |
| 9 | `productNameBeyondDatabaseLimitGetsValidationMessage` | Product-name maximum length | Boundary / invalid | A 121-character name is rejected before SQL execution. |
| 10 | `schemaBoundaryValuesAreAccepted` | Database field boundaries | Boundary | Maximum accepted name, category, and price values are stored. |
| 11 | `rejectsPriceWithMoreThanTwoMeaningfulDecimalPlaces` | Price scale validation | Invalid | A price with three meaningful decimal places is rejected. |
| 12 | `stockInAtIntegerLimitIsAcceptedButOverflowIsRejected` | Integer overflow protection | Boundary / invalid | `Integer.MAX_VALUE` is accepted; one additional unit is rejected. |
| 13 | `noteAtDatabaseLengthLimitIsAccepted` | Movement-note maximum length | Boundary | A 500-character note is stored successfully. |
| 14 | `noteAtLengthLimitWithTrailingSpacesIsTrimmedAndAccepted` | Movement-note normalization | Boundary | A 500-character note with trailing spaces is trimmed and accepted. |
| 15 | `databaseFieldsCanContainTheTextFileDelimiter` | Database text handling | Normal | `|` characters in names and categories do not corrupt persisted data. |
| 16 | `transactionRollsBackStockUpdateWhenMovementInsertFails` | Transaction rollback | Invalid / failure path | A failed movement insert rolls back the product quantity update. |
| 17 | `stockOutCanReduceInventoryExactlyToZero` | Stock-out boundary | Boundary | Stock can reach zero without becoming negative. |
| 18 | `zeroMovementQuantityIsRejected` | Quantity validation | Invalid | Zero quantity is rejected for both stock-in and stock-out. |

## Coverage summary

The suite covers both required areas:

- **Database operations:** insert, update, search, low-stock query, movement history, restart persistence, schema boundaries, and transaction rollback.
- **Key business logic:** stock-in, stock-out, insufficient stock, zero quantity, low-stock boundary, deletion restriction, price validation, name/category limits, and movement-note normalization.

## Remaining manual checks

Automated tests do not replace GUI usability checks. Before submission, still verify manually:

- Window layout and readability at the minimum window size.
- Add/edit dialog validation messages.
- Delete confirmation behavior.
- Switching between product and movement-history tabs.
- Persistence after closing and reopening the desktop application.
