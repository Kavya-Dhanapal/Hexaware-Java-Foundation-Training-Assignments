# Day 13 – Set 1: Customer Master De-duplication

## Selected set
Set 1 is used because it covers the assignment topics in one beginner-friendly Java program.

## Requirements
- JDK 17 or later
- VS Code, IntelliJ, Eclipse, or Command Prompt / PowerShell

## Run the program
Open a terminal in this folder and run:

```bash
javac CustomerMasterDemo.java
java CustomerMasterDemo
```

## Included tasks
1. Customer class with `equals()`, `hashCode()` and `toString()` based on normalised email.
2. Duplicate removal using `HashSet`.
3. Record version and comparison of generated methods.
4. String cleaning, full-name splitting, phone masking, immutability and String Constant Pool.
5. `Notifier` interface with a default method and a static helper; `EmailNotifier` and `SmsNotifier`.
6. Marker interface and functional interface examples.

`HashSet` does not guarantee display order. Your two unique customer records may appear in a different order. The unique count should be 2.
