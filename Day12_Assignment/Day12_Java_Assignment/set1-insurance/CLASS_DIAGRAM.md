# Set 1 – Class diagram

```text
                  <<abstract>>
                     Policy
        --------------------------------
        - policyNumber : String
        - status : PolicyStatus
        + calculatePremium() : double
        + getPolicyType() : String
                       ^
          _____________|____________________________
         |             |             |              |
     MotorPolicy  HealthPolicy  TravelPolicy    HomePolicy
     - vehicle    - age         - travelDays    - homeValue
       Value
     + calculatePremium() in each child class

PolicyStatus enum: DRAFT, ACTIVE, LAPSED, CANCELLED

Main
 ├── Policy[] (holds eight Policy objects)
 ├── double[][] monthlyCollection
 └── double[][] branchCollections (jagged)
```

**Why this is polymorphism:** `Main` stores different policy objects in one `Policy[]` array. Calling `calculatePremium()` runs the version belonging to each actual object.
