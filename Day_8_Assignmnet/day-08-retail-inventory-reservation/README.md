# Day 8 – CTEs, Window Functions, and Transactions (MySQL 8.4 LTS)
## Set 3: Retail Inventory Reservation

A beginner-friendly, GitHub-ready solution for **Set 3 (Retail Inventory Reservation)** from the *Mavericks Segue 2026 – Java Track – Day 8 Assignment*.

### Folder Structure
```text
day-08-retail-inventory-reservation/
├── README.md              # Overview, setup steps, and key SQL concepts
├── schema_and_seed.sql    # InnoDB schema and sample retail data
├── reservation.sql        # Task 1: Atomic inventory reservation transaction & rollback proofs
├── rank_report.sql        # Tasks 2–4: Correlated subquery, CTE + ROW_NUMBER, and LAG/LEAD trends
└── acid_explanation.md    # Task 5: ACID breakdown + non-transactional failure example
```

### How to Run Locally (MySQL 8.4 LTS)
1. Create the database, tables, and sample data:
   ```bash
   mysql -u root -p < schema_and_seed.sql
   ```
2. Run the inventory reservation transaction and rollback tests:
   ```bash
   mysql -u root -p < reservation.sql
   ```
3. Run the analytical reports (correlated subquery, CTE ranking, and MoM `LAG`/`LEAD`):
   ```bash
   mysql -u root -p < rank_report.sql
   ```

### Concepts Covered
- **Transactions & Locking:** `START TRANSACTION`, `COMMIT`, `ROLLBACK`, and row-level locking with `SELECT ... FOR UPDATE`.
- **Correlated Subqueries:** Comparing each product's stock against its own category average.
- **CTEs & Window Functions:** `WITH` clauses, `ROW_NUMBER() OVER (PARTITION BY ... ORDER BY ...)`, `LAG()`, and `LEAD()`.
- **ACID Guarantees:** Practical retail examples of Atomicity, Consistency, Isolation, and Durability.
