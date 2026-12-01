public class TravelPolicy extends Policy {
    private final int travelDays;

    public TravelPolicy(String number, PolicyStatus status, int travelDays) {
        super(number, status);
        if (travelDays <= 0) throw new IllegalArgumentException("Travel days must be positive.");
        this.travelDays = travelDays;
    }

    @Override
    public double calculatePremium() {
        return travelDays * 100; // Sample: 100 per day
    }

    @Override
    public String getPolicyType() {
        return "Travel";
    }
}
