package com.schoolfees;

/**
 * Simple model representing a student's fee profile.
 */
public class StudentFeeRecord {
    private final String studentId;
    private final String name;
    private final double baseFee;
    private final boolean earlyBird;
    private final boolean hasSibling;
    private final boolean hasScholarship;

    public StudentFeeRecord(String studentId, String name, double baseFee,
                            boolean earlyBird, boolean hasSibling, boolean hasScholarship) {
        this.studentId = studentId;
        this.name = name;
        this.baseFee = baseFee;
        this.earlyBird = earlyBird;
        this.hasSibling = hasSibling;
        this.hasScholarship = hasScholarship;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public double getBaseFee() {
        return baseFee;
    }

    public boolean isEarlyBird() {
        return earlyBird;
    }

    public boolean hasSibling() {
        return hasSibling;
    }

    public boolean hasScholarship() {
        return hasScholarship;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) | Base Fee: %.2f", studentId, name, baseFee);
    }
}
