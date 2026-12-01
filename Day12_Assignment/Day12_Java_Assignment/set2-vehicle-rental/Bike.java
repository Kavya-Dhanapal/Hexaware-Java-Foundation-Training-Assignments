public class Bike extends Vehicle {
    public Bike(String registrationNumber) {
        super(registrationNumber, VehicleType.BIKE);
    }

    @Override
    public double lateFee(int days) {
        return days <= 0 ? 0 : days * 100;
    }
}
