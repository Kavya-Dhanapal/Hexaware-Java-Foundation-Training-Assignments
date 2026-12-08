package com.orderservice;

/**
 * Java record representing a row in the `orders` table.
 */
public record Order(
        int orderId,
        String customerName,
        int productId,
        int quantity,
        double totalAmount,
        String status
) {}
