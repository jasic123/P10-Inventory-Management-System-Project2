package com.inventory.storage;

import com.inventory.model.StockMovement;

import java.nio.file.Path;

public final class MovementTextRepository extends TextFileRepository<StockMovement> {
    public MovementTextRepository(Path file) {
        super(file);
    }

    @Override
    protected StockMovement fromLine(String line) {
        return StockMovement.fromCsv(line);
    }

    @Override
    protected String toLine(StockMovement item) {
        return item.toCsv();
    }
}
