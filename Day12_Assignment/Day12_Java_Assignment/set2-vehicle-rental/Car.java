public class Car extends Vehicle implements Insurable {
    public Car(String registrationNumber) {
        super(registrationNumber, VehicleType.CAR);
    }

    @Override
    public double lateFee(int days) {
        return days <= 0 ? 0 : days * 300;
    }

    @Override
    public double calculateInsurance() {
        return 1200;
    }
}
