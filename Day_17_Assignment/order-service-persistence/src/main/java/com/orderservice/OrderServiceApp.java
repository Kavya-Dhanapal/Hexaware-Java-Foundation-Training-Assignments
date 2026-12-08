package com.orderservice;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Day 17 Assignment - Set 1: Order Service Persistence Layer
 * Demonstrates:
 * 1. CRUD operations with PreparedStatement & try-with-resources
 * 2. Stored procedure call (sp_place_order) with IN/OUT parameters and transaction rollback
 * 3. SQL injection demonstration (Statement) vs prevention (PreparedStatement)
 * 4. Reading vw_order_summary view into Java records
 * 5. Concurrent order placement using fixed ExecutorService and Virtual Threads
 */
public class OrderServiceApp {

    public static void main(String[] args) {
        OrderDao dao = new OrderDao();

        try {
            // --- TASK 1: Basic CRUD Operations ---
            System.out.println("=== TASK 1: ORDER DAO CRUD OPERATIONS ===");
            int createdId = dao.create("Ananya Rao", 1, 2, 150.00);
            System.out.println("Created Order ID: " + createdId);

            dao.findById(createdId).ifPresent(o -> System.out.println("Found Order     : " + o));

            boolean updated = dao.updateStatus(createdId, "SHIPPED");
            System.out.println("Updated Status  : " + updated);

            System.out.println("All Orders Count: " + dao.list().size());

            // --- TASK 2: Stored Procedure with IN/OUT & Rollback ---
            System.out.println("
=== TASK 2: STORED PROCEDURE & ROLLBACK ===");
            // Product 2 ('Wireless Mouse') starts with stock = 5
            dao.placeOrderWithStoredProc("Karthik Menon", 2, 3); // Succeeds (remaining stock = 2)

            try {
                // Requesting 10 when only 2 remain triggers SQLException -> Rollback!
                dao.placeOrderWithStoredProc("Divya Nair", 2, 10);
            } catch (SQLException expected) {
                System.out.println("  Verified: Insufficient stock order was rejected and rolled back.");
            }

            // --- TASK 3: SQL Injection Demo vs PreparedStatement ---
            System.out.println("
=== TASK 3: SQL INJECTION DEMO VS PREVENTION ===");
            String maliciousInput = "' OR '1'='1";
            List<Order> leakedRows = dao.findByCustomerUnsafe(maliciousInput);
            List<Order> safeRows = dao.findByCustomerSafe(maliciousInput);

            System.out.println("Malicious input: " + maliciousInput);
            System.out.println("  Unsafe Statement rows returned       : " + leakedRows.size() + " (VULNERABLE: dumped all orders!)");
            System.out.println("  Safe PreparedStatement rows returned : " + safeRows.size() + " (SAFE: treated input as literal text)");

            // --- TASK 4: Querying vw_order_summary View ---
            System.out.println("
=== TASK 4: VW_ORDER_SUMMARY VIEW RECORDS ===");
            for (OrderSummary summary : dao.getOrderSummaries()) {
                System.out.println("  " + summary);
            }

            // Clean up the initial test order from Task 1
            boolean deleted = dao.delete(createdId);
            System.out.println("
Cleaned up Task 1 test order (" + createdId + "): " + deleted);

            // --- TASK 5: Concurrent Order Placement (ExecutorService & Virtual Threads) ---
            System.out.println("
=== TASK 5: CONCURRENT ORDER PLACEMENT (20 ORDERS) ===");
            placeConcurrentOrdersWithFixedPool(dao, 10);
            placeConcurrentOrdersWithVirtualThreads(dao, 10);

        } catch (SQLException e) {
            System.err.println("Database error! Ensure MySQL is running and sql/schema.sql has been executed.");
            System.err.println("Error details: " + e.getMessage());
        }
    }

    // 10 orders using a standard fixed thread pool
    private static void placeConcurrentOrdersWithFixedPool(OrderDao dao, int count) {
        System.out.println("Placing " + count + " orders via FixedThreadPool(4):");
        try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
            runOrderBatch(dao, pool, "PoolCustomer-", count);
        }
    }

    // 10 orders using Java 21+ Virtual Threads (newVirtualThreadPerTaskExecutor)
    private static void placeConcurrentOrdersWithVirtualThreads(OrderDao dao, int count) {
        System.out.println("Placing " + count + " orders via VirtualThreadPerTaskExecutor:");
        try (ExecutorService vPool = Executors.newVirtualThreadPerTaskExecutor()) {
            runOrderBatch(dao, vPool, "VirtualCustomer-", count);
        }
    }

    private static void runOrderBatch(OrderDao dao, ExecutorService executor, String prefix, int count) {
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            final String customer = prefix + i;
            // Each task opens and closes its OWN JDBC Connection inside dao.placeOrderWithStoredProc(...)
            tasks.add(() -> dao.placeOrderWithStoredProc(customer, 1, 1));
        }

        try {
            List<Future<Integer>> futures = executor.invokeAll(tasks);
            int successCount = 0;
            for (Future<Integer> f : futures) {
                if (f.get() > 0) {
                    successCount++;
                }
            }
            System.out.println("  Completed batch successfully: " + successCount + "/" + count + " orders placed.");
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("  Concurrent batch error: " + e.getMessage());
        }
    }
}
