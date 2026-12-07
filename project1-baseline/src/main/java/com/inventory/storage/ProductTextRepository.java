package com.inventory.storage;

import com.inventory.model.Product;

import java.nio.file.Path;

public final class ProductTextRepository extends TextFileRepository<Product> {
    public ProductTextRepository(Path file) {
        super(file);
    }

    @Override
    protected Product fromLine(String line) {
        return Product.fromCsv(line);
    }

    @Override
    protected String toLine(Product item) {
        return item.toCsv();
    }
}
