public abstract class Visit {
    private final String visitId; // final makes the ID immutable
    private final Patient patient;
    private final Doctor doctor;
    private final VisitType visitType;

    public Visit(String visitId, Patient patient, Doctor doctor, VisitType visitType) {
        if (visitId == null || visitId.trim().isEmpty()) {
            throw new IllegalArgumentException("Visit ID cannot be empty.");
        }
        if (patient == null || doctor == null || visitType == null) {
            throw new IllegalArgumentException("Patient, doctor and visit type are required.");
        }
        this.visitId = visitId;
        this.patient = patient;
        this.doctor = doctor;
        this.visitType = visitType;
    }

    public String getVisitId() {
        return visitId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public VisitType getVisitType() {
        return visitType;
    }

    public abstract double calculateBill();

    // Overloaded method: calculate a bill after applying a discount percentage.
    public double calculateBill(double discountPercent) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be from 0 to 100.");
        }
        return calculateBill() * (1 - discountPercent / 100);
    }
}
