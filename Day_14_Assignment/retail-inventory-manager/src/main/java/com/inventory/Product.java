package com.inventory;

/**
 * Represents a retail product stored in inventory.
 * Implements Comparable<Product> for default sorting:
 * 1) Category (A-Z)
 * 2) Stock (High to Low)
 * 3) Name (A-Z)
 */
public class Product implements Comparable<Product>, Identifiable {
    private String sku;
    private String name;
    private String category;
    private int stock;
    private int reorderLevel;

    public Product(String sku, String name, String category, int stock, int reorderLevel) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
    }

    @Override
    public String getId() {
        return sku;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    @Override
    public int compareTo(Product other) {
        int byCategory = this.category.compareToIgnoreCase(other.category);
        if (byCategory != 0) {
            return byCategory;
        }

        int byStockDesc = Integer.compare(other.stock, this.stock);
        if (byStockDesc != 0) {
            return byStockDesc;
        }

        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-16s | Category: %-10s | Stock: %2d | Reorder At: %2d",
                sku, name, category, stock, reorderLevel);
    }
}
