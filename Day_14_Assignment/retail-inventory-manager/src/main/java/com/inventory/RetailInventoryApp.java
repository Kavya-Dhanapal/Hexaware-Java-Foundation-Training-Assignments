package com.inventory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Day 14 Assignment - Set 2: Retail Inventory Manager
 * Covers:
 * 1. HashMap for fast SKU lookup, CRUD, and low-stock alerts
 * 2. Comparable & Comparator for sorting products
 * 3. ArrayDeque for keeping the last 10 stock movement logs
 * 4. Bounded generic Repository<T extends Identifiable> for Product & Supplier
 * 5. Autoboxing, Integer cache (-128 to 127), and == vs equals()
 */
public class RetailInventoryApp {

    private static final int MAX_ACTIVITY_LOGS = 10;

    // Task 1: Fast SKU lookup using HashMap
    private final Map<String, Product> inventoryBySku = new HashMap<>();

    // Task 3: Last 10 stock movements using ArrayDeque (FIFO eviction when full)
    private final Deque<String> recentMovements = new ArrayDeque<>();

    private void recordMovement(String action) {
        if (recentMovements.size() == MAX_ACTIVITY_LOGS) {
            recentMovements.removeFirst(); // Remove oldest movement
        }
        recentMovements.addLast(action); // Add newest movement at the end
    }

    public void addProduct(Product product) {
        inventoryBySku.put(product.getSku(), product);
        recordMovement("ADDED: " + product.getSku() + " (" + product.getName() + ", qty=" + product.getStock() + ")");
    }

    public void updateStock(String sku, int newStock) {
        Product product = inventoryBySku.get(sku);
        if (product == null) {
            System.out.println("Product not found for SKU: " + sku);
            return;
        }
        int oldStock = product.getStock();
        product.setStock(newStock);
        recordMovement("UPDATED: " + sku + " stock " + oldStock + " -> " + newStock);
    }

    public void removeProduct(String sku) {
        Product removed = inventoryBySku.remove(sku);
        if (removed != null) {
            recordMovement("REMOVED: " + sku + " (" + removed.getName() + ")");
        }
    }

    public List<Product> getLowStockAlerts() {
        List<Product> alerts = new ArrayList<>();
        for (Product product : inventoryBySku.values()) {
            if (product.getStock() <= product.getReorderLevel()) {
                alerts.add(product);
            }
        }
        return alerts;
    }

    public static void main(String[] args) {
        RetailInventoryApp app = new RetailInventoryApp();

        // --- TASK 1: HashMap CRUD & Low-Stock Alerts ---
        System.out.println("=== TASK 1: INVENTORY & LOW-STOCK ALERTS ===");
        app.addProduct(new Product("SKU-101", "Wireless Mouse", "Electronics", 25, 10));
        app.addProduct(new Product("SKU-102", "USB-C Hub", "Electronics", 7, 10));
        app.addProduct(new Product("SKU-103", "Desk Lamp", "Home", 18, 8));
        app.addProduct(new Product("SKU-104", "Ergonomic Chair", "Furniture", 4, 5));
        app.addProduct(new Product("SKU-105", "Standing Desk", "Furniture", 12, 4));
        app.addProduct(new Product("SKU-106", "Notebook Set", "Stationery", 30, 15));

        app.updateStock("SKU-101", 6); // Now below reorder level 10
        app.removeProduct("SKU-106");

        System.out.println("Low-stock items (stock <= reorderLevel):");
        for (Product p : app.getLowStockAlerts()) {
            System.out.println("  [ALERT] " + p);
        }

        // --- TASK 2: Sorting with Comparable and Comparator ---
        System.out.println("\n=== TASK 2: SORTING PRODUCTS ===");
        List<Product> products = new ArrayList<>(app.inventoryBySku.values());

        // Default order via Comparable (Category asc -> Stock desc -> Name asc)
        Collections.sort(products);
        System.out.println("Default Order (Comparable: Category Asc, Stock Desc, Name Asc):");
        for (Product p : products) {
            System.out.println("  " + p);
        }

        // Alternative order via Comparator (Lowest stock first, then by name)
        Comparator<Product> lowestStockFirst = Comparator
                .comparingInt(Product::getStock)
                .thenComparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
        products.sort(lowestStockFirst);

        System.out.println("\nAlternative Order (Comparator: Lowest Stock First, then Name):");
        for (Product p : products) {
            System.out.println("  " + p);
        }

        // --- TASK 3: Recent Activity Log (Last 10 Movements) ---
        System.out.println("\n=== TASK 3: RECENT ACTIVITY LOG (MAX 10) ===");
        // Perform a few more updates so total movements exceed 10
        app.updateStock("SKU-102", 14);
        app.updateStock("SKU-104", 9);
        app.updateStock("SKU-103", 5);
        app.updateStock("SKU-105", 11);
        app.updateStock("SKU-101", 15);
        app.updateStock("SKU-102", 6);

        int index = 1;
        for (String log : app.recentMovements) {
            System.out.println("  " + (index++) + ". " + log);
        }

        // --- TASK 4: Generic Repository<T extends Identifiable> ---
        System.out.println("\n=== TASK 4: GENERIC REPOSITORY ===");
        Repository<Product> productRepo = new Repository<>();
        productRepo.save(new Product("SKU-201", "Webcam HD", "Electronics", 20, 5));

        Repository<Supplier> supplierRepo = new Repository<>();
        supplierRepo.save(new Supplier("SUP-01", "PrimeTech Supply", "orders@primetech.example"));
        supplierRepo.save(new Supplier("SUP-02", "OfficeEase Co", "sales@officeease.example"));

        System.out.println("Product from Repository : " + productRepo.findById("SKU-201"));
        System.out.println("Supplier from Repository: " + supplierRepo.findById("SUP-01"));

        // --- TASK 5: Autoboxing, Integer Cache & == vs equals() ---
        System.out.println("\n=== TASK 5: AUTOBOXING & INTEGER CACHE ===");
        Integer countA = 100; // Autoboxed int -> Integer (cached between -128 and 127)
        Integer countB = 100;

        Integer largeA = 250; // Autoboxed int -> Integer (outside default Integer cache)
        Integer largeB = 250;

        System.out.println("100 == 100 (in cache)     -> " + (countA == countB) + " | equals() -> " + countA.equals(countB));
        System.out.println("250 == 250 (outside cache)-> " + (largeA == largeB) + " | equals() -> " + largeA.equals(largeB));
    }
}
