# Java Track – Day 12 Assignment
## Beginner-friendly solutions: Arrays, Enums and Object-Oriented Programming

This repository contains solutions for **all three sets** in the assignment:

1. Insurance Policy Hierarchy
2. Vehicle Rental System
3. Hospital Billing Model

Each set is a separate, small Java console application. The code uses beginner-friendly class names, comments, simple calculations, and sample output.

## Requirements

- Java JDK 8 or newer
- A terminal / command prompt
- Any editor (VS Code, IntelliJ IDEA, Eclipse, or Notepad)

Check Java is installed:

```bash
java -version
javac -version
```

## Run a set

Open a terminal in this repository folder. For example, to run Set 1:

```bash
cd set1-insurance
javac *.java
java Main
```

For Set 2:

```bash
cd set2-vehicle-rental
javac *.java
java Main
```

For Set 3:

```bash
cd set3-hospital-billing
javac *.java
java Main
```

If you are using Windows PowerShell, the same commands work. Run each set from its own folder so compiled `.class` files stay separate.

## Repository structure

```text
Day12_Java_Assignment/
├── README.md
├── .gitignore
├── set1-insurance/
│   ├── *.java
│   ├── output.txt
│   └── CLASS_DIAGRAM.md
├── set2-vehicle-rental/
│   ├── *.java
│   ├── output.txt
│   └── CLASS_DIAGRAM.md
└── set3-hospital-billing/
    ├── *.java
    ├── output.txt
    └── CLASS_DIAGRAM.md
```

## Concepts demonstrated

- **Array:** stores multiple objects of the same parent type.
- **2D array:** stores values in rows and columns, such as monthly totals.
- **Jagged array:** a 2D array where each row can have a different length.
- **Enum:** a fixed list of allowed values.
- **Encapsulation:** fields are private and accessed through methods.
- **Inheritance:** child classes reuse and specialize a parent class.
- **Polymorphism:** a parent-class reference can call the correct child-class method at runtime.
- **Abstract class:** a base class that provides shared structure and may require child classes to implement methods.
- **Interface:** a contract that unrelated classes can implement.
- **Composition (HAS-A):** one class contains objects of other classes.
- **Overloading:** same method name with different parameters.
- **Overriding:** a child class provides its own implementation of a parent method.

## GitHub upload

1. Extract this ZIP file.
2. Open the extracted `Day12_Java_Assignment` folder.
3. Create a new empty repository on GitHub.
4. Upload the folder contents, or use Git:

```bash
git init
git add .
git commit -m "Add beginner-friendly Day 12 Java assignment"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```

Replace the example GitHub URL with your repository URL.

## Notes

The assignment brief does not provide exact business rates or formulas. The solutions therefore use clearly labelled sample values so that the OOP concepts can be demonstrated. You can change these values in the relevant constructors or enums.
