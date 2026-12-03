package com.careflow.service;

import com.careflow.model.Appointment;
import com.careflow.model.DashboardSummary;
import com.careflow.model.Patient;
import com.careflow.pattern.factory.Report;
import com.careflow.pattern.factory.ReportGenerator;
import com.careflow.repository.Repository;
import java.time.LocalDate;

public class ReportService {
    private final Repository<Appointment, String> appointmentRepo;
    private final Repository<Patient, String> patientRepo;
    private final QueueService queueService;
    private final PharmacyService pharmacyService;
    private final BillingService billingService;
    private final ActivityLogService activityLogService;

    public ReportService(Repository<Appointment, String> appointmentRepo, Repository<Patient, String> patientRepo,
                         QueueService queueService, PharmacyService pharmacyService,
                         BillingService billingService, ActivityLogService activityLogService) {
        this.appointmentRepo = appointmentRepo;
        this.patientRepo = patientRepo;
        this.queueService = queueService;
        this.pharmacyService = pharmacyService;
        this.billingService = billingService;
        this.activityLogService = activityLogService;
    }

    public Report generateReport(ReportGenerator generator) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public DashboardSummary getDashboardMetrics(LocalDate date) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
