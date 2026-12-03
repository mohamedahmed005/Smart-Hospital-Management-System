package com.careflow.pattern.factory;

import com.careflow.model.Appointment;
import com.careflow.model.QueueEntry;
import com.careflow.repository.Repository;
import java.time.LocalDate;

public class DailyOperationsReportGenerator extends ReportGenerator {
    private final Repository<Appointment, String> appointmentRepo;
    private final Repository<QueueEntry, String> queueRepo;
    private final LocalDate targetDate;

    public DailyOperationsReportGenerator(Repository<Appointment, String> appointmentRepo,
                                          Repository<QueueEntry, String> queueRepo,
                                          LocalDate targetDate) {
        this.appointmentRepo = appointmentRepo;
        this.queueRepo = queueRepo;
        this.targetDate = targetDate;
    }

    @Override
    protected Report createReport() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
