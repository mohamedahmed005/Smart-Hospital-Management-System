package com.careflow.pattern.decorator;

import com.careflow.model.InvoiceItem;
import java.util.List;

public class BaseConsultationCharge implements BillableCharge {
    private final String doctorName;
    private final double consultationFee;

    public BaseConsultationCharge(String doctorName, double consultationFee) {
        this.doctorName = doctorName;
        this.consultationFee = consultationFee;
    }

    @Override
    public String getDescription() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public double calculateCost() {
        return consultationFee;
    }

    @Override
    public List<InvoiceItem> getLineItems() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
