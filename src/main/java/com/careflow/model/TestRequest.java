package com.careflow.model;

import java.io.Serializable;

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

    public String getTestId() {
        return testId;
    }

    public String getTestName() {
        return testName;
    }

    public double getFee() {
        return fee;
    }

    public String getNotes() {
        return notes;
    }

    public void validate() {
        if (testName == null || testName.isBlank()) {
            throw new IllegalArgumentException("Test name must not be empty.");
        }
        if (fee < 0) {
            throw new IllegalArgumentException("Test fee cannot be negative.");
        }
    }
}