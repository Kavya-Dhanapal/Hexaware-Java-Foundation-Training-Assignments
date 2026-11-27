-- ============================================================================
-- Day 7 Assignment - Set 1: Logistics Shipment Analysis (MySQL 8.4 LTS)
-- File: advanced_reports.sql
-- ============================================================================

USE logistics_day7;

-- ============================================================================
-- TASK 1: Ten Business Questions Using INNER, LEFT, RIGHT, and SELF Joins
-- ============================================================================

-- Q1 (INNER JOIN): Shipments delayed by more than 2 days with carrier names
SELECT
    s.shipment_id,
    c.carrier_name,
    s.promised_days,
    s.actual_days,
    (s.actual_days - s.promised_days) AS delay_days
FROM shipments s
INNER JOIN carriers c ON s.carrier_id = c.carrier_id
WHERE (s.actual_days - s.promised_days) > 2
ORDER BY delay_days DESC, s.shipment_id;

-- Q2 (LEFT JOIN): All hubs and their outbound shipment counts (includes hubs with 0 outbound shipments)
SELECT
    h.hub_id,
    h.hub_name,
    h.city,
    COUNT(s.shipment_id) AS outbound_shipments
FROM hubs h
LEFT JOIN shipments s ON h.hub_id = s.origin_hub_id
GROUP BY h.hub_id, h.hub_name, h.city
ORDER BY outbound_shipments ASC, h.hub_id;

-- Q3 (LEFT JOIN + IS NULL): Hubs that have NO outbound shipments at all
SELECT
    h.hub_id,
    h.hub_name,
    h.city
FROM hubs h
LEFT JOIN shipments s ON h.hub_id = s.origin_hub_id
WHERE s.shipment_id IS NULL;

-- Q4 (SELF JOIN): Employees along with their direct supervisor names
SELECT
    e.employee_id,
    e.employee_name,
    e.role_title,
    COALESCE(sup.employee_name, 'No Supervisor (Top Level)') AS supervisor_name
FROM employees e
LEFT JOIN employees sup ON e.supervisor_id = sup.employee_id
ORDER BY e.employee_id;

-- Q5 (INNER JOIN): Shipments with origin and destination hub names and customer names
SELECT
    s.shipment_id,
    cu.customer_name,
    orig.hub_name AS origin_hub,
    dest.hub_name AS destination_hub,
    s.shipping_cost
FROM shipments s
INNER JOIN customers cu ON s.customer_id = cu.customer_id
INNER JOIN hubs orig ON s.origin_hub_id = orig.hub_id
INNER JOIN hubs dest ON s.destination_hub_id = dest.hub_id
ORDER BY s.shipment_id;

-- Q6 (LEFT JOIN): All carriers and total shipments handled (including any carrier with 0 shipments)
SELECT
    c.carrier_id,
    c.carrier_name,
    c.service_tier,
    COUNT(s.shipment_id) AS total_shipments,
    COALESCE(SUM(s.shipping_cost), 0.00) AS total_revenue
FROM carriers c
LEFT JOIN shipments s ON c.carrier_id = s.carrier_id
GROUP BY c.carrier_id, c.carrier_name, c.service_tier
ORDER BY total_shipments DESC;

-- Q7 (RIGHT JOIN): Shipments paired with delivery events, keeping all delivery events even if unmatched
SELECT
    de.event_id,
    de.event_status,
    de.event_timestamp,
    s.shipment_id,
    s.shipping_cost
FROM shipments s
RIGHT JOIN delivery_events de ON s.shipment_id = de.shipment_id
ORDER BY de.event_id;

-- Q8 (INNER JOIN): Customers who have at least one shipment with a recorded delivery event
SELECT DISTINCT
    cu.customer_id,
    cu.customer_name,
    cu.industry
FROM customers cu
INNER JOIN shipments s ON cu.customer_id = s.customer_id
INNER JOIN delivery_events de ON s.shipment_id = de.shipment_id
ORDER BY cu.customer_id;

-- Q9 (LEFT JOIN): Customers and their total shipping spend (0.00 if no shipments)
SELECT
    cu.customer_id,
    cu.customer_name,
    COUNT(s.shipment_id) AS shipment_count,
    COALESCE(SUM(s.shipping_cost), 0.00) AS total_spend
FROM customers cu
LEFT JOIN shipments s ON cu.customer_id = s.customer_id
GROUP BY cu.customer_id, cu.customer_name
ORDER BY total_spend DESC;

-- Q10 (SELF JOIN): Coworker pairs working out of the same hub
SELECT
    e1.employee_name AS employee_one,
    e2.employee_name AS employee_two,
    h.hub_name
FROM employees e1
INNER JOIN employees e2
    ON e1.hub_id = e2.hub_id
   AND e1.employee_id < e2.employee_id
INNER JOIN hubs h ON e1.hub_id = h.hub_id
ORDER BY h.hub_name, e1.employee_name;


-- ============================================================================
-- TASK 2: IN, EXISTS, ANY, and ALL Subqueries
-- ============================================================================

