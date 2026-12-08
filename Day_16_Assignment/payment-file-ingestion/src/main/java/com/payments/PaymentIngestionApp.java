package com.payments;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Day 16 Assignment - Set 1: Payment File Ingestion
 * Covers:
 * 1. Reading 200-row CSV, throwing/handling NumberFormatException & InvalidAmountException with cause chaining
 * 2. try-with-resources with BufferedReader and custom AutoCloseable AuditWriter (showing close order)
 * 3. Exception hierarchy (PaymentException -> ValidationException / ReconciliationException) & catch order
 * 4. Fixing swallowed exceptions & overly broad catch(Exception)
 * 5. Stream API groupingBy + counting() for failures and summingDouble() for valid totals per payment mode
 */
public class PaymentIngestionApp {

    private static final Set<String> ALLOWED_MODES = Set.of("UPI", "CARD", "NETBANKING", "WALLET");

    public static void main(String[] args) {
        Path inputCsv = Path.of("data", "settlement_200_rows.csv");
        Path auditOutput = Path.of("output", "audit_report.txt");

        List<PaymentRecord> validRecords = new ArrayList<>();
        List<FailedRow> failedRows = new ArrayList<>();

        System.out.println("=== 1 & 2. INGESTING 200-ROW SETTLEMENT CSV WITH TRY-WITH-RESOURCES ===");

        // Task 2: Two resources declared in try-with-resources:
        // Resource 1: BufferedReader (declared first -> closed SECOND)
        // Resource 2: AuditWriter    (declared second -> closed FIRST)
        try (
            BufferedReader reader = new BufferedReader(Files.newBufferedReader(inputCsv)) {
                @Override
                public void close() throws IOException {
                    super.close();
                    System.out.println("[Resource Closed] BufferedReader closed SECOND (reverse declaration order).");
                }
            };
            AuditWriter auditWriter = new AuditWriter(auditOutput)
        ) {
            String header = reader.readLine(); // Skip CSV header
            auditWriter.log("AUDIT LOG START | Header: " + header);

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    PaymentRecord record = parseAndValidateRow(line);
                    validRecords.add(record);
                } catch (InvalidAmountException e) {
                    // Most specific exception caught FIRST
                    String causeName = (e.getCause() != null) ? e.getCause().getClass().getSimpleName() : "None";
                    failedRows.add(new FailedRow(lineNumber, "InvalidAmountException", line,
                            e.getMessage() + " (Cause: " + causeName + ")"));
                    auditWriter.log("LINE " + lineNumber + " FAILED [InvalidAmountException]: " + e.getMessage());
                } catch (ValidationException e) {
                    // Parent validation exception caught SECOND
                    failedRows.add(new FailedRow(lineNumber, "ValidationException", line, e.getMessage()));
                    auditWriter.log("LINE " + lineNumber + " FAILED [ValidationException]: " + e.getMessage());
                } catch (ReconciliationException e) {
                    // Sibling reconciliation exception caught THIRD
                    failedRows.add(new FailedRow(lineNumber, "ReconciliationException", line, e.getMessage()));
                    auditWriter.log("LINE " + lineNumber + " FAILED [ReconciliationException]: " + e.getMessage());
                } catch (PaymentException e) {
                    // Base PaymentException caught LAST
                    failedRows.add(new FailedRow(lineNumber, "PaymentException", line, e.getMessage()));
                    auditWriter.log("LINE " + lineNumber + " FAILED [PaymentException]: " + e.getMessage());
                }
            }

            auditWriter.log("AUDIT LOG END | Valid Rows: " + validRecords.size() + " | Failed Rows: " + failedRows.size());
        } catch (IOException ioEx) {
            System.err.println("File I/O Error while reading/writing settlement files: " + ioEx.getMessage());
            return;
        }

        // --- TASK 5: Streams Summary using Collectors.groupingBy ---
        System.out.println("
=== 3. SUMMARY REPORT (USING JAVA STREAMS) ===");
        System.out.println("Total Valid Rows Processed : " + validRecords.size());
        System.out.println("Total Failed Rows Reported : " + failedRows.size());

        // Count failures per error type using groupingBy + counting()
        Map<String, Long> failureCountsByType = failedRows.stream()
                .collect(Collectors.groupingBy(
                        FailedRow::getErrorType,
                        TreeMap::new,
                        Collectors.counting()
                ));

        System.out.println("
Failures per Error Type:");
        failureCountsByType.forEach((errorType, count) ->
                System.out.printf("  - %-24s : %d%n", errorType, count));

        // Total valid amount per payment mode using groupingBy + summingDouble()
        Map<String, Double> totalAmountByMode = validRecords.stream()
                .collect(Collectors.groupingBy(
                        PaymentRecord::getPaymentMode,
                        TreeMap::new,
                        Collectors.summingDouble(PaymentRecord::getAmount)
                ));

        System.out.println("
Total Settlement Amount per Payment Mode:");
        totalAmountByMode.forEach((mode, total) ->
                System.out.printf("  - %-12s : %.2f%n", mode, total));

        System.out.println("
Sample Failed Rows (First 5):");
        failedRows.stream()
                .limit(5)
                .forEach(f -> System.out.println("  " + f));
    }

    /**
     * Parses a CSV row (txnId,paymentMode,amount,status) and throws specific checked exceptions.
     */
    private static PaymentRecord parseAndValidateRow(String line) throws PaymentException {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            throw new ValidationException("Expected 4 columns, found " + parts.length);
        }

        String txnId = parts[0].trim();
        String mode = parts[1].trim().toUpperCase();
        String rawAmount = parts[2].trim();
        String status = parts[3].trim().toUpperCase();

        if (txnId.isEmpty() || !ALLOWED_MODES.contains(mode)) {
            throw new ValidationException("Invalid transaction ID or unsupported payment mode: '" + mode + "'");
        }

        // Task 1: Parse amount, catch NumberFormatException, and wrap it inside InvalidAmountException (exception chaining)
        double amount;
        try {
            amount = Double.parseDouble(rawAmount);
        } catch (NumberFormatException nfe) {
            throw new InvalidAmountException("Invalid numeric amount '" + rawAmount + "'", nfe);
        }

        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be positive, got: " + amount);
        }

        // Task 3: Reconciliation check for settlement status
        if (!"SETTLED".equals(status)) {
            throw new ReconciliationException("Transaction " + txnId + " status is '" + status + "', expected 'SETTLED'");
        }

        return new PaymentRecord(txnId, mode, amount);
    }
}
