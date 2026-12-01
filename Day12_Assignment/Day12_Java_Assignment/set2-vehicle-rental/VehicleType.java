public enum VehicleType {
    CAR(1500), BIKE(500), VAN(2500);

    private final double dailyRate;

    VehicleType(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public double getDailyRate() {
        return dailyRate;
    }
}
