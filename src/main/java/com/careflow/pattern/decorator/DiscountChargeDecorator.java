package com.careflow.pattern.decorator;

import com.careflow.model.InvoiceItem;
import java.util.List;

public class DiscountChargeDecorator extends ChargeDecorator {
    private final double discountAmount;
    private final String reason;

    public DiscountChargeDecorator(BillableCharge wrappedCharge, double discountAmount, String reason) {
        super(wrappedCharge);
        this.discountAmount = discountAmount;
        this.reason = reason;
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
