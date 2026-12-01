public class Rental {
    private final Vehicle vehicle;   // HAS-A Vehicle
    private final Customer customer; // HAS-A Customer
    private final int days;

    public Rental(Vehicle vehicle, Customer customer, int days) {
        if (vehicle == null || customer == null) {
            throw new IllegalArgumentException("Vehicle and customer are required.");
        }
        if (days <= 0) throw new IllegalArgumentException("Rental days must be positive.");
        this.vehicle = vehicle;
        this.customer = customer;
        this.days = days;
    }

    public double calculateAmount() {
        return vehicle.getDailyRate() * days;
    }

    public void printBill() {
        System.out.printf("Customer: %s%n", customer.getName());
        System.out.printf("Vehicle: %s (%s)%n",
            vehicle.getType(), vehicle.getRegistrationNumber());
        System.out.printf("Days: %d%n", days);
        System.out.printf("Rental amount: Rs. %.2f%n", calculateAmount());
    }
}
