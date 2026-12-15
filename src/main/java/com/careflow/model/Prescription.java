
package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Prescription implements Serializable {

    private static final long serialVersionUID = 1L;

    private String prescriptionId;
    private String consultationId;
    private String patientId;
    private String doctorId;
    private List<PrescriptionItem> items;
    private PrescriptionStatus status;
    private LocalDateTime createdAt;
    private String rejectionReason;

    public Prescription(String prescriptionId, String consultationId,
                        String patientId, String doctorId){

        if (prescriptionId == null || prescriptionId.isBlank()
                || consultationId == null || consultationId.isBlank()
                || patientId == null || patientId.isBlank()
                || doctorId == null || doctorId.isBlank())
                {
            throw new IllegalArgumentException("Invalid prescription information");
        }
        this.prescriptionId = prescriptionId;
        this.consultationId = consultationId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.items = new ArrayList<>();
        this.status = PrescriptionStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public String getPrescriptionId(){
        return prescriptionId;
    }

    public void addItem(PrescriptionItem item){
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }

        if (status != PrescriptionStatus.PENDING){
            throw new IllegalStateException("Cannot add items to a non-pending prescription");
        }
       items.add(item);
    }

    //reusability
    public boolean isFullyDispensed(){

    if (items.isEmpty()) {
        return false;
    }

    return !hasPendingItems();
    }

    //added
    private boolean hasDispensedItems(){
    for (PrescriptionItem item : items) {
        if (item.getRemainingQty() < item.getQuantity()) {
            return true;
        }
    }
    return false;
    }

    public boolean hasPendingItems(){
        for (PrescriptionItem item : items){
            if (item.getRemainingQty() > 0){
                return true;
            }
        }
        return false;
    }
public void updateFulfillmentStatus(){

    if (status == PrescriptionStatus.REJECTED) {
        throw new IllegalStateException(
                "Cannot update a rejected prescription."
        );
    }

    if (isFullyDispensed()) {
        status = PrescriptionStatus.DISPENSED;
    }
    else if (hasDispensedItems()) {
        status =PrescriptionStatus.PARTIALLY_DISPENSED;
    }
    else {
        status =PrescriptionStatus.PENDING;
    }
    }

    public void reject(String reason){
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Rejection reason cannot be empty."
            );
        }

        if (status == PrescriptionStatus.DISPENSED
                || status == PrescriptionStatus.REJECTED) {
            throw new IllegalStateException(
                    "Cannot reject this prescription."
            );
        }

        this.rejectionReason =reason;
        this.status =PrescriptionStatus.REJECTED;
    }
}
