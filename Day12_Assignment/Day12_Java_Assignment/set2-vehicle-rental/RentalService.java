// Responsible for rental calculations; it does not print bills.
public class RentalService {
    public double getLateFee(Vehicle vehicle, int lateDays) {
        return vehicle.lateFee(lateDays);
    }
}
