package com.inventory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Beginner-friendly generic repository with a bounded type parameter.
 * Only types implementing Identifiable can be stored here.
 */
public class Repository<T extends Identifiable> {
    private final Map<String, T> items = new LinkedHashMap<>();

    public void save(T item) {
        items.put(item.getId(), item);
    }

    public T findById(String id) {
        return items.get(id);
    }

    public boolean deleteById(String id) {
        return items.remove(id) != null;
    }

    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }
}
