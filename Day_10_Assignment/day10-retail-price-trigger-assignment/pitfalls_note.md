# Trigger Pitfalls and Explanation

## 1. How this assignment works

This project uses two triggers on the `product_price` table.

### BEFORE UPDATE trigger

The `before_product_price_update` trigger checks the new selling price before MySQL updates a product.

- `OLD.cost` and `OLD.price` represent the values before the update.
- `NEW.cost` and `NEW.price` represent the values being saved.
- If `NEW.price` is lower than `NEW.cost`, `SIGNAL SQLSTATE '45000'` stops the update and displays a clear error message.
- Otherwise, the update is allowed to continue.

### AFTER UPDATE trigger

The `after_product_price_update` trigger runs after a product row has been updated successfully.

It compares `OLD.price` with `NEW.price`. If the selling price changed, it inserts one row into `price_audit` containing:

- Product ID
- Old selling price
- New selling price
- Database user (`CURRENT_USER()`)
- Date and time of the change

The trigger only records selling-price changes, not updates that leave the selling price unchanged.

## 2. Single-row and multi-row testing

A single-row `UPDATE` affects one product row. The row-level trigger runs once and creates one audit entry when the price changes.

A multi-row `UPDATE` can affect several product rows. MySQL triggers are row-level, not statement-level. Therefore, the trigger runs separately for every affected row. If two products have changed prices, two audit entries are created.

For an invalid multi-row `UPDATE` on InnoDB tables, if the trigger raises an error for one affected row, the statement fails and the changes made by that statement are rolled back. The other rows in that same statement are not partially updated.

## 3. Two risks of triggers

1. **Hidden logic:** A developer may update a table without knowing that a trigger also runs. This can make the application harder to understand and debug.
2. **Cascading effects:** A trigger can update or insert data in another table. That extra action may cause unexpected side effects or make a transaction more complicated.

## 4. When application code is better

Application code may be better when a rule needs complex business decisions, user-friendly validation, or several steps that should be clearly visible and tested in the application. For example, a retail application may need to explain to the user why a discount is not allowed and suggest another price. The application can show that message before sending the update to the database.

The database trigger is still useful as a final safety check so that another application or direct SQL update cannot save a selling price below cost.

## 5. How to list triggers

Use this query:

```sql
SELECT
    TRIGGER_NAME,
    EVENT_MANIPULATION,
    EVENT_OBJECT_TABLE,
    ACTION_TIMING
FROM information_schema.TRIGGERS
WHERE TRIGGER_SCHEMA = 'retail_trigger_assignment';
```

You can also use:

```sql
SHOW TRIGGERS;
```

## Conclusion

The assignment demonstrates how `BEFORE UPDATE` can validate data and how `AFTER UPDATE` can maintain an audit history. `OLD` and `NEW` make it possible to compare the previous and updated values. These triggers help protect product prices and make changes traceable.
