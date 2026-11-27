# Day 7 – Joins and Subqueries (MySQL 8.4 LTS)
## Set 1: Logistics Shipment Analysis

A beginner-friendly, GitHub-ready solution for **Set 1 (Logistics Shipment Analysis)** from the *Mavericks Segue 2026 – Java Track – Day 7 Assignment*.

### Folder Structure
```text
day-07-logistics-shipment-analysis/
├── README.md              # Overview, setup guide, and concepts covered
├── schema_and_seed.sql    # MySQL 8.4 LTS schema and sample test data
├── advanced_reports.sql   # Solutions for Tasks 1–4 (Joins, Subqueries, Nested Subquery)
└── join_choice_table.md   # Task 5 join-choice table and subquery comparison notes
```

### How to Run Locally (MySQL 8.4 LTS)
1. Open your MySQL client or terminal and run the schema and seed script:
   ```bash
   mysql -u root -p < schema_and_seed.sql
   ```
2. Run the assignment queries:
   ```bash
   mysql -u root -p < advanced_reports.sql
   ```

### What You'll Practice
- **Joins:** `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, and `SELF JOIN` (including anti-joins with `IS NULL`).
- **Subqueries:** `IN`, `EXISTS`, `ANY`, and `ALL`.
- **Refactoring & Nesting:** Rewriting subqueries as joins and writing a nested subquery to find the second-highest shipping cost per hub.
