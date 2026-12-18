package com.careflow.model;

import java.io.Serializable;

import com.careflow.exception.ValidationException;

public class TestRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String testId;
    private String testName;
    private double fee;
    private String notes;

    public TestRequest(String testId, String testName, double fee, String notes) {
        this.testId = testId;
        this.testName = testName;
        this.fee = fee;
        this.notes = notes;
    }

    public void validate() {
        if (testId == null || testId.isBlank()) {
            throw new ValidationException("testId", "Test ID cannot be empty.");
        }
        if (testName == null || testName.isBlank()) {
            throw new ValidationException("testName", "Test name cannot be empty.");
        }
        if (!Double.isFinite(fee) || fee < 0) {
            throw new ValidationException("fee", "Test fee cannot be negative.");
        }
    }

    public String getTestId() { return testId; }

    public String getTestName() { return testName; }

    public double getFee() { return fee; }

    public String getNotes() { return notes; }
}