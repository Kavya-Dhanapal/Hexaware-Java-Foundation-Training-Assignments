package com.orderservice;

/**
 * Java record mapped from the `vw_order_summary` database view (Task 4).
 */
public record OrderSummary(
        int orderId,
        String customerName,
        String productName,
        int quantity,
        double totalAmount,
        String status
) {}
