# Set 3 – Class diagram

```text
                 <<abstract>> Visit
        --------------------------------------
        - visitId : String (final)
        - patient : Patient
        - doctor : Doctor
        - visitType : VisitType
        + calculateBill() : double
        + calculateBill(discount) : double
                      ^
          ____________|________________
         |            |                |
 OutPatientVisit InPatientVisit  EmergencyVisit
 - consultation  - days          - baseFee
   Fee            - dailyCharge   - surcharge

Visit ----------------> Patient  (HAS-A)
Visit ----------------> Doctor   (HAS-A)

VisitType enum: OUTPATIENT, INPATIENT, EMERGENCY
Main: Visit[] and department-wise double[][]
```

**Overriding:** each visit subclass implements `calculateBill()` using its own billing rule.

**Overloading:** `Visit` has `calculateBill()` and `calculateBill(double discountPercent)`. They share a name but accept different parameters.

**Composition instead of incorrect inheritance:** a `Visit` is not a `Patient` and is not a `Doctor`. It has a patient and a doctor, so the classes are connected using HAS-A relationships.
