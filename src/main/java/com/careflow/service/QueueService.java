package com.careflow.service;

import com.careflow.model.Appointment;
import com.careflow.model.QueueEntry;
import com.careflow.model.QueuePriority;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.pattern.strategy.QueueOrderingStrategy;
import com.careflow.repository.Repository;
import java.util.List;
import java.util.Optional;

public class QueueService {
    private final Repository<QueueEntry, String> queueRepo;
    private QueueOrderingStrategy orderingStrategy;
    private final HospitalEventPublisher eventPublisher;
    private int tokenCounter;

    public QueueService(Repository<QueueEntry, String> queueRepo, QueueOrderingStrategy orderingStrategy,
                        HospitalEventPublisher eventPublisher) {
        this.queueRepo = queueRepo;
        this.orderingStrategy = orderingStrategy;
        this.eventPublisher = eventPublisher;
        this.tokenCounter = 0;
    }

    public QueueEntry enqueuePatient(Appointment appointment, QueuePriority priority) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public Optional<QueueEntry> callNextPatient(String doctorId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void handleNoResponse(String tokenNumber, boolean markNoShow) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void removeFromQueue(String appointmentId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<QueueEntry> getLiveQueue(String doctorId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<QueueEntry> getAllActiveQueueEntries() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public double getAverageWaitMinutes() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void setOrderingStrategy(QueueOrderingStrategy strategy) {
        this.orderingStrategy = strategy;
    }

    private String generateToken() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
