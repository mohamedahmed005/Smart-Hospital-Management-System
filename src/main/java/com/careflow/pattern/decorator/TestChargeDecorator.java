package com.careflow.pattern.decorator;

import com.careflow.model.InvoiceItem;
import com.careflow.model.TestRequest;
import java.util.List;

public class TestChargeDecorator extends ChargeDecorator {
    private final List<TestRequest> testRequests;

    public TestChargeDecorator(BillableCharge wrappedCharge, List<TestRequest> testRequests) {
        super(wrappedCharge);
        this.testRequests = testRequests;
    }

    @Override
    public String getDescription() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public double calculateCost() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public List<InvoiceItem> getLineItems() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
