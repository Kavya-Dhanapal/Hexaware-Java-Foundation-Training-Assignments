-- ============================================================================
-- Day 8 Assignment - Set 3: Retail Inventory Reservation (MySQL 8.4 LTS)
-- File: rank_report.sql
-- Purpose:
--   Task 2: Correlated subquery for products with stock below category average
--   Task 3: CTE + ROW_NUMBER() OVER (PARTITION BY ...) for Top 3 products per category
--   Task 4: LEAD() and LAG() for month-on-month sales change per product
-- ============================================================================

USE retail_day8;

-- ============================================================================
-- TASK 2: Correlated Subquery — Products Whose Stock Is Below Category Average
-- How it works: For each product row `p` in the outer query, the inner subquery
-- computes AVG(stock_qty) for that exact `p.category`.
-- ============================================================================
SELECT
    p.product_id,
    p.product_name,
    p.category,
    p.stock_qty,
    (
        SELECT ROUND(AVG(p_avg.stock_qty), 2)
        FROM products p_avg
        WHERE p_avg.category = p.category
    ) AS category_avg_stock
FROM products p
WHERE p.stock_qty < (
    SELECT AVG(p2.stock_qty)
    FROM products p2
    WHERE p2.category = p.category
)
ORDER BY p.category, p.stock_qty ASC;


-- ============================================================================
-- TASK 3: CTE + Window Function — Top 3 Products by Total Sales per Category
-- How it works:
--   1. `category_sales` CTE aggregates total units and revenue per product.
--   2. `ranked_products` CTE assigns ROW_NUMBER() partitioned by category.
--   3. Final SELECT filters `sales_rank <= 3`.
-- ============================================================================
WITH category_sales AS (
    SELECT
        p.product_id,
        p.product_name,
        p.category,
        SUM(mps.units_sold) AS total_units_sold,
        SUM(mps.revenue) AS total_revenue
    FROM products p
    INNER JOIN monthly_product_sales mps ON p.product_id = mps.product_id
    GROUP BY p.product_id, p.product_name, p.category
),
ranked_products AS (
    SELECT
        product_id,
        product_name,
        category,
        total_units_sold,
        total_revenue,
        ROW_NUMBER() OVER (
            PARTITION BY category
            ORDER BY total_revenue DESC, total_units_sold DESC
        ) AS sales_rank
    FROM category_sales
)
SELECT
    category,
    sales_rank,
    product_id,
    product_name,
    total_units_sold,
    total_revenue
FROM ranked_products
WHERE sales_rank <= 3
ORDER BY category, sales_rank;


-- ============================================================================
-- TASK 4: Window Functions (LAG & LEAD) — Month-on-Month Sales Change
-- How it works:
--   - LAG(revenue) looks at the previous month's revenue for the same product.
--   - LEAD(revenue) looks ahead at the next month's revenue for the same product.
-- ============================================================================
SELECT
    p.product_id,
    p.product_name,
    DATE_FORMAT(mps.sales_month, '%Y-%m') AS sales_month,
    mps.revenue AS current_month_revenue,
    LAG(mps.revenue) OVER (
        PARTITION BY mps.product_id
        ORDER BY mps.sales_month
    ) AS prev_month_revenue,
    (mps.revenue - LAG(mps.revenue) OVER (
        PARTITION BY mps.product_id
        ORDER BY mps.sales_month
    )) AS mom_revenue_change,
    LEAD(mps.revenue) OVER (
        PARTITION BY mps.product_id
        ORDER BY mps.sales_month
    ) AS next_month_revenue
FROM monthly_product_sales mps
INNER JOIN products p ON mps.product_id = p.product_id
ORDER BY p.product_id, mps.sales_month;
