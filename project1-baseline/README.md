# Project 1 Baseline

This folder preserves the Project 1 Java CUI implementation and its design artifacts. Project 2 continues the same Inventory Management System topic by replacing the text-file CUI baseline with a Swing GUI and an embedded Derby database.

The baseline is kept for traceability and report evidence. It has its own `pom.xml` and is not part of the root Maven build.

## Contents

- `src/main/java` - Project 1 model, service, storage, and CUI classes
- `docs` - requirements report draft, use case diagram, class-diagram iterations, AI usage log, video script, and checklist
- `pom.xml`, `run.bat`, `run.sh` - Project 1 build and run files

## Run the baseline

From this folder:

```text
mvn clean compile
mvn exec:java
```
