package com.inventory.storage;

import java.util.List;

public interface DataRepository<T> {
    List<T> loadAll();
    void saveAll(List<T> items);
}
