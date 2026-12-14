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

    public void validate() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
    public String getTestName() {
        return testName;
    }

    public double getFee() {
        return fee;
    }
}
