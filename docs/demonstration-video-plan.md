# Project 2 Demonstration Video Plan

## Target

- Maximum length: 10 minutes.
- Target length: 8-9 minutes.
- Both team members must speak.
- Recording should show the running application, relevant code, and one defect with its fixing commit and test.

## Suggested speaking split

| Time | Section | Speaker | Content |
|---|---|---|---|
| 0:00-0:45 | Introduction | Jiajun Wang | Project title, group P10, topic continuity from Project 1, and what Project 2 adds. |
| 0:45-2:00 | GenAI usage | Jiajun Wang | Tools used, what GenAI generated, what the team checked or changed. |
| 2:00-5:15 | System demonstration | Angzhan Wu | Add, edit, search, stock-in, stock-out, low-stock filter, movement history, and persistence. |
| 5:15-6:45 | UI revision evidence | Angzhan Wu | Show the form-retention behavior and the selection-dependent action buttons before/after the fix. |
| 6:45-8:15 | Defect found and fixed | Jiajun Wang | Show commit `deae481`, explain the movement-note normalization bug, and run the regression test. |
| 8:15-9:15 | Code structure | Angzhan Wu | Explain `ui` -> `controller` -> `service` -> `dao` -> `persistence` and the transaction boundary. |
| 9:15-9:45 | Conclusion | Jiajun Wang | Summarize what was learned, state that 22 JUnit tests pass, and show the final checklist. |

The split is a suggestion; either member may swap sections as long as both speak and every required item is covered.

## Recording sequence

### 1. Introduction

- State the project title and group ID.
- Explain that Project 2 continues the Project 1 Inventory Management System topic.
- State that Project 2 adds a Swing GUI, Derby Embedded persistence, DAO interfaces, and a larger JUnit test suite.

### 2. GenAI usage

- Claude Code with DeepSeek-v4.1-flash: initial GUI implementation.
- Codex with DeepSeek-v4.1-flash: database/DAO, business logic, JUnit tests, architecture and test documentation.
- Codex with Muse Ember 1.1: debugging and defect fixes.
- Emphasize that generated code was checked by building the Maven project and running tests.

### 3. System demonstration

Use the running application and show:

1. Add a product with valid values.
2. Show invalid input and point out that the form keeps the entered values.
3. Select a product and show that Edit, Delete, Stock in, and Stock out become enabled.
4. Edit the product details.
5. Record a stock-in and a stock-out.
6. Search by ID, name, and category.
7. Enable the low-stock filter.
8. Open the stock-movement history tab.
9. Close and reopen the application to show that Derby persistence works.

### 4. UI revision evidence

Show:

- `docs/screenshots/ui-actions-before.png`
- `docs/screenshots/ui-actions-after.png`
- `docs/ui-revision-record.md`

Explain that the first version left selection-dependent actions enabled when no row was selected, and the revised version disables them until a selection exists.

### 5. Defect found and fixed

Use this defect because it has a real fixing commit and an automated regression test:

- Commit: `deae481` - `Fix movement note normalization (#1)`
- File: `src/main/java/com/inventory/service/InventoryService.java`
- Method: `normalizeNote`
- Test: `InventoryServiceTest.noteAtLengthLimitWithTrailingSpacesIsTrimmedAndAccepted`

Explain the defect:

> The original validation checked the trimmed note length but stored the original note. A note at the 500-character limit with trailing spaces could pass validation and then fail in Derby because the stored value was longer than the column limit.

Run the targeted test:

```text
mvn -Dtest=InventoryServiceTest#noteAtLengthLimitWithTrailingSpacesIsTrimmedAndAccepted test
```

Then show that the test passes.

### 6. Code structure

Show the package layout and explain the responsibilities:

- `ui`: Swing view and dialogs; no SQL.
- `controller`: converts GUI input and delegates to the service.
- `service`: business rules, validation, stock calculations, and transactions.
- `dao`: `ProductDao`, `StockMovementDao`, and Derby implementations.
- `persistence`: Derby connection, schema initialization, and transaction helper.
- `model`: `Product` and `StockMovement`.

Mention the dependency direction:

```text
InventoryFrame -> InventoryController -> InventoryService
                                      -> ProductDao / StockMovementDao
                                      -> Derby DAOs
                                      -> Database -> Apache Derby Embedded
```

### 7. Conclusion

- State that `mvn clean test` runs 22 tests with no failures.
- State that the application uses Derby Embedded and requires no separate database server.
- Mention that Project 1 baseline artifacts are retained under `project1-baseline/` for traceability.

## Pre-recording checklist

- [ ] Close unrelated applications and notifications.
- [ ] Use a clean database or sample data that contains no private information.
- [ ] Set the application window to a readable size.
- [ ] Check microphone levels and screen-recording resolution.
- [ ] Run `mvn clean test` once before recording.
- [ ] Open the defect commit and test file in the IDE.
- [ ] Keep the video under 10 minutes.
- [ ] Confirm both members speak.

## Final submission checklist

- [ ] Project source folder, including `.git`.
- [ ] `Assignment2_Report_Jiajun_Angzhan.docx` and `.pdf`.
- [ ] Demonstration video, at most 10 minutes.
- [ ] AI Usage Log and contribution report completed.
- [ ] Sections 1.2 and 2.2 completed as required by the course.
- [ ] One ZIP file named according to the Canvas group convention, e.g. `P10_26366650_26365774.zip`.
- [ ] ZIP opened and checked after creation.
