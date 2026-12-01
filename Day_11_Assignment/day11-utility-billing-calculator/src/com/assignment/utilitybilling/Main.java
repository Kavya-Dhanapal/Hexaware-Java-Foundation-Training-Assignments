package com.assignment.utilitybilling;

import java.util.Scanner;

/**
 * Program entry point for the Utility Billing Calculator.
 */
public class Main {

    public static void main(String[] args) {
        var scanner = new Scanner(System.in);
        var calculator = new BillingCalculator();

        System.out.println("==================================");
        System.out.println("      UTILITY BILLING CALCULATOR");
        System.out.println("==================================");

        String category = readCategory(scanner);
        boolean latePayment = readYesNo(scanner, "Is the payment late? (yes/no): ");
        boolean onlinePayment = readYesNo(scanner, "Is this an online payment? (yes/no): ");

        // Sample readings for the 12-month statement.
        int[] monthlyUnits = {
            80, 110, 145, 190, 210, 250,
            280, 320, 360, 410, 450, 500
        };

        System.out.println();
        System.out.println("12-MONTH SAMPLE BILL STATEMENT");
        System.out.printf("%-10s %-12s %-18s%n", "Month", "Units", "Bill (Rs.)");
        System.out.println("------------------------------------------");

        double yearlyTotal = 0;

        // A for loop prints one bill for each month.
        for (int i = 0; i < monthlyUnits.length; i++) {
            int units = monthlyUnits[i];
            double bill = calculator.calculateBill(
                    units, category, latePayment, onlinePayment);

            yearlyTotal += bill;

            System.out.printf("%-10d %-12d %-18.2f%n",
                    (i + 1), units, bill);
        }

        System.out.println("------------------------------------------");
        System.out.printf("Yearly total: Rs. %.2f%n", yearlyTotal);

        // do-while executes at least once and stops when the user enters 0.
        System.out.println();
        System.out.println("TRY YOUR OWN METER READINGS");
        System.out.println("Enter units consumed (enter 0 to stop).");

        int reading;
        do {
            System.out.print("Enter meter reading in units: ");
            while (!scanner.hasNextInt()) {
                System.out.print("Please enter a whole number: ");
                scanner.next();
            }

            reading = scanner.nextInt();

            if (reading < 0) {
                System.out.println("Reading cannot be negative. Try again.");
            } else if (reading > 0) {
                double bill = calculator.calculateBill(
                        reading, category, latePayment, onlinePayment);
                System.out.printf("Estimated bill for %d units: Rs. %.2f%n",
                        reading, bill);
            }

        } while (reading != 0);

        showCastingExamples();

        System.out.println();
        System.out.println("Thank you for using the Utility Billing Calculator!");
        scanner.close();
    }

    private static String readCategory(Scanner scanner) {
        while (true) {
            System.out.print("Enter consumer category (domestic/commercial/industrial): ");
            String category = scanner.next().toLowerCase();

            if (category.equals("domestic")
                    || category.equals("commercial")
                    || category.equals("industrial")) {
                return category;
            }

            System.out.println("Invalid category. Please try again.");
        }
    }

    private static boolean readYesNo(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            String answer = scanner.next().toLowerCase();

            if (answer.equals("yes")) {
                return true;
            } else if (answer.equals("no")) {
                return false;
            }

            System.out.println("Please enter yes or no.");
        }
    }

    private static void showCastingExamples() {
        System.out.println();
        System.out.println("JAVA PRIMITIVE CASTING EXAMPLES");

        // 1. Integer division: the decimal part is lost.
        int wrongAverage = 5 / 2;
        double correctAverage = 5 / 2.0;
        System.out.println("Integer division (5 / 2): " + wrongAverage);
        System.out.println("Correct decimal division (5 / 2.0): " + correctAverage);

        // 2. Integer overflow: an int cannot store a value above its maximum.
        int maxInt = Integer.MAX_VALUE;
        int overflowResult = maxInt + 1;
        System.out.println("Integer overflow (Integer.MAX_VALUE + 1): " + overflowResult);

        // Use long when a value may be larger than the int range.
        long saferResult = (long) Integer.MAX_VALUE + 1;
        System.out.println("Using long instead: " + saferResult);

        // 3. Converting double to int removes the decimal part.
        double exactAmount = 125.75;
        int truncatedAmount = (int) exactAmount;
        System.out.println("double value: " + exactAmount);
        System.out.println("After casting to int: " + truncatedAmount);

        // Keep a double when the decimal part is important for a bill.
        System.out.println("Correct approach for bill amount: " + exactAmount);
    }
}
