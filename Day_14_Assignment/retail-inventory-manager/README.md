# Retail Inventory Manager (Java Collections & Generics)

Beginner-friendly solution for **Set 2 – Retail Inventory Manager** (Java Track – Day 14 Assignment: Collections Framework and Generics).

## Project Structure

```text
retail-inventory-manager/
├── .gitignore
├── README.md
├── docs/
│   └── output-log.txt
└── src/
    └── main/
        └── java/
            └── com/
                └── inventory/
                    ├── Identifiable.java
                    ├── Product.java
                    ├── Supplier.java
                    ├── Repository.java
                    └── RetailInventoryApp.java
```

## How to Run (Beginner Steps)

1. Open a terminal inside the `retail-inventory-manager` folder.
2. Compile the Java files into a temporary `out` folder:
   ```bash
   javac -d out src/main/java/com/inventory/*.java
   ```
3. Run the main program:
   ```bash
   java -cp out com.inventory.RetailInventoryApp
   ```

## How to Push This Folder to GitHub

1. Create a new repository on GitHub (for example, `retail-inventory-manager`).
2. Open your terminal inside `retail-inventory-manager` and run:
   ```bash
   git init
   git add .
   git commit -m "Complete Set 2: Retail Inventory Manager"
   git branch -M main
   git remote add origin https://github.com/<your-username>/retail-inventory-manager.git
   git push -u origin main
   ```

## Why Each Collection & Concept Was Chosen

* **`HashMap<String, Product>` (Task 1 – Inventory Storage):** Storing products by unique `sku` gives fast $O(1)$ average lookup, update, and deletion without looping over the whole list every time.
* **`Comparable<Product>` & `Comparator<Product>` (Task 2 – Sorting):** `Comparable` defines the default sort order (`category` ascending, `stock` descending, `name` ascending) right inside `Product`. `Comparator` lets us switch to other sort orders (like lowest stock first) without changing `Product`.
* **`ArrayDeque<String>` (Task 3 – Last 10 Stock Movements):** Adding new movements at the back (`addLast`) and dropping the oldest movement from the front (`removeFirst`) once the size reaches 10 is fast and natural with a double-ended queue.
* **`Repository<T extends Identifiable>` (Task 4 – Bounded Generics):** Restricting `T` with `extends Identifiable` gives compile-time type safety while letting one generic `Repository` class manage both `Product` and `Supplier` objects.
* **Autoboxing, `Integer` Cache & `==` vs `equals()` (Task 5):** Converting `int` to `Integer` is autoboxing. Java caches `Integer` instances from `-128` to `127`, so `==` may be `true` for `100` but `false` for `250` (two separate objects). Always use `.equals()` to compare `Integer` values.
