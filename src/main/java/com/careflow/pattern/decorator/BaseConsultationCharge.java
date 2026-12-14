package com.careflow.pattern.decorator;

import java.util.ArrayList;
import java.util.List;

import com.careflow.model.InvoiceItem;

public class BaseConsultationCharge implements BillableCharge {
    private final String doctorName;
    private final double consultationFee;

    public BaseConsultationCharge(String doctorName, double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative.");
        }
        this.doctorName = (doctorName == null || doctorName.isBlank()) ? "Doctor" : doctorName;
        this.consultationFee = consultationFee;
    }

    @Override
    public String getDescription() {
        return "Consultation with " + doctorName;
    }

    @Override
    public double calculateCost() {
        return consultationFee;
    }

    @Override
    public List<InvoiceItem> getLineItems() {
        List<InvoiceItem> items = new ArrayList<>();
        items.add(new InvoiceItem(getDescription(), 1, consultationFee));
        return items;
    }
}