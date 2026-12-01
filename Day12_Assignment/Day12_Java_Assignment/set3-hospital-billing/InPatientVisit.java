public class InPatientVisit extends Visit {
    private final int days;
    private final double dailyCharge;

    public InPatientVisit(String id, Patient patient, Doctor doctor,
                          int days, double dailyCharge) {
        super(id, patient, doctor, VisitType.INPATIENT);
        if (days <= 0 || dailyCharge < 0) {
            throw new IllegalArgumentException("Days must be positive and charge cannot be negative.");
        }
        this.days = days;
        this.dailyCharge = dailyCharge;
    }

    @Override
    public double calculateBill() {
        return days * dailyCharge;
    }
}
