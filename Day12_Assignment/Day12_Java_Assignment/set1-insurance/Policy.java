public abstract class Policy {
    private final String policyNumber;
    private PolicyStatus status;

    public Policy(String policyNumber, PolicyStatus status) {
        if (policyNumber == null || policyNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Policy number cannot be empty.");
        }
        this.policyNumber = policyNumber;
        this.status = status;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public PolicyStatus getStatus() {
        return status;
    }

    public void setStatus(PolicyStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }
        this.status = status;
    }

    public abstract double calculatePremium();
    public abstract String getPolicyType();
}
