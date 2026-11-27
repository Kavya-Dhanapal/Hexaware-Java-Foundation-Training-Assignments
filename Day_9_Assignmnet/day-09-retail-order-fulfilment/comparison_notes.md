# Day 9 Notes: Functions vs. Procedures & Cursor vs. Set-Based Comparison
## Set 1 – Retail Order Fulfilment

---

## 1. Stored Functions vs. Stored Procedures (Task 3)

| Feature | Stored Function (`fn_order_total_with_tax`) | Stored Procedure (`sp_place_order`) |
| :--- | :--- | :--- |
| **How It Is Called** | Directly inside SQL expressions like `SELECT`, `WHERE`, or `ORDER BY`. | Executed separately using `CALL procedure_name(...)`. |
| **Return Value** | Must return **exactly one** scalar value via `RETURNS` and `RETURN`. | Returns zero, one, or many values via `OUT` / `INOUT` parameters or result sets. |
| **Parameter Modes** | Supports only `IN` parameters. | Supports `IN`, `OUT`, and `INOUT` parameters. |
| **Transactions (`COMMIT`/`ROLLBACK`)** | Not allowed inside stored functions in MySQL. | Fully supported (`START TRANSACTION`, `COMMIT`, `ROLLBACK`). |
| **Best Use Case** | Reusable calculations and formatting (e.g., tax calculation, discount lookup). | Multi-step business workflows (e.g., validating stock, inserting orders, updating inventory). |

---

## 2. Cursor vs. Set-Based Approach (Task 4)

| Aspect | Cursor Approach (`sp_log_pending_followups_cursor`) | Set-Based Approach (`INSERT ... SELECT`) |
| :--- | :--- | :--- |
| **How It Works** | Fetches one row at a time (`FETCH`) in a loop until the `NOT FOUND` handler sets `v_done = 1`. | Processes all matching rows together in a single SQL statement. |
| **Code Length & Readability** | ~35 lines of boilerplate (`DECLARE CURSOR`, `CONTINUE HANDLER`, `OPEN`, `LOOP`, `CLOSE`). | ~7 lines of declarative SQL that clearly states *what* to insert. |
| **Performance at Scale** | Slower on large tables because every iteration triggers a separate `INSERT` and context switch. | Much faster because MySQL's optimizer executes one bulk scan and bulk insert. |
| **When to Use** | Only when row-by-row procedural logic is unavoidable (e.g., calling another stored procedure per row). | Default choice for almost all SQL queries, updates, and batch inserts. |

---

## 3. How `SIGNAL SQLSTATE '45000'` Looks to the Caller (Task 5)

When `sp_place_order` detects a business rule violation (such as ordering more units than available in `products.stock_qty`), it runs:

```sql
SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'Business Error: Insufficient stock to fulfil this order.';
```

Because `DECLARE EXIT HANDLER FOR SQLEXCEPTION` executes `ROLLBACK` and `RESIGNAL`, the caller immediately sees:

```text
ERROR 1644 (45000): Business Error: Insufficient stock to fulfil this order.
```

- **`45000`** is the standard SQLSTATE code reserved for user-defined unhandled exceptions.
- Any partial inserts or stock updates made before the error are automatically rolled back.