-- Q11 (ALL): Customers who have shipped to EVERY hub in the hubs table
-- Logic: For every hub h, there exists no hub where the customer hasn't shipped (or count equals total hubs)
SELECT
    cu.customer_id,
    cu.customer_name
FROM customers cu
WHERE NOT EXISTS (
    SELECT 1
    FROM hubs h
    WHERE NOT EXISTS (
        SELECT 1
        FROM shipments s
        WHERE s.customer_id = cu.customer_id
          AND s.destination_hub_id = h.hub_id
    )
);

-- Alternative Q11 using IN + GROUP BY / HAVING (beginner-friendly check against total hubs)
SELECT
    cu.customer_id,
    cu.customer_name
FROM customers cu
WHERE cu.customer_id IN (
    SELECT s.customer_id
    FROM shipments s
    GROUP BY s.customer_id
    HAVING COUNT(DISTINCT s.destination_hub_id) = (SELECT COUNT(*) FROM hubs)
);

-- Q12 (ALL): Carriers whose average delay is strictly greater than ALL carrier average delays' average
-- Specifically: carriers whose average delay exceeds the overall average delay across all shipments
SELECT
    c.carrier_id,
    c.carrier_name,
    ROUND(AVG(s.actual_days - s.promised_days), 2) AS avg_delay_days
FROM carriers c
INNER JOIN shipments s ON c.carrier_id = s.carrier_id
GROUP BY c.carrier_id, c.carrier_name
HAVING AVG(s.actual_days - s.promised_days) > ALL (
    SELECT AVG(s2.actual_days - s2.promised_days)
    FROM shipments s2
);

-- Q13 (ANY): Shipments whose shipping_cost is greater than ANY shipping_cost of 'Economy' tier shipments
SELECT
    s.shipment_id,
    s.shipping_cost,
    c.carrier_name,
    c.service_tier
FROM shipments s
INNER JOIN carriers c ON s.carrier_id = c.carrier_id
WHERE s.shipping_cost > ANY (
    SELECT s_eco.shipping_cost
    FROM shipments s_eco
    INNER JOIN carriers c_eco ON s_eco.carrier_id = c_eco.carrier_id
    WHERE c_eco.service_tier = 'Economy'
)
ORDER BY s.shipping_cost DESC;

-- Q14 (EXISTS): Hubs that have at least one shipment with a 'DELAYED' delivery event
SELECT
    h.hub_id,
    h.hub_name,
    h.city
FROM hubs h
WHERE EXISTS (
    SELECT 1
    FROM shipments s
    INNER JOIN delivery_events de ON s.shipment_id = de.shipment_id
    WHERE s.origin_hub_id = h.hub_id
      AND de.event_status = 'DELAYED'
);


-- ============================================================================
-- TASK 3: Rewriting Two Subqueries as Joins (Readability & Performance Notes)
-- ============================================================================

-- Rewrite 1A (Subquery with IN): Customers who have placed at least one shipment
SELECT customer_id, customer_name
FROM customers
WHERE customer_id IN (SELECT DISTINCT customer_id FROM shipments);

-- Rewrite 1B (Equivalent INNER JOIN):
SELECT DISTINCT cu.customer_id, cu.customer_name
FROM customers cu
INNER JOIN shipments s ON cu.customer_id = s.customer_id;

-- Rewrite 2A (Correlated Subquery): Shipments costing more than their origin hub's average cost
SELECT s.shipment_id, s.origin_hub_id, s.shipping_cost
FROM shipments s
WHERE s.shipping_cost > (
    SELECT AVG(s2.shipping_cost)
    FROM shipments s2
    WHERE s2.origin_hub_id = s.origin_hub_id
);

-- Rewrite 2B (Equivalent JOIN with Derived Table):
SELECT s.shipment_id, s.origin_hub_id, s.shipping_cost, hub_avg.avg_cost
FROM shipments s
INNER JOIN (
    SELECT origin_hub_id, AVG(shipping_cost) AS avg_cost
    FROM shipments
    GROUP BY origin_hub_id
) AS hub_avg ON s.origin_hub_id = hub_avg.origin_hub_id
WHERE s.shipping_cost > hub_avg.avg_cost;


-- ============================================================================
-- TASK 4: Nested Subquery Returning the Second-Highest Shipping Cost per Hub
-- ============================================================================

SELECT
    h.hub_id,
    h.hub_name,
    s.shipment_id,
    s.shipping_cost AS second_highest_cost
FROM hubs h
INNER JOIN shipments s ON h.hub_id = s.origin_hub_id
WHERE s.shipping_cost = (
    SELECT MAX(s2.shipping_cost)
    FROM shipments s2
    WHERE s2.origin_hub_id = h.hub_id
      AND s2.shipping_cost < (
          SELECT MAX(s3.shipping_cost)
          FROM shipments s3
          WHERE s3.origin_hub_id = h.hub_id
      )
)
ORDER BY h.hub_id;
