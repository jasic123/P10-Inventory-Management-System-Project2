package com.inventory.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public abstract class TextFileRepository<T> implements DataRepository<T> {
    private final Path file;

    protected TextFileRepository(Path file) {
        this.file = file;
    }

    protected abstract T fromLine(String line);

    protected abstract String toLine(T item);

    @Override
    public List<T> loadAll() {
        try {
            if (!Files.exists(file)) {
                return new ArrayList<>();
            }
            List<T> items = new ArrayList<>();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    items.add(fromLine(line));
                }
            }
            return items;
        } catch (IOException | RuntimeException exception) {
            throw new StorageException("Unable to read data from " + file, exception);
        }
    }

    @Override
    public void saveAll(List<T> items) {
        try {
            Files.createDirectories(file.getParent());
            List<String> lines = new ArrayList<>();
            for (T item : items) {
                lines.add(toLine(item));
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new StorageException("Unable to write data to " + file, exception);
        }
    }
}
