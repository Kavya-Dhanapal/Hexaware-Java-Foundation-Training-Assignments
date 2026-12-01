package com.schoolfees;

import java.util.List;

/**
 * Procedural ("before refactoring") example used to show how verbose loops,
 * explicit null checks, and repetitive if-else branches look before Java 8 cleanup.
 */
public class LegacyFeeCalculator {

    public String findStudentNameById(List<StudentFeeRecord> records, String id) {
        if (records == null || id == null) {
            return null;
        }
        for (StudentFeeRecord r : records) {
            if (r != null && id.equals(r.getStudentId())) {
                return r.getName();
            }
        }
        return null; // Caller must remember to check for null!
    }

    public double calculateProceduralFee(StudentFeeRecord r) {
        double fee = r.getBaseFee();
        if (r.isEarlyBird()) {
            fee = fee - (fee * 0.10); // 10% early-bird discount
        }
        if (r.hasSibling()) {
            fee = fee - (fee * 0.05); // 5% sibling discount
        }
        if (r.hasScholarship()) {
            fee = fee - 500.0; // $500 flat scholarship
        }
        if (fee < 0) {
            fee = 0.0;
        }
        return fee;
    }
}
