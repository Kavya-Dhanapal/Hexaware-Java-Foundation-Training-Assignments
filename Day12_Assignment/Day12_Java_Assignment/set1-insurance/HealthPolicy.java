public class HealthPolicy extends Policy {
    private final int age;

    public HealthPolicy(String number, PolicyStatus status, int age) {
        super(number, status);
        if (age <= 0) throw new IllegalArgumentException("Age must be positive.");
        this.age = age;
    }

    @Override
    public double calculatePremium() {
        return 2000 + (age * 50); // Sample formula
    }

    @Override
    public String getPolicyType() {
        return "Health";
    }
}
