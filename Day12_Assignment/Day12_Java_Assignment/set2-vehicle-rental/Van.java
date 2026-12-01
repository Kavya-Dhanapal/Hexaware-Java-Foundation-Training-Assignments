public class Van extends Vehicle implements Insurable {
    public Van(String registrationNumber) {
        super(registrationNumber, VehicleType.VAN);
    }

    @Override
    public double lateFee(int days) {
        return days <= 0 ? 0 : days * 500;
    }

    @Override
    public double calculateInsurance() {
        return 2000;
    }
}
