# Test Strategy Note: Lifecycle, Manual vs Automated & Performance Testing

## 1. `@BeforeAll` / `@AfterAll` vs `@BeforeEach` / `@AfterEach` (Task 4)

* **`@BeforeAll` & `@AfterAll`:** Run **only once** for the entire test class (must be `static` by default in JUnit 5). Best for expensive, slow setup such as loading reference catalogs, starting a test database container, or opening network pools.
* **`@BeforeEach` & `@AfterEach`:** Run **before and after every individual `@Test` method**. Best for creating fresh, lightweight objects (like `new DiscountCalculator()`) so one test never mutates state seen by another test.

## 2. Manual Testing vs Automated Testing (Task 5)

* **Automated Testing (JUnit 5):** Ideal for repeatable logic, regression protection, boundary values (like the `$50.00` discount cap), and exception paths (`assertThrows`). Once written, all 8 tests execute in milliseconds on every commit.
* **Manual Testing:** Best for exploratory testing, checking visual layout/UX on checkout screens, and validating unclear requirements before automating them.

## 3. Where Performance Testing Fits

* Unit tests verify **correctness** for a single call in isolation.
* **Performance testing** (e.g., JMeter, Gatling, or JMH benchmarks) fits **after functional/integration tests pass** in a staging environment—specifically during high-traffic sale events (like Black Friday flash sales) to ensure the checkout pricing service handles thousands of concurrent requests per second without high latency.
