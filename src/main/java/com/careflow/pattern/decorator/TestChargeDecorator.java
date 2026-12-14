package com.careflow.pattern.decorator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.careflow.model.InvoiceItem;
import com.careflow.model.TestRequest;

public class TestChargeDecorator extends ChargeDecorator {
    private final List<TestRequest> testRequests;

    public TestChargeDecorator(BillableCharge wrappedCharge, List<TestRequest> testRequests) {
        super(wrappedCharge);
        this.testRequests = testRequests != null ? testRequests : Collections.emptyList();
    }

    @Override
    public String getDescription() {
        if (testRequests.isEmpty()) {
            return wrappedCharge.getDescription();
        }
        return wrappedCharge.getDescription() + " + Diagnostic Tests (" + testRequests.size() + ")";
    }

    @Override
    public double calculateCost() {
        double total = wrappedCharge.calculateCost();
        for (TestRequest test : testRequests) {
            if (test != null) {
                total += test.getFee();
            }
        }
        return total;
    }

    @Override
    public List<InvoiceItem> getLineItems() {
        List<InvoiceItem> items = new ArrayList<>(wrappedCharge.getLineItems());
        for (TestRequest test : testRequests) {
            if (test != null) {
                items.add(new InvoiceItem("Test: " + test.getTestName(), 1, test.getFee()));
            }
        }
        return items;
    }
}