# AI Usage Log - Group 10

Tools used: Codex with MiMo V2.6 Pro.

| Stage | Tool and model | Main prompt summary | GenAI output summary | Human decision |
|---|---|---|---|---|
| Requirements | Codex / MiMo V2.6 Pro | Explain Project 1 and propose an appropriately scoped Inventory Management System feature set. | Suggested product CRUD, stock movements, low-stock checks, and file persistence. | Accepted the core workflow. Rejected barcode scanning, payments, multi-warehouse operations, and authentication as out of scope. |
| Initial design | Codex / MiMo V2.6 Pro | Propose classes for the inventory workflow and persistence. | Suggested central manager classes plus product and movement records. | Kept the domain objects but rejected the central manager structure because it mixed responsibilities. |
| Design critique | Codex / MiMo V2.6 Pro | Review the class diagram for SOLID violations and coupling problems. | Identified God-class risk and suggested repository interfaces and service separation. | Accepted repository and service separation. Refined the design to DataRepository<T> and TextFileRepository<T>. |
| CUI implementation | Codex / MiMo V2.6 Pro | Implement a robust English Java CUI for the agreed inventory functions. | Produced menu flows and input handling code. | Refactored the code into model, service, storage, and ui packages. |
| File I/O implementation | Codex / MiMo V2.6 Pro | Implement text-file persistence without manual configuration. | Suggested line-based repositories and automatic file creation. | Added UTF-8 handling, error wrapping, and separate product and movement files. |
| Debugging | Codex / MiMo V2.6 Pro | Test stock operations and persistence and suggest fixes. | Suggested validation for empty fields, negative values, invalid menu options, and insufficient stock. | Implemented the fixes and verified stock-in, stock-out, history, and restart persistence. |

## Human versus AI contribution summary

| Project part | Mainly human-designed | Mainly AI-generated and reviewed | Notes |
|---|---|---|---|
| Scope and FR list | Yes | No | AI brainstormed options; Jiajun selected and justified the final FR set. |
| Use case diagram | Yes | No | Derived from the agreed user interactions and system boundary. |
| Final class structure | Yes | Yes | AI suggestions were critically revised through two design iterations. |
| Business rules | Yes | No | Human decisions defined quantity validation and low-stock behaviour. |
| File persistence | Yes | Yes | AI-assisted code was reviewed and corrected for Project 1 requirements. |
| CUI flow and validation | Yes | Yes | AI-assisted implementation was tested and refined manually. |
