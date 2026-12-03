package com.careflow.pattern.decorator;

import com.careflow.model.InvoiceItem;
import java.util.List;

public abstract class ChargeDecorator implements BillableCharge {
    protected final BillableCharge wrappedCharge;

    protected ChargeDecorator(BillableCharge wrappedCharge) {
        this.wrappedCharge = wrappedCharge;
    }

    @Override
    public String getDescription() {
        return wrappedCharge.getDescription();
    }

    @Override
    public double calculateCost() {
        return wrappedCharge.calculateCost();
    }

    @Override
    public List<InvoiceItem> getLineItems() {
        return wrappedCharge.getLineItems();
    }
}
