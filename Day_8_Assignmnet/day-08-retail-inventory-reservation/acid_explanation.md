# Task 5: ACID Properties & Non-Transactional Failure Case (Set 3 – Retail Inventory Reservation)

## 1. ACID Properties Applied to Retail Inventory Reservation

| Property | Meaning | Concrete Example in Retail Inventory Reservation |
| :--- | :--- | :--- |
| **Atomicity** | *All or nothing* — every step in a transaction succeeds together, or all changes are undone. | Placing an order runs three writes: (1) decrement `products.stock_qty`, (2) insert into `orders`, and (3) insert into `order_lines`. If payment fails or stock is insufficient, `ROLLBACK` undoes all three steps so we never end up with deducted stock and no order. |
| **Consistency** | Every committed transaction moves the database from one valid state to another while obeying all rules and constraints. | `products.stock_qty` has `CHECK (stock_qty >= 0)`, and `order_lines.order_id` must match an existing `orders.order_id`. A transaction cannot commit negative inventory or orphaned order lines. |
| **Isolation** | Concurrent transactions do not interfere with each other's uncommitted work. | If two customers buy the last unit of *27-inch Monitor* at the exact same millisecond, `SELECT ... FOR UPDATE` locks that product row until the first transaction commits or rolls back, preventing double-selling. |
| **Durability** | Once `COMMIT` succeeds, changes are permanently saved to disk even if the server crashes immediately afterward. | As soon as `place_retail_order` executes `COMMIT`, the reduced stock count and confirmed order survive a power loss or MySQL restart via InnoDB's redo log. |

---

## 2. How a Non-Transactional Design Breaks ACID

Suppose the tables were created using a **non-transactional storage engine** (such as MySQL's legacy `MyISAM`, `ENGINE=MyISAM`) or run with `autocommit = 1` without a transaction block:

1. **Step 1 runs immediately:** `UPDATE products SET stock_qty = stock_qty - 2 WHERE product_id = 2;` permanently reduces stock from `10` to `8`.
2. **Step 2 or Payment fails:** Suppose inserting into `order_lines` fails due to a network disconnect or payment is declined.
3. **Result (Broken Atomicity & Consistency):** Because `MyISAM` does not support `ROLLBACK`, the `UPDATE` from Step 1 **cannot be undone**. Two units of *Mechanical Keyboard* vanish from inventory even though no order exists in `orders`—creating "phantom stock loss" that requires manual reconciliation.
