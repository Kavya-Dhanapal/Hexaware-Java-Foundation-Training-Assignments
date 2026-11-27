# Task 5: Join-Choice Table & Subquery Notes (Set 1 – Logistics Shipment Analysis)

## Join Choice Table (Task 1 Questions)

| Question | Business Goal | Join Type Used | Why This Join Type Was Chosen |
| :--- | :--- | :--- | :--- |
| **Q1** | Delayed shipments (> 2 days) with carrier names | `INNER JOIN` | Only shipments with a matching carrier and a delay > 2 days are needed; unmatched rows are excluded. |
| **Q2** | Outbound shipment count for every hub | `LEFT JOIN` | Preserves all hubs (left table) even if they have zero outbound shipments. |
| **Q3** | Hubs with no outbound shipments | `LEFT JOIN` + `WHERE ... IS NULL` | Classic anti-join pattern to find rows in `hubs` that have no corresponding row in `shipments`. |
| **Q4** | Employees and their supervisors | `SELF JOIN` (`LEFT JOIN` on `employees`) | Joins `employees` to itself via `supervisor_id`; `LEFT JOIN` keeps top-level staff whose `supervisor_id` is `NULL`. |
| **Q5** | Shipments with customer and origin/destination hub names | `INNER JOIN` (multiple) | Every shipment has a customer, origin hub, and destination hub; inner joins resolve foreign keys to readable names. |
| **Q6** | Carriers with shipment count and total revenue | `LEFT JOIN` | Ensures carriers with zero shipments still appear with `0` count and `0.00` revenue. |
| **Q7** | Delivery events paired with shipment details | `RIGHT JOIN` | Keeps all rows from `delivery_events` (right table) even if a shipment record were missing. |
| **Q8** | Customers with at least one delivery event | `INNER JOIN` | Filters down strictly to customers whose shipments appear in `delivery_events`. |
| **Q9** | Customers and total shipping spend | `LEFT JOIN` | Keeps all customers in the report, showing `0.00` for customers with no shipments yet. |
| **Q10** | Coworker pairs at the same hub | `SELF JOIN` (`INNER JOIN` on `employees`) | Compares two rows from the same `employees` table sharing `hub_id`, using `e1.employee_id < e2.employee_id` to avoid duplicates and self-pairs. |

---

## Subquery vs. Join Notes (Task 3)

1. **Customers with Shipments (`IN` vs. `INNER JOIN`)**
   - **Readability:** The `IN` subquery reads almost like plain English (*"customers whose ID is in shipments"*).
   - **Performance:** In modern MySQL 8.4, both optimize well when `customer_id` is indexed, though `INNER JOIN` (or `EXISTS`) is often preferred when you also want columns from the joined table without extra nesting.

2. **Above-Hub-Average Shipping Cost (Correlated Subquery vs. Derived Table `JOIN`)**
   - **Readability:** The derived-table `JOIN` separates computing per-hub averages from filtering shipments, making each step easy to inspect.
   - **Performance:** A correlated subquery can re-evaluate per row if not cached, whereas pre-aggregating per `origin_hub_id` in a derived table and joining on `origin_hub_id` computes each hub average once.
