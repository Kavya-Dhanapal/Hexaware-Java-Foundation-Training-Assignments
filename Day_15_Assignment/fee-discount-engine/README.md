# Fee and Discount Engine (Java 8 Features)

Beginner-friendly solution for **Set 2 – Fee and Discount Engine** (Java Track – Day 15 Assignment: Lambda Expressions, Functional Interfaces, Method References, Optional, and Date-Time).

## Project Structure

```text
fee-discount-engine/
├── .gitignore
├── README.md
├── docs/
│   └── sample-runs.txt
└── src/
    └── main/
        └── java/
            └── com/
                └── schoolfees/
                    ├── DiscountRule.java
                    ├── StudentFeeRecord.java
                    ├── LegacyFeeCalculator.java
                    └── RefactoredFeeEngine.java
```

## How to Run (Beginner Steps)

1. Open a terminal inside the `fee-discount-engine` folder.
2. Compile the Java source files into an `out` folder:
   ```bash
   javac -d out src/main/java/com/schoolfees/*.java
   ```
3. Run the main program:
   ```bash
   java -cp out com.schoolfees.RefactoredFeeEngine
   ```

## How to Push to GitHub

1. Create a new repository on GitHub (for example, `fee-discount-engine`).
2. Run these commands inside `fee-discount-engine`:
   ```bash
   git init
   git add .
   git commit -m "Complete Day 15 Set 2: Fee and Discount Engine"
   git branch -M main
   git remote add origin https://github.com/<your-username>/fee-discount-engine.git
   git push -u origin main
   ```

## Refactoring Comparison & Key Takeaways

* **Custom `@FunctionalInterface` + Default Method (`DiscountRule`):** Has one abstract method (`applyDiscount`) so lambdas can implement it cleanly, plus a `default` method (`applySafely`) that prevents negative fee totals.
* **`andThen` vs `compose`:**
  * `f.andThen(g)` runs `f` first, then `g` (left-to-right).
  * `f.compose(g)` runs `g` first, then `f` (right-to-left). Changing the order changes percentage + flat discount totals.
* **Procedural (`LegacyFeeCalculator`) vs Refactored (`RefactoredFeeEngine`):** Replaced raw `null` returns and repetitive `if` checks with `Optional`, `map`, and `orElse` so callers are reminded to handle missing values safely.
* **Four Method Reference Types:**
  1. Static: `Integer::parseInt`
  2. Bound instance: `prefix::concat`
  3. Unbound instance: `String::toUpperCase`
  4. Constructor: `StringBuilder::new`
* **Avoiding `Optional` Misuse:** Do not use `Optional` as a class field or method parameter (use plain types and return `Optional`), and prefer `ifPresentOrElse` / `map` / `orElse` over `if (opt.isPresent()) { opt.get(); }`.
