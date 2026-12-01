public class OutPatientVisit extends Visit {
    private final double consultationFee;

    public OutPatientVisit(String id, Patient patient, Doctor doctor, double fee) {
        super(id, patient, doctor, VisitType.OUTPATIENT);
        if (fee < 0) throw new IllegalArgumentException("Fee cannot be negative.");
        this.consultationFee = fee;
    }

    @Override
    public double calculateBill() {
        return consultationFee;
    }
}
