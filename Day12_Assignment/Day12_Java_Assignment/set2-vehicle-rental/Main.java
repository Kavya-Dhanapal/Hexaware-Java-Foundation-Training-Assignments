public class Main {
    public static void main(String[] args) {
        System.out.println("=== SET 2: VEHICLE RENTAL SYSTEM ===");

        Customer customer = new Customer("Anita");
        Vehicle car = new Car("TN 01 AB 1234");
        Rental rental = new Rental(car, customer, 3);

        System.out.println("\nRental bill:");
        BillingService billingService = new BillingService();
        billingService.printRentalBill(rental);

        RentalService rentalService = new RentalService();
        System.out.printf("Late fee for 2 days: Rs. %.2f%n",
            rentalService.getLateFee(car, 2));

        Vehicle bike = new Bike("TN 02 CD 5678");
        Vehicle van = new Van("TN 03 EF 9012");
        System.out.printf("\nBike daily rate: Rs. %.2f%n", bike.getDailyRate());
        System.out.printf("Van daily rate: Rs. %.2f%n", van.getDailyRate());

        System.out.println("\nInsurance:");
        Car insuredCar = new Car("TN 01 XY 1111");
        Van insuredVan = new Van("TN 03 ZZ 2222");
        System.out.printf("Car insurance: Rs. %.2f%n", insuredCar.calculateInsurance());
        System.out.printf("Van insurance: Rs. %.2f%n", insuredVan.calculateInsurance());

        System.out.println("\nAbstract class vs interface:");
        System.out.println("Vehicle is an abstract class because all vehicles share");
        System.out.println("registration, type, daily rate and late-fee behaviour.");
        System.out.println("Insurable is an interface because only some vehicles need");
        System.out.println("to promise an insurance calculation.");
        System.out.println("\nComposition vs inheritance:");
        System.out.println("Rental HAS-A Vehicle and HAS-A Customer. A rental is not a");
        System.out.println("kind of vehicle or customer, so composition is the right choice.");
        System.out.println("\nRefactoring principle:");
        System.out.println("RentalService handles rental rules and BillingService handles");
        System.out.println("bill display. This follows the Single Responsibility Principle.");
    }
}
