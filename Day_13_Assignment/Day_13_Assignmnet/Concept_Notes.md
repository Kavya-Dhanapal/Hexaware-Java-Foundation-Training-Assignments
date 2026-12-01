# Simple Concept Notes – Day 13 Set 1

## equals() and hashCode()
`equals()` checks whether two objects should be considered equal. Here, customers are equal when their cleaned email addresses match. `hashCode()` provides a number used by `HashSet`.

**Contract:** If `a.equals(b)` is true, both objects must have the same hash code. The reverse is not guaranteed: equal hash codes do not always mean equal objects.

## HashSet
`HashSet` uses `hashCode()` and `equals()` to identify duplicates. The two Asha records have the same normalised email, so only one is kept.

## Record
A record is a compact way to create a data-carrier class. Java generates `equals()`, `hashCode()` and `toString()`. The compact constructor in this example cleans the email before storing it. Since the record has only an email component, generated equality is based on that email.

## String methods
- `trim()` removes spaces at the beginning and end.
- `toLowerCase()` converts text to lowercase.
- `split()` divides a string into parts.
- `substring()` extracts part of a string.

## String immutability and String Constant Pool
Strings cannot be changed after creation. `concat()` returns a new String, leaving the original unchanged.

- `==` checks whether two references point to the same object.
- `equals()` checks whether their text is the same.
- Identical String literals can refer to the same pooled object.
- `new String("Java")` creates a separate object, even though its content is the same.

## Interface methods
A `default` method has a body and can be inherited by implementing classes. A `static` interface method is called using the interface name.

## Marker and functional interfaces
A marker interface has no methods. `Auditable` marks a customer as suitable for audit-related handling.

A functional interface has exactly one abstract method. `CustomerAction` has one method and can be implemented with a lambda expression.
