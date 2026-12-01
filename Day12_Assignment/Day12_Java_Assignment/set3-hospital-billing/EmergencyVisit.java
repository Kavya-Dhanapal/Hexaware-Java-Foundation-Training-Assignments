public class EmergencyVisit extends Visit {
    private final double baseFee;
    private final double surcharge;

    public EmergencyVisit(String id, Patient patient, Doctor doctor,
                          double baseFee, double surcharge) {
        super(id, patient, doctor, VisitType.EMERGENCY);
        if (baseFee < 0 || surcharge < 0) {
            throw new IllegalArgumentException("Fees cannot be negative.");
        }
        this.baseFee = baseFee;
        this.surcharge = surcharge;
    }

    @Override
    public double calculateBill() {
        return baseFee + surcharge;
    }
}
