# Test Cases – Utility Billing Calculator

The assignment asks for boundary tests at 100, 101, 200, 201, 400, and 401 units.

The values below use the sample tariff in `README.md`, with **Domestic**, no late surcharge, and no online rebate.

| Test | Units | Expected energy charge (₹) | Fixed charge (₹) | Expected bill (₹) |
|---:|---:|---:|---:|---:|
| 1 | 100 | 150.00 | 50.00 | 200.00 |
| 2 | 101 | 152.50 | 50.00 | 202.50 |
| 3 | 200 | 400.00 | 50.00 | 450.00 |
| 4 | 201 | 404.00 | 50.00 | 454.00 |
| 5 | 400 | 1,200.00 | 50.00 | 1,250.00 |
| 6 | 401 | 1,206.00 | 50.00 | 1,256.00 |

## Other useful tests

| Input | Expected result |
|---|---|
| 0 units | Energy charge is ₹0; domestic bill before adjustments is ₹50 |
| -5 units | Program calculation method rejects negative units |
| Unknown category | Program asks again for a valid category |
| Late = yes | Adds 5% of the base amount |
| Online = yes | Subtracts 2% of the base amount |
| Late = yes and online = yes | Applies both adjustments to the base amount |
| Meter reading = 0 | Ends the do-while reading loop |

## How to verify

Run the program and enter the same category and payment choices for each test. For a quick check of all six boundary values, use the do-while section and enter:

```text
100
101
200
201
400
401
0
```

Compare the displayed estimated bills with the table above.
