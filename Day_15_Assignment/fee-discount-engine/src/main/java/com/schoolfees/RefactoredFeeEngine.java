package com.schoolfees;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Refactored ("after Java 8") fee engine using:
 * - Custom @FunctionalInterface (DiscountRule) with default method
 * - Function.andThen and Function.compose chaining
 * - Streams & Optional instead of returning null
 * - All 4 method reference kinds
 * - Proper Optional usage (no Optional fields, no Optional parameters, no isPresent()+get())
 */
public class RefactoredFeeEngine {

    // Task 1: Three discount rules configured with DiscountRule
    public static final DiscountRule EARLY_BIRD_10_PCT = fee -> fee * 0.90;
    public static final DiscountRule SIBLING_5_PCT = fee -> fee * 0.95;
    public static final DiscountRule SCHOLARSHIP_500_FLAT = fee -> fee - 500.0;

    // Task 3: Refactored lookup returning Optional instead of null
    public Optional<String> findStudentNameById(List<StudentFeeRecord> records, String id) {
        if (records == null || id == null) {
            return Optional.empty();
        }
        return records.stream()
                .filter(r -> r != null && id.equals(r.getStudentId()))
                .map(StudentFeeRecord::getName)
                .findFirst();
    }

    // Task 5 (Proper style): Pass a plain String id and return Optional<StudentFeeRecord>
    public Optional<StudentFeeRecord> findRecordById(List<StudentFeeRecord> records, String studentId) {
        if (records == null || studentId == null) {
            return Optional.empty();
        }
        return records.stream()
                .filter(r -> r != null && studentId.equals(r.getStudentId()))
                .findFirst();
    }

    // Task 4: Demonstrates all 4 method reference types in one clear place
    public void demonstrateAllFourMethodReferences() {
        // 1. Static method reference: ClassName::staticMethod
        Function<String, Integer> parseIntRef = Integer::parseInt;

        // 2. Bound instance method reference: existingInstance::instanceMethod
        String prefix = "STUDENT-ID: ";
        Function<String, String> attachPrefixRef = prefix::concat;

        // 3. Unbound instance method reference: ClassName::instanceMethod
        Function<String, String> toUpperRef = String::toUpperCase;

        // 4. Constructor reference: ClassName::new
        Supplier<StringBuilder> newBuilderRef = StringBuilder::new;

        int parsedCode = parseIntRef.apply("1042");
        String upperId = toUpperRef.apply("stu-1042");
        String formatted = attachPrefixRef.apply(upperId);

        StringBuilder sb = newBuilderRef.get();
        sb.append(formatted).append(" | Code=").append(parsedCode);

        System.out.println("  [Method Refs] " + sb.toString());
    }

    // Task 5: Anti-pattern vs Clean style
    public void demonstrateOptionalBestPractices(List<StudentFeeRecord> records) {
        // BAD (Anti-pattern): checking isPresent() then calling get()
        Optional<StudentFeeRecord> maybeStudent = findRecordById(records, "STU-02");
        if (maybeStudent.isPresent()) { // Avoid this verbose pattern
            System.out.println("  [Avoid isPresent+get] Found: " + maybeStudent.get().getName());
        }

        // GOOD (Idiomatic Optional): ifPresentOrElse / map / orElse
        findRecordById(records, "STU-02").ifPresentOrElse(
                s -> System.out.println("  [Idiomatic ifPresentOrElse] Found: " + s.getName()),
                () -> System.out.println("  [Idiomatic ifPresentOrElse] Student not found")
        );

        String missingName = findRecordById(records, "STU-999")
                .map(StudentFeeRecord::getName)
                .orElse("Guest Student");
        System.out.println("  [Idiomatic map+orElse] Lookup STU-999 -> " + missingName);
    }

    public static void main(String[] args) {
        RefactoredFeeEngine engine = new RefactoredFeeEngine();
        LegacyFeeCalculator legacy = new LegacyFeeCalculator();

        double startingFee = 1000.00;

        // --- TASK 1 & TASK 2: andThen vs compose order verification ---
        System.out.println("=== TASK 1 & 2: DISCOUNT RULES & FUNCTION CHAINING ===");
        System.out.printf("Starting Fee: %.2f%n", startingFee);

        // Using custom DiscountRule default method applySafely
        System.out.printf("Early Bird only (applySafely): %.2f%n", EARLY_BIRD_10_PCT.applySafely(startingFee));

        // Convert DiscountRule to Function<Double, Double>
        Function<Double, Double> earlyBirdFn = EARLY_BIRD_10_PCT::applyDiscount;
        Function<Double, Double> siblingFn = SIBLING_5_PCT::applyDiscount;
        Function<Double, Double> scholarshipFn = SCHOLARSHIP_500_FLAT::applyDiscount;

        // andThen: runs left-to-right -> (1000 * 0.90 = 900) * 0.95 = 855 -> 855 - 500 = 355.00
        Function<Double, Double> andThenChain = earlyBirdFn
                .andThen(siblingFn)
                .andThen(scholarshipFn);

        // compose: f.compose(g) runs g FIRST, then f!
        // Here, scholarshipFn.compose(earlyBirdFn) runs earlyBirdFn FIRST (1000 -> 900), then scholarshipFn (900 -> 400).
        Function<Double, Double> composeChain = scholarshipFn.compose(earlyBirdFn);

        // Contrast order: if scholarship is applied BEFORE 10% discount:
        // (1000 - 500 = 500) * 0.90 = 450.00 (different from 400.00!)
        Function<Double, Double> scholarshipThenEarlyBird = earlyBirdFn.compose(scholarshipFn);

        System.out.printf("andThen (EarlyBird -> Sibling -> -500): %.2f%n", andThenChain.apply(startingFee));
        System.out.printf("compose (scholarship.compose(earlyBird)): %.2f%n", composeChain.apply(startingFee));
        System.out.printf("compose (earlyBird.compose(scholarship)): %.2f%n", scholarshipThenEarlyBird.apply(startingFee));

        // --- TASK 3: Procedural vs Refactored Comparison ---
        System.out.println("
=== TASK 3: REFACTORING & OPTIONAL ===");
        List<StudentFeeRecord> students = List.of(
                new StudentFeeRecord("STU-01", "Aarav Sharma", 1000.0, true, true, false),
                new StudentFeeRecord("STU-02", "Meera Nair", 1000.0, true, false, true),
                new StudentFeeRecord("STU-03", "Rohan Verma", 800.0, false, false, false)
        );

        StudentFeeRecord sample = students.get(1);
        double oldResult = legacy.calculateProceduralFee(sample);
        double newResult = scholarshipFn.compose(earlyBirdFn).apply(sample.getBaseFee());
        System.out.printf("Student %s -> Legacy: %.2f | Refactored (EarlyBird + Scholarship): %.2f%n",
                sample.getName(), oldResult, newResult);

        String foundName = engine.findStudentNameById(students, "STU-01")
                .orElse("Unknown Student");
        System.out.println("Optional lookup STU-01 -> " + foundName);

        // --- TASK 4: All 4 Method References ---
        System.out.println("
=== TASK 4: ALL FOUR METHOD REFERENCES ===");
        engine.demonstrateAllFourMethodReferences();

        // --- TASK 5: Optional Best Practices ---
        System.out.println("
=== TASK 5: OPTIONAL BEST PRACTICES ===");
        engine.demonstrateOptionalBestPractices(students);
    }
}
