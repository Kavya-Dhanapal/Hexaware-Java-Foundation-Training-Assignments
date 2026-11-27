# Day 9 – Views, Stored Procedures, Functions, and Cursors (MySQL 8.4 LTS)
## Set 1: Retail Order Fulfilment

A beginner-friendly, GitHub-ready solution for **Set 1 (Retail Order Fulfilment)** from the *Mavericks Segue 2026 – Java Track – Day 9 Assignment*.

### Folder Structure
```text
day-09-retail-order-fulfilment/
├── README.md              # Overview, setup instructions, and concepts covered
├── schema_and_seed.sql    # MySQL 8.4 LTS tables and beginner-friendly sample data
├── views.sql              # Task 1: vw_order_summary, vw_low_stock, and WITH CHECK OPTION demo
├── procedures.sql         # Tasks 2, 3 & 5: sp_place_order, fn_order_total_with_tax, and SIGNAL '45000'
├── cursor.sql             # Task 4: Cursor with NOT FOUND handler + set-based INSERT ... SELECT rewrite
└── comparison_notes.md    # Tasks 3, 4 & 5: Functions vs. Procedures, Cursor vs. Set-Based, and SIGNAL output
```

### How to Run Locally (MySQL 8.4 LTS)
1. Create the database and sample data:
   ```bash
   mysql -u root -p < schema_and_seed.sql
   ```
2. Create and test the views (`vw_order_summary` and `vw_low_stock`):
   ```bash
   mysql -u root -p < views.sql
   ```
3. Create and test the stored function and order placement procedure:
   ```bash
   mysql -u root -p < procedures.sql
   ```
4. Run the cursor and set-based follow-up scripts:
   ```bash
   mysql -u root -p < cursor.sql
   ```

### Concepts Covered
- **Views:** Hiding sensitive columns (`cost_price`, `supplier_name`) and enforcing update rules with `WITH CHECK OPTION`.
- **Stored Procedures & Transactions:** Using `IN`/`OUT` parameters, `START TRANSACTION`, `COMMIT`, `ROLLBACK`, and `DECLARE EXIT HANDLER FOR SQLEXCEPTION`.
- **Stored Functions:** Building `fn_order_total_with_tax` and calling it directly inside a `SELECT` query.
- **Cursors & Set-Based SQL:** Iterating rows safely with `DECLARE CONTINUE HANDLER FOR NOT FOUND` and refactoring to a single `INSERT ... SELECT`.
- **Custom Errors:** Raising clear business validation errors with `SIGNAL SQLSTATE '45000'`.
