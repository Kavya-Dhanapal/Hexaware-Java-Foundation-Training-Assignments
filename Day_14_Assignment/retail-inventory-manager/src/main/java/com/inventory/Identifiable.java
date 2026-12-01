package com.inventory;

/**
 * Common interface for objects that have a unique string ID.
 * Used as a bounded type parameter in Repository<T extends Identifiable>.
 */
public interface Identifiable {
    String getId();
}
