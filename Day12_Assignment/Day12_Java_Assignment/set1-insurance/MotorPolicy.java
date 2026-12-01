public class MotorPolicy extends Policy {
    private final double vehicleValue;

    public MotorPolicy(String number, PolicyStatus status, double vehicleValue) {
        super(number, status);
        if (vehicleValue <= 0) throw new IllegalArgumentException("Vehicle value must be positive.");
        this.vehicleValue = vehicleValue;
    }

    @Override
    public double calculatePremium() {
        return vehicleValue * 0.02; // Sample: 2% of vehicle value
    }

    @Override
    public String getPolicyType() {
        return "Motor";
    }
}
