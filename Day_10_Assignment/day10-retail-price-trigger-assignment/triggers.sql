-- Day 10 Assignment: Set 1 - Retail Price Change Audit
-- Run schema.sql before running this file.

USE retail_trigger_assignment;

DROP TRIGGER IF EXISTS before_product_price_update;
DROP TRIGGER IF EXISTS after_product_price_update;

DELIMITER //

-- 1. BEFORE UPDATE trigger:
-- Rejects a new selling price that is lower than the product cost.
CREATE TRIGGER before_product_price_update
BEFORE UPDATE ON product_price
FOR EACH ROW
BEGIN
    IF NEW.price < NEW.cost THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Selling price cannot be lower than cost price';
    END IF;
END//

-- 2. AFTER UPDATE trigger:
-- Adds an audit row when the selling price actually changes.
CREATE TRIGGER after_product_price_update
AFTER UPDATE ON product_price
FOR EACH ROW
BEGIN
    IF OLD.price <> NEW.price THEN
        INSERT INTO price_audit (
            product_id,
            old_price,
            new_price,
            changed_by,
            changed_at
        )
        VALUES (
            OLD.product_id,
            OLD.price,
            NEW.price,
            CURRENT_USER(),
            CURRENT_TIMESTAMP
        );
    END IF;
END//

DELIMITER ;

-- Confirm that the triggers were created.
SHOW TRIGGERS;
