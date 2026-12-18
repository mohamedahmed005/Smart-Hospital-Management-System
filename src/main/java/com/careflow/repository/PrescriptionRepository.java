
package com.careflow.repository;

import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionStatus;

import java.util.List;

public class PrescriptionRepository extends FileRepository<Prescription, String>{

    @Override
    protected String extractId(Prescription entity){
        return entity.getPrescriptionId();
    }

    public List<Prescription> findByStatus(PrescriptionStatus status){
        return findAll().stream()
                .filter(prescription -> prescription.getStatus() == status)
                .toList();
    }

    public List<Prescription> findByPatientId(String patientId){
        return findAll().stream()
                .filter(prescription ->
                        prescription.getPatientId().equals(patientId))
                .toList();
    }
}
