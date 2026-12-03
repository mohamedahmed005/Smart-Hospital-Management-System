package com.careflow.pattern.decorator;

import com.careflow.model.InvoiceItem;
import com.careflow.model.PrescriptionItem;
import java.util.List;

public class MedicationChargeDecorator extends ChargeDecorator {
    private final List<PrescriptionItem> prescriptionItems;

    public MedicationChargeDecorator(BillableCharge wrappedCharge, List<PrescriptionItem> prescriptionItems) {
        super(wrappedCharge);
        this.prescriptionItems = prescriptionItems;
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
