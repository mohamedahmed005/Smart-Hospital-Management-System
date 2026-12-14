package com.careflow.pattern.factory;

import java.time.LocalDate;
import java.util.List;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;
import com.careflow.model.QueueEntry;
import com.careflow.repository.Repository;

public class DailyOperationsReportGenerator extends ReportGenerator {
    private final Repository<Appointment, String> appointmentRepo;
    private final Repository<QueueEntry, String> queueRepo;
    private final LocalDate targetDate;

    public DailyOperationsReportGenerator(Repository<Appointment, String> appointmentRepo,
                                          Repository<QueueEntry, String> queueRepo,
                                          LocalDate targetDate) {
        if (appointmentRepo == null) {
            throw new IllegalArgumentException("Appointment repository cannot be null.");
        }
        this.appointmentRepo = appointmentRepo;
        this.queueRepo = queueRepo;
        this.targetDate = targetDate != null ? targetDate : LocalDate.now();
    }

    @Override
    protected Report createReport() {
        int totalVisits = 0;
        int completedCount = 0;
        int cancelledCount = 0;

        List<Appointment> appointments = appointmentRepo.findAll();
        if (appointments != null) {
            for (Appointment appt : appointments) {
                if (appt == null || appt.getDateTime() == null) continue;
                if (!targetDate.equals(appt.getDateTime().toLocalDate())) continue;

                totalVisits++;
                AppointmentStatus status = appt.getStatus();
                if (status == AppointmentStatus.COMPLETED) {
                    completedCount++;
                } else if (status == AppointmentStatus.CANCELLED || status == AppointmentStatus.NO_SHOW) {
                    cancelledCount++;
                }
            }
        }

        double avgWaitMinutes = calculateAverageWaitMinutes();
        return new DailyOperationsReport(totalVisits, completedCount, cancelledCount, avgWaitMinutes);
    }

    private double calculateAverageWaitMinutes() {
        if (queueRepo == null) {
            return 0.0;
        }
        List<QueueEntry> entries = queueRepo.findAll();
        if (entries == null || entries.isEmpty()) {
            return 0.0;
        }

        long totalMinutes = 0;
        int counted = 0;
        for (QueueEntry entry : entries) {
            if (entry == null) continue;
            try {
                totalMinutes += Math.max(0L, entry.getWaitTimeMinutes());
                counted++;
            } catch (UnsupportedOperationException ignored) {
                return 0.0;
            }
        }
        return counted > 0 ? (double) totalMinutes / counted : 0.0;
    }
}