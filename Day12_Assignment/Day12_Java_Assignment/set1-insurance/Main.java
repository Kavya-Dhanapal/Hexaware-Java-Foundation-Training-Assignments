public class Main {
    public static void main(String[] args) {
        System.out.println("=== SET 1: INSURANCE POLICY HIERARCHY ===");

        // An array of the parent type can hold different child objects.
        Policy[] policies = {
            new MotorPolicy("M001", PolicyStatus.ACTIVE, 500000),
            new HealthPolicy("H001", PolicyStatus.ACTIVE, 25),
            new TravelPolicy("T001", PolicyStatus.DRAFT, 7),
            new MotorPolicy("M002", PolicyStatus.LAPSED, 300000),
            new HealthPolicy("H002", PolicyStatus.ACTIVE, 40),
            new TravelPolicy("T002", PolicyStatus.ACTIVE, 12),
            new MotorPolicy("M003", PolicyStatus.CANCELLED, 700000),
            new HomePolicy("HM001", PolicyStatus.ACTIVE, 4000000)
        };

        System.out.println("\nPolicy premiums (one polymorphic loop):");
        for (Policy policy : policies) {
            System.out.printf("%s | %s | %s | Premium: Rs. %.2f%n",
                policy.getPolicyNumber(), policy.getPolicyType(),
                policy.getStatus(), policy.calculatePremium());
        }

        // 2D array: rows are regions, columns are months.
        double[][] monthlyCollection = {
            {12000, 15000, 14000},
            {10000, 11000, 13000},
            {9000, 9500, 10500}
        };
        String[] regions = {"North", "South", "West"};

        System.out.println("\nMonthly collection totals by region:");
        for (int i = 0; i < monthlyCollection.length; i++) {
            double total = 0;
            for (int j = 0; j < monthlyCollection[i].length; j++) {
                total += monthlyCollection[i][j];
            }
            System.out.printf("%s: Rs. %.2f%n", regions[i], total);
        }

        // Jagged array: each region can have a different number of branches.
        double[][] branchCollections = {
            {5000, 6000},
            {4000, 4500, 5000},
            {3000}
        };
        System.out.println("\nBranch collection totals (jagged array):");
        for (int i = 0; i < branchCollections.length; i++) {
            double total = 0;
            for (double amount : branchCollections[i]) {
                total += amount;
            }
            System.out.printf("%s: Rs. %.2f%n", regions[i], total);
        }

        System.out.println("\nOpen/Closed Principle:");
        System.out.println("HomePolicy was added as a new subclass. Existing Policy, MotorPolicy,");
        System.out.println("HealthPolicy and TravelPolicy classes did not need to be modified.");
    }
}
