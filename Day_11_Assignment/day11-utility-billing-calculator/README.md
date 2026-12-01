# Day 11 Java Assignment – Utility Billing Calculator

**Selected set:** Set 2 – Utility Billing Calculator  
**Java version:** JDK 25 LTS (the code uses ordinary Java features and should also run on newer/older modern JDKs that support switch expressions)  
**Level:** Beginner-friendly  
**Project type:** Simple Java console application (no external libraries)

## Why Set 2?

Set 2 is a good starting point because it focuses on familiar Java concepts:
- `if` conditions and arithmetic
- `switch` expressions
- `for` and `do-while` loops
- primitive type casting
- formatted console output

The assignment sheet does not provide exact slab rates or fixed charges. This project uses clearly stated sample values so the program can be run and tested. You can change them easily in `BillingCalculator.java`.

## Folder structure

```text
day11-utility-billing-calculator/
├── README.md
├── sample-output.txt
├── test-cases.md
└── src/
    └── com/
        └── assignment/
            └── utilitybilling/
                ├── Main.java
                └── BillingCalculator.java
```

## Sample tariff used in this project

### Energy charge (progressive slabs)

| Units consumed | Rate per unit |
|---|---:|
| First 100 units | ₹1.50 |
| Next 100 units (101–200) | ₹2.50 |
| Next 200 units (201–400) | ₹4.00 |
| Above 400 units | ₹6.00 |

The slab calculation is progressive. For example, 150 units means 100 units at ₹1.50 and 50 units at ₹2.50.

### Fixed charge by category

| Consumer category | Fixed charge |
|---|---:|
| Domestic | ₹50 |
| Commercial | ₹150 |
| Industrial | ₹500 |

### Surcharge and rebate

- Late payment: add 5% of the base amount.
- Online payment: subtract 2% of the base amount.
- Base amount = energy charge + fixed charge.
- If both conditions apply, both adjustments are calculated from the same base amount.

These percentages and rates are sample assumptions for this learning assignment, not official electricity-board tariffs.

## How to run in VS Code

1. Install JDK 25 and make sure `java` and `javac` work in the terminal.
2. Open this project folder in VS Code.
3. Open the terminal (`Terminal` → `New Terminal`).
4. Compile the Java files:

```bash
javac -d out src/com/assignment/utilitybilling/*.java
```

5. Run the program:

```bash
java -cp out com.assignment.utilitybilling.Main
```

You can also open the folder in IntelliJ IDEA or Eclipse and run `Main.java`.

## What the program does

1. Calculates an electricity bill using four progressive slabs.
2. Uses a switch expression to choose the fixed charge for domestic, commercial, or industrial customers.
3. Applies a late-payment surcharge and an online-payment rebate.
4. Uses a `for` loop to print a 12-month sample statement.
5. Uses a `do-while` loop to accept meter readings until the user enters `0`.
6. Demonstrates integer division, overflow, and double-to-int casting, along with safe alternatives.

## Important beginner notes

- `Main.java` contains the program entry point and user interaction.
- `BillingCalculator.java` contains the calculation methods.
- `double` is used here to keep the example easy to understand. Real billing systems should generally use `BigDecimal` for money.
- The 12-month statement uses sample unit values stored in an array. The do-while section separately lets you try your own readings.
- Enter a positive number for a meter reading. Enter `0` to stop.

## GitHub

Create a new empty GitHub repository, then run these commands from this project folder:

```bash
git init
git add .
git commit -m "Complete Day 11 utility billing assignment"
git branch -M main
git remote add origin YOUR_GITHUB_REPOSITORY_URL
git push -u origin main
```

Replace `YOUR_GITHUB_REPOSITORY_URL` with the URL of your own repository.
