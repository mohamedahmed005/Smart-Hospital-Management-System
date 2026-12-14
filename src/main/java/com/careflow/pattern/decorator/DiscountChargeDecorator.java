package com.careflow.pattern.decorator;

import java.util.ArrayList;
import java.util.List;

import com.careflow.model.InvoiceItem;

public class DiscountChargeDecorator extends ChargeDecorator {
    private final double discountAmount;
    private final String reason;

    public DiscountChargeDecorator(BillableCharge wrappedCharge, double discountAmount, String reason) {
        super(wrappedCharge);
        if (discountAmount < 0) {
            throw new IllegalArgumentException("Discount amount cannot be negative.");
        }
        this.discountAmount = discountAmount;
        this.reason = (reason == null || reason.isBlank()) ? "Discount" : reason;
    }

    @Override
    public String getDescription() {
        return wrappedCharge.getDescription() + " - " + reason;
    }

    @Override
    public double calculateCost() {
        return Math.max(0.0, wrappedCharge.calculateCost() - discountAmount);
    }

    @Override
    public List<InvoiceItem> getLineItems() {
        List<InvoiceItem> items = new ArrayList<>(wrappedCharge.getLineItems());
        if (discountAmount > 0) {
            items.add(new InvoiceItem(reason, 1, -discountAmount));
        }
        return items;
    }
}