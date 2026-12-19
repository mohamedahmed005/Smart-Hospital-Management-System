package com.careflow.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.careflow.model.Appointment;
import com.careflow.model.QueueEntry;
import com.careflow.model.QueuePriority;
import com.careflow.model.QueueStatus;
import com.careflow.pattern.observer.EventType;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.pattern.strategy.FifoQueueStrategy;
import com.careflow.pattern.strategy.QueueOrderingStrategy;
import com.careflow.repository.Repository;

public class QueueService {
    private final Repository<QueueEntry, String> queueRepo;
    private QueueOrderingStrategy orderingStrategy;
    private final HospitalEventPublisher eventPublisher;
    private int tokenCounter;

    public QueueService(Repository<QueueEntry, String> queueRepo, QueueOrderingStrategy orderingStrategy,
                        HospitalEventPublisher eventPublisher) {
        this.queueRepo = queueRepo;
        this.orderingStrategy = orderingStrategy != null ? orderingStrategy : new FifoQueueStrategy();
        this.eventPublisher = eventPublisher;
        this.tokenCounter = initializeTokenCounter();
    }

    private int initializeTokenCounter() {
        int max = 0;
        if (queueRepo != null) {
            for (QueueEntry entry : queueRepo.findAll()) {
                if (entry != null && entry.getTokenNumber() != null) {
                    String digits = entry.getTokenNumber().replaceAll("\\D+", "");
                    if (!digits.isEmpty()) {
                        try {
                            max = Math.max(max, Integer.parseInt(digits));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        }
        return max;
    }

    public QueueEntry enqueuePatient(Appointment appointment, QueuePriority priority) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment must not be null.");
        }
        for (QueueEntry existing : getAllActiveQueueEntries()) {
            if (appointment.getAppointmentId().equals(existing.getAppointmentId())) {
                throw new IllegalStateException("Appointment is already in the active queue: "
                        + appointment.getAppointmentId());
            }
        }

        QueuePriority effectivePriority = priority != null ? priority : QueuePriority.NORMAL;
        String token = generateToken();
        QueueEntry entry = new QueueEntry(
                token,
                appointment.getAppointmentId(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                effectivePriority
        );
        queueRepo.save(entry);
        publish(EventType.QUEUE_UPDATED, "Enqueued patient " + entry.getPatientId() + " with token " + token, entry);
        return entry;
    }

    public Optional<QueueEntry> callNextPatient(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("Doctor ID must not be empty.");
        }
        List<QueueEntry> waiting = new ArrayList<>();
        for (QueueEntry entry : queueRepo.findAll()) {
            if (entry != null
                    && doctorId.equals(entry.getDoctorId())
                    && entry.getStatus() == QueueStatus.WAITING) {
                waiting.add(entry);
            }
        }

        Optional<QueueEntry> nextOpt = orderingStrategy.selectNext(waiting);
        if (nextOpt.isEmpty()) {
            return Optional.empty();
        }

        QueueEntry next = nextOpt.get();
        next.markCalled();
        queueRepo.save(next);
        publish(EventType.QUEUE_UPDATED, "Called token " + next.getTokenNumber() + " for doctor " + doctorId, next);
        return Optional.of(next);
    }

    public void handleNoResponse(String tokenNumber, boolean markNoShow) {
        if (tokenNumber == null || tokenNumber.isBlank()) {
            throw new IllegalArgumentException("Token number must not be empty.");
        }
        QueueEntry entry = queueRepo.findById(tokenNumber)
                .orElseThrow(() -> new IllegalArgumentException("Queue entry not found: " + tokenNumber));

        entry.markNoResponse();
        queueRepo.save(entry);
        publish(EventType.QUEUE_UPDATED,
                "No response for token " + tokenNumber + (markNoShow ? " (marked no-show)" : ""), entry);
    }

    public void removeFromQueue(String appointmentId) {
        if (appointmentId == null || appointmentId.isBlank()) {
            return;
        }
        for (QueueEntry entry : queueRepo.findAll()) {
            if (entry != null && appointmentId.equals(entry.getAppointmentId())) {
                queueRepo.deleteById(entry.getTokenNumber());
                publish(EventType.QUEUE_UPDATED, "Removed appointment " + appointmentId + " from queue", entry);
            }
        }
    }

    public List<QueueEntry> getLiveQueue(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            return new ArrayList<>();
        }
        List<QueueEntry> active = new ArrayList<>();
        for (QueueEntry entry : queueRepo.findAll()) {
            if (isActive(entry) && doctorId.equals(entry.getDoctorId())) {
                active.add(entry);
            }
        }
        return orderingStrategy.sortQueue(active);
    }

    public List<QueueEntry> getAllActiveQueueEntries() {
        LocalDate today = LocalDate.now();
        List<QueueEntry> active = new ArrayList<>();
        for (QueueEntry entry : queueRepo.findAll()) {
            if (entry != null
                    && (entry.getStatus() == QueueStatus.WAITING || entry.getStatus() == QueueStatus.CALLED)
                    && entry.getCheckInTime() != null
                    && entry.getCheckInTime().toLocalDate().equals(today)) {
                active.add(entry);
            }
        }
        return orderingStrategy.sortQueue(active);
    }

    public double getAverageWaitMinutes() {
        List<QueueEntry> active = getAllActiveQueueEntries();
        if (active.isEmpty()) {
            return 0.0;
        }
        long total = 0;
        for (QueueEntry entry : active) {
            total += entry.getWaitTimeMinutes();
        }
        return (double) total / active.size();
    }

    public void setOrderingStrategy(QueueOrderingStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Queue ordering strategy must not be null.");
        }
        this.orderingStrategy = strategy;
        publish(EventType.QUEUE_UPDATED, "Queue policy changed to " + strategy.getPolicyName(), strategy);
    }

    private String generateToken() {
        tokenCounter++;
        return String.format("Q-%03d", tokenCounter);
    }

    private static boolean isActive(QueueEntry entry) {
        if (entry == null || entry.getStatus() == null) {
            return false;
        }
        QueueStatus s = entry.getStatus();
        return s == QueueStatus.WAITING || s == QueueStatus.CALLED || s == QueueStatus.IN_CONSULTATION;
    }

    private void publish(EventType type, String message, Object payload) {
    if (eventPublisher != null) {
        eventPublisher.notifyListeners(new HospitalEvent(type, message, payload));
    }
}
}