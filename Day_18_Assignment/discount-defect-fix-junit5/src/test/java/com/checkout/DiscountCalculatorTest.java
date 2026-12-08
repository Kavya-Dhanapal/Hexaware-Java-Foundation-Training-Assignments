package com.checkout;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Day 18 Assignment - Set 3: Defect Reproduction and Fix
 * Covers:
 * 1. Defect reproduction test (coupon + loyalty must NOT double-apply)
 * 2. Verification of the fix across normal cases
 * 3. Boundary tests for the $50.00 discount cap & assertThrows for invalid inputs
 * 4. @BeforeAll / @AfterAll vs @BeforeEach / @AfterEach lifecycle demonstration
 */
class DiscountCalculatorTest {

    // Simulated expensive shared resource (e.g., loading tax/promo lookup tables once per test class)
    private static List<String> expensivePromoCatalog;

    private DiscountCalculator calculator;

    @BeforeAll
    static void initExpensiveResource() {
        System.out.println("[@BeforeAll] Loading expensive promo catalog ONCE before all tests...");
        expensivePromoCatalog = new ArrayList<>(List.of("SAVE10", "VIP15", "WELCOME20"));
    }

    @AfterAll
    static void releaseExpensiveResource() {
        System.out.println("[@AfterAll] Closing expensive promo catalog ONCE after all tests...");
        expensivePromoCatalog.clear();
    }

    @BeforeEach
    void setUp() {
        System.out.println("  [@BeforeEach] Creating fresh DiscountCalculator instance for test");
        calculator = new DiscountCalculator();
    }

    @AfterEach
    void tearDown() {
        calculator = null;
    }

    // --- TASK 1 & 2: Defect Reproduction & Fix ---
    @Test
    @DisplayName("Defect Fix: Coupon (10%) + Loyalty (15%) applies only the higher 15% discount, not 25%")
    void shouldNotApplyDiscountTwiceWhenCouponAndLoyaltyUsedTogether() {
        // Cart = $200.00, Coupon = 10%, Loyalty = 15%
        // Buggy code applied 25% ($50 off -> $150.00).
        // Fixed code applies max(10%, 15%) = 15% ($30 off -> $170.00).
        double payable = calculator.calculatePayable(200.00, 10.0, 15.0);
        assertEquals(170.00, payable, 0.001,
                "Expected single best discount (15% -> $170.00), not stacked 25% ($150.00)");
    }

    @Test
    @DisplayName("Normal Case: Only coupon applied when loyalty is 0%")
    void shouldApplyCouponOnlyWhenNoLoyaltyReward() {
        double payable = calculator.calculatePayable(100.00, 20.0, 0.0);
        assertEquals(80.00, payable, 0.001);
    }

    @Test
    @DisplayName("Normal Case: No discount when both coupon and loyalty are 0%")
    void shouldChargeFullAmountWhenNoDiscounts() {
        double payable = calculator.calculatePayable(120.00, 0.0, 0.0);
        assertEquals(120.00, payable, 0.001);
    }

    // --- TASK 3: Boundary Tests for Discount Cap ($50.00) ---
    @Test
    @DisplayName("Boundary (Just Below Cap): 20% of $249.00 = $49.80 discount (no cap triggered)")
    void shouldNotCapDiscountJustBelowFiftyDollars() {
        double payable = calculator.calculatePayable(249.00, 20.0, 0.0);
        assertEquals(199.20, payable, 0.001);
    }

    @Test
    @DisplayName("Boundary (Exact Cap): 20% of $250.00 = $50.00 exact cap")
    void shouldApplyExactFiftyDollarCapAtBoundary() {
        double payable = calculator.calculatePayable(250.00, 20.0, 0.0);
        assertEquals(200.00, payable, 0.001);
    }

    @Test
    @DisplayName("Boundary (Above Cap): 20% of $400.00 ($80.00) is capped at $50.00 max discount")
    void shouldCapDiscountAtFiftyDollarsWhenCalculatedDiscountExceedsCap() {
        double payable = calculator.calculatePayable(400.00, 20.0, 10.0);
        assertEquals(350.00, payable, 0.001);
    }

    // --- TASK 3: Exception Path Tests with assertThrows ---
    @Test
    @DisplayName("Exception Path: Zero or negative cart total throws IllegalArgumentException")
    void shouldThrowExceptionWhenCartTotalIsZeroOrNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculatePayable(0.0, 10.0, 5.0));

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculatePayable(-50.0, 10.0, 5.0));
    }

    @Test
    @DisplayName("Exception Path: Negative or >100% discount throws IllegalArgumentException")
    void shouldThrowExceptionWhenDiscountPercentageIsOutOfRange() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculatePayable(100.0, -5.0, 10.0));

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculatePayable(100.0, 10.0, 105.0));
    }
}
