# Set 2 – Class diagram

```text
              <<abstract>> Vehicle
        ---------------------------------
        - registrationNumber : String
        - type : VehicleType
        + lateFee(days) : double
                   ^
          _________|__________
         |         |          |
        Car       Bike       Van
         |                    |
     Insurable             Insurable

Rental ------------------> Vehicle
  |                        (HAS-A)
  |
  +----------------------> Customer
                           (HAS-A)

RentalService: calculates late fees
BillingService: prints rental bills

VehicleType enum: CAR, BIKE, VAN (each has a daily rate)
```

**Composition:** `Rental` contains references to a `Vehicle` and a `Customer`. It uses these objects; it does not inherit from them.

**Abstract class vs interface:** `Vehicle` shares state and common behaviour. `Insurable` only describes a capability that selected vehicle types implement.

**Single Responsibility Principle:** rental calculations and bill display are separated into different service classes instead of placing every responsibility in one large class.
