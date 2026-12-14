package com.careflow.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;
import com.careflow.model.DashboardSummary;
import com.careflow.model.Medication;
import com.careflow.model.Patient;
import com.careflow.model.QueueEntry;
import com.careflow.pattern.factory.Report;
import com.careflow.pattern.factory.ReportGenerator;
import com.careflow.repository.Repository;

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
        if (generator == null) {
            throw new IllegalArgumentException("Report generator cannot be null.");
        }
        throw new UnsupportedOperationException("Check method name in ReportGenerator.java and invoke it here.");
    }

    public DashboardSummary getDashboardMetrics(LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        boolean isToday = targetDate.equals(LocalDate.now());

        List<Appointment> allAppointments = appointmentRepo.findAll();
        Set<String> uniquePatientIds = new HashSet<>();
        int appointmentsCount = 0;
        int awaitingCheckIn = 0;
        int activeInDay = 0;
        int completedCount = 0;
        int cancelledCount = 0;

        if (allAppointments != null) {
            for (Appointment appt : allAppointments) {
                if (appt == null || appt.getDateTime() == null) continue;
                if (!targetDate.equals(appt.getDateTime().toLocalDate())) continue;

                appointmentsCount++;
                if (appt.getPatientId() != null) {
                    uniquePatientIds.add(appt.getPatientId());
                }

                AppointmentStatus status = appt.getStatus();
                if (status == AppointmentStatus.BOOKED) {
                    awaitingCheckIn++;
                } else if (status == AppointmentStatus.CHECKED_IN || status == AppointmentStatus.IN_PROGRESS) {
                    activeInDay++;
                } else if (status == AppointmentStatus.COMPLETED) {
                    completedCount++;
                } else if (status == AppointmentStatus.CANCELLED || status == AppointmentStatus.NO_SHOW) {
                    cancelledCount++;
                }
            }
        }

        int waitingQueueCount = activeInDay;
        double avgWaitMinutes = 0.0;
        if (isToday && queueService != null) {
            try {
                List<QueueEntry> activeQueue = queueService.getAllActiveQueueEntries();
                if (activeQueue != null) {
                    waitingQueueCount = activeQueue.size();
                }
            } catch (UnsupportedOperationException ignored) {
            }
            try {
                avgWaitMinutes = queueService.getAverageWaitMinutes();
            } catch (UnsupportedOperationException ignored) {
            }
        }

        double dailyRevenue = 0.0;
        if (billingService != null) {
            try {
                dailyRevenue = billingService.calculateDailyRevenue(targetDate);
            } catch (UnsupportedOperationException ignored) {
            }
        }

        int lowStockCount = 0;
        if (pharmacyService != null) {
            try {
                List<Medication> lowStock = pharmacyService.getLowStockMedications();
                if (lowStock != null) {
                    lowStockCount = lowStock.size();
                }
            } catch (UnsupportedOperationException ignored) {
            }
        }

        return new DashboardSummary(
                uniquePatientIds.size(),
                appointmentsCount,
                awaitingCheckIn,
                waitingQueueCount,
                avgWaitMinutes,
                completedCount,
                cancelledCount,
                dailyRevenue,
                lowStockCount
        );
    }
}