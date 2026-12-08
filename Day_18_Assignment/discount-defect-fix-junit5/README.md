# Defect Reproduction and Fix (JUnit 5)

Beginner-friendly solution for **Set 3 – Defect Reproduction and Fix** (Java Track – Day 18 Assignment: Testing Fundamentals, JUnit 5 and Mockito).

## Project Structure

```text
discount-defect-fix-junit5/
├── .gitignore
├── pom.xml
├── README.md
├── docs/
│   ├── before-after-test-output.txt
│   └── test-strategy-note.md
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── checkout/
    │               ├── BuggyDiscountCalculator.java
    │               └── DiscountCalculator.java
    └── test/
        └── java/
            └── com/
                └── checkout/
                    └── DiscountCalculatorTest.java
```

## How to Run Tests (Beginner Steps)

1. Open a terminal inside the `discount-defect-fix-junit5` folder.
2. Run all JUnit 5 tests with Maven:
   ```bash
   mvn test
   ```
*(Tip: You can also open this folder directly in IntelliJ IDEA, Eclipse, or VS Code and click the green Run button next to `DiscountCalculatorTest`.)*

## How to Push to GitHub

1. Create a new repository on GitHub (for example, `discount-defect-fix-junit5`).
2. Run these commands inside `discount-defect-fix-junit5`:
   ```bash
   git init
   git add .
   git commit -m "Complete Day 18 Set 3: Defect Reproduction and Fix"
   git branch -M main
   git remote add origin https://github.com/<your-username>/discount-defect-fix-junit5.git
   git push -u origin main
   ```
