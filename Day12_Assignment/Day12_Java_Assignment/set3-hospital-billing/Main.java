public class Main {
    public static void main(String[] args) {
        System.out.println("=== SET 3: HOSPITAL BILLING MODEL ===");

        Doctor generalDoctor = new Doctor("Dr. Kumar", "General");
        Doctor heartDoctor = new Doctor("Dr. Meena", "Cardiology");

        Visit[] visits = {
            new OutPatientVisit("V001", new Patient("Ravi"), generalDoctor, 800),
            new InPatientVisit("V002", new Patient("Priya"), heartDoctor, 3, 2000),
            new EmergencyVisit("V003", new Patient("Arun"), generalDoctor, 1500, 500)
        };

        // One loop; the correct calculateBill() is selected at runtime.
        System.out.println("\nBill summary:");
        for (Visit visit : visits) {
            System.out.printf("%s | %-10s | Patient: %-8s | Doctor: %-10s | Rs. %.2f%n",
                visit.getVisitId(), visit.getVisitType(),
                visit.getPatient().getName(), visit.getDoctor().getName(),
                visit.calculateBill());
        }

        System.out.println("\nOverloaded calculateBill() example:");
        System.out.printf("V001 original bill: Rs. %.2f%n", visits[0].calculateBill());
        System.out.printf("V001 bill after 10%% discount: Rs. %.2f%n",
            visits[0].calculateBill(10));

        // 2D array: rows are departments; columns are three sample months.
        String[] departments = {"General", "Cardiology", "Emergency"};
        double[][] monthlyTotals = {
            {800, 1200, 950},
            {6000, 4500, 5200},
            {2000, 1800, 2300}
        };

        System.out.println("\nDepartment-wise monthly totals:");
        for (int i = 0; i < monthlyTotals.length; i++) {
            double total = 0;
            for (int j = 0; j < monthlyTotals[i].length; j++) {
                total += monthlyTotals[i][j];
            }
            System.out.printf("%s: Rs. %.2f%n", departments[i], total);
        }

        System.out.println("\nComposition example:");
        System.out.println("A Visit HAS-A Patient and HAS-A Doctor.");
        System.out.println("A patient is not a type of visit, and a doctor is not a type");
        System.out.println("of visit. So composition is better than inheriting those classes.");
    }
}
