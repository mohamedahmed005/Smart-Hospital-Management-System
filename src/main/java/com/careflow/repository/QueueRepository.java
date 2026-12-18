package com.careflow.repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.careflow.model.QueueEntry;
import com.careflow.model.QueueStatus;

public class QueueRepository extends FileRepository<QueueEntry, String> {
    public QueueRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(QueueEntry entity) {
        return entity.getTokenNumber();
    }

    private static boolean isActive(QueueEntry entry) {
        if (entry == null || entry.getStatus() == null) {
            return false;
        }
        QueueStatus s = entry.getStatus();
        return s == QueueStatus.WAITING || s == QueueStatus.CALLED || s == QueueStatus.IN_CONSULTATION;
    }

    public List<QueueEntry> findActiveByDoctor(String doctorId) {
        List<QueueEntry> result = new ArrayList<>();
        if (doctorId == null || doctorId.isBlank()) {
            return result;
        }
        for (QueueEntry entry : findAll()) {
            if (isActive(entry) && doctorId.equals(entry.getDoctorId())) {
                result.add(entry);
            }
        }
        return result;
    }

    public List<QueueEntry> findAllActive() {
        List<QueueEntry> result = new ArrayList<>();
        for (QueueEntry entry : findAll()) {
            if (isActive(entry)) {
                result.add(entry);
            }
        }
        return result;
    }

    public Optional<QueueEntry> findByToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return findById(token);
    }
}