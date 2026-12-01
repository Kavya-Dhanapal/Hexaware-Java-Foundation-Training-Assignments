// Added as a new type without changing Policy or the existing policy classes.
public class HomePolicy extends Policy {
    private final double homeValue;

    public HomePolicy(String number, PolicyStatus status, double homeValue) {
        super(number, status);
        if (homeValue <= 0) throw new IllegalArgumentException("Home value must be positive.");
        this.homeValue = homeValue;
    }

    @Override
    public double calculatePremium() {
        return homeValue * 0.005; // Sample: 0.5% of home value
    }

    @Override
    public String getPolicyType() {
        return "Home";
    }
}
