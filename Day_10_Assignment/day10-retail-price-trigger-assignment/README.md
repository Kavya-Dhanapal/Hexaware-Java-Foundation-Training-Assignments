# Day 10 SQL Assignment – Retail Price Change Audit

**Chosen assignment:** Set 1 – Retail Price Change Audit  
**Database:** MySQL 8.4 LTS  
**Level:** Beginner-friendly

This project uses MySQL triggers to:
1. Keep a history of product selling-price changes.
2. Stop a selling price from being lower than the product cost.
3. Demonstrate single-row and multi-row updates.
4. Show how to view triggers in the database.

## Project folder

```text
day10-retail-price-trigger-assignment/
├── README.md
├── schema.sql
├── triggers.sql
├── test_evidence.sql
└── pitfalls_note.md
```

## Requirements

- MySQL Server 8.4 (MySQL 8.x should also work)
- MySQL Workbench or another MySQL client

## How to run it

Run the files in this order:

1. Open MySQL Workbench and connect to your local MySQL server.
2. Open `schema.sql` and execute the complete file. It creates the database and tables and inserts sample products.
3. Open `triggers.sql` and execute the complete file. It creates the two triggers.
4. Open `test_evidence.sql` and follow its sections one by one.
5. Open `pitfalls_note.md` for the written explanation.

> **Important:** `schema.sql` drops and recreates the assignment database. Do not run it if you have stored work in a database with the same name that you need to keep.

## What each file does

- **schema.sql** – creates the database, product table, and audit table.
- **triggers.sql** – creates a `BEFORE UPDATE` validation trigger and an `AFTER UPDATE` audit trigger.
- **test_evidence.sql** – contains safe test queries, expected results, and separate negative tests.
- **pitfalls_note.md** – explains trigger risks and when application code may be a better choice.

## Expected behaviour

- A valid price update is allowed and recorded in `price_audit`.
- A price lower than the product cost is rejected with a clear error.
- A multi-row update creates one audit record for each product whose price changes.
- MySQL triggers are **row-level**: the trigger runs once for each affected row.

## Useful GitHub description

A beginner-friendly MySQL 8.4 project demonstrating BEFORE and AFTER UPDATE triggers, price validation using SIGNAL SQLSTATE, and an audit table using OLD and NEW values.
