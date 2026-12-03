package com.careflow.repository;

import com.careflow.model.QueueEntry;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class QueueRepository extends FileRepository<QueueEntry, String> {
    public QueueRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(QueueEntry entity) {
        return entity.getTokenNumber();
    }

    public List<QueueEntry> findActiveByDoctor(String doctorId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<QueueEntry> findAllActive() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public Optional<QueueEntry> findByToken(String token) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
