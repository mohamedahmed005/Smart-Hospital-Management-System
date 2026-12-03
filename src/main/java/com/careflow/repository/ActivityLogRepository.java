package com.careflow.repository;

import com.careflow.model.ActivityLogEntry;
import java.nio.file.Path;
import java.util.List;

public class ActivityLogRepository extends FileRepository<ActivityLogEntry, String> {
    public ActivityLogRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(ActivityLogEntry entity) {
        return entity.getEntryId();
    }

    public List<ActivityLogEntry> findLatest(int limit) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
