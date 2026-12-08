# Payment File Ingestion (Java Exception Handling & Stream API)

Beginner-friendly solution for **Set 1 – Payment File Ingestion** (Java Track – Day 16 Assignment: Exception Handling and Stream API).

## Project Structure

```text
payment-file-ingestion/
├── .gitignore
├── README.md
├── data/
│   └── settlement_200_rows.csv
├── output/
│   ├── audit_report.txt
│   └── error_summary_report.txt
└── src/
    └── main/
        └── java/
            └── com/
                └── payments/
                    ├── PaymentException.java
                    ├── ValidationException.java
                    ├── ReconciliationException.java
                    ├── InvalidAmountException.java
                    ├── PaymentRecord.java
                    ├── FailedRow.java
                    ├── AuditWriter.java
                    ├── ExceptionAntiPatternDemo.java
                    └── PaymentIngestionApp.java
```

## How to Run (Beginner Steps)

1. Open a terminal inside the `payment-file-ingestion` folder.
2. Compile all Java source files into an `out` directory:
   ```bash
   javac -d out src/main/java/com/payments/*.java
   ```
3. Run the application:
   ```bash
   java -cp out com.payments.PaymentIngestionApp
   ```

## How to Push to GitHub

1. Create a new repository on GitHub (for example, `payment-file-ingestion`).
2. Run these commands inside `payment-file-ingestion`:
   ```bash
   git init
   git add .
   git commit -m "Complete Day 16 Set 1: Payment File Ingestion"
   git branch -M main
   git remote add origin https://github.com/<your-username>/payment-file-ingestion.git
   git push -u origin main
   ```

## Key Concepts Explained (Tasks 1–5)

1. **Exception Chaining (`NumberFormatException` → `InvalidAmountException`):** When `Double.parseDouble(rawAmount)` fails, we catch `NumberFormatException` and throw `new InvalidAmountException("...", nfe)` so the original root cause is preserved in the stack trace.
2. **`try-with-resources` Closing Order:** Resources are closed automatically in **reverse order of declaration**. Since `BufferedReader` is declared first and `AuditWriter` second, `AuditWriter.close()` runs first, followed by `BufferedReader.close()`.
3. **Exception Hierarchy & Catch Ordering:**
   ```text
   PaymentException (Base Checked Exception)
   ├── ValidationException
   │   └── InvalidAmountException
   └── ReconciliationException
   ```
   More specific subclasses (`InvalidAmountException`) must always be caught **before** parent classes (`ValidationException` and `PaymentException`), otherwise Java produces an unreachable catch block compile error.
4. **Anti-Patterns Removed (`ExceptionAntiPatternDemo.java`):**
   * *Swallowed Exception:* Never leave a `catch` block empty—log or wrap and rethrow it so failures are visible.
   * *Catching `Exception` Broadly:* Catching `Exception` hides unexpected bugs like `NullPointerException`. Catch specific exceptions (`NumberFormatException`) instead.
5. **Stream API Aggregations:**
   * `Collectors.groupingBy(FailedRow::getErrorType, TreeMap::new, Collectors.counting())` counts failures per exception type.
   * `Collectors.groupingBy(PaymentRecord::getPaymentMode, TreeMap::new, Collectors.summingDouble(PaymentRecord::getAmount))` sums valid settlement amounts by payment mode.
