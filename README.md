# Inventory Management System

Assignment 2 extension of the Project 1 inventory system. It provides a Swing GUI and stores products and stock movements in an embedded Apache Derby database.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer
- No separate Derby server is required

## Build and run

From this project directory:

```text
mvn clean test
mvn exec:java
```

The application creates `data/inventory-db` and its tables on first launch. To use a different local database directory, set the `inventory.db.path` Java system property. Keep the database outside `src/main/resources` so it remains writable after packaging.

## Current features

- Add, edit, delete, and search products
- Record stock-in and stock-out operations
- Reject invalid quantities and stock-outs that exceed available stock
- View current stock, low-stock products, and stock movement history
- Persist data across application restarts
- Run JUnit 4 tests for business rules, controller workflows, and Derby persistence

Initial quantity is recorded as an `STOCK_IN` movement. A product with movement history cannot be deleted, preserving its audit trail.

The current JUnit 4 suite contains 22 tests: 18 service/database tests and 4 controller workflow tests.

## Architecture

`ui` contains Swing screens, `controller` coordinates UI actions, `service` enforces business rules, `model` contains domain objects, `dao` contains JDBC data access, and `persistence` initializes Derby and manages transactions. Stock quantity updates and their movement records commit or roll back together.

## Documentation

- [Architecture](docs/architecture.md)
- [Test design](docs/test-design.md)
- [Project 1 baseline](project1-baseline/README.md)

## Before submission

- Review the generated AI-assisted code and complete your own student-authored reflections in the course template.
- Commit the work incrementally under the team members' own Git identities and include `.git` in the submission ZIP.
- Update the Assignment 2 report with actual screenshots, commit hashes, test names, AI usage, and contribution details.
- Record a video of at most 10 minutes; every member must speak, and the video must show one AI-generated defect, its fixing commit, and its test.
## Project 1 baseline

The original Project 1 CUI implementation and design artifacts are preserved in `project1-baseline/` for traceability. That folder has its own Maven build and is not part of the root Project 2 build.

