package com.careflow.pattern.decorator;

import com.careflow.model.InvoiceItem;
import java.util.List;

public interface BillableCharge {
    String getDescription();
    double calculateCost();
    List<InvoiceItem> getLineItems();
}
