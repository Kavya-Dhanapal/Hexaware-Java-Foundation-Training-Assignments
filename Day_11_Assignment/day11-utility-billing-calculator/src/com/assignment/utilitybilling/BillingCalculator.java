package com.assignment.utilitybilling;

/**
 * Contains the simple electricity bill calculation methods.
 */
public class BillingCalculator {

    // Calculates the energy charge using progressive slabs.
    public double calculateEnergyCharge(int units) {
        if (units < 0) {
            throw new IllegalArgumentException("Units cannot be negative.");
        }

        double charge = 0;

        if (units <= 100) {
            charge = units * 1.50;
        } else if (units <= 200) {
            charge = (100 * 1.50) + ((units - 100) * 2.50);
        } else if (units <= 400) {
            charge = (100 * 1.50)
                    + (100 * 2.50)
                    + ((units - 200) * 4.00);
        } else {
            charge = (100 * 1.50)
                    + (100 * 2.50)
                    + (200 * 4.00)
                    + ((units - 400) * 6.00);
        }

        return charge;
    }

    // A switch expression returns the fixed charge for the category.
    public double getFixedCharge(String category) {
        return switch (category.toLowerCase()) {
            case "domestic" -> 50.00;
            case "commercial" -> 150.00;
            case "industrial" -> 500.00;
            default -> throw new IllegalArgumentException(
                    "Invalid category. Choose domestic, commercial, or industrial.");
        };
    }

    // Calculates the complete bill.
    public double calculateBill(int units, String category,
                                boolean latePayment, boolean onlinePayment) {
        double energyCharge = calculateEnergyCharge(units);
        double fixedCharge = getFixedCharge(category);
        double baseAmount = energyCharge + fixedCharge;

        double surcharge = latePayment ? baseAmount * 0.05 : 0;
        double rebate = onlinePayment ? baseAmount * 0.02 : 0;

        // Operator precedence: multiplication (*) happens before addition (+)
        // and subtraction (-). Parentheses make the intended calculation clear.
        double finalBill = baseAmount + surcharge - rebate;

        return finalBill;
    }

    public double calculateSurcharge(int units, String category, boolean latePayment) {
        double baseAmount = calculateEnergyCharge(units) + getFixedCharge(category);
        return latePayment ? baseAmount * 0.05 : 0;
    }

    public double calculateRebate(int units, String category, boolean onlinePayment) {
        double baseAmount = calculateEnergyCharge(units) + getFixedCharge(category);
        return onlinePayment ? baseAmount * 0.02 : 0;
    }
}
