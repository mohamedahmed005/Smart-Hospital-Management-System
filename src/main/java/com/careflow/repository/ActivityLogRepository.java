package com.careflow.repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.careflow.model.ActivityLogEntry;

public class ActivityLogRepository extends FileRepository<ActivityLogEntry, String> {
    public ActivityLogRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(ActivityLogEntry entity) {
        return entity.getEntryId();
    }

    public List<ActivityLogEntry> findLatest(int limit) {
        if (limit <= 0) {
            return new ArrayList<>();
        }
        List<ActivityLogEntry> all = new ArrayList<>(findAll());
        all.sort(Comparator.comparing(
                ActivityLogEntry::getTimestamp,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return new ArrayList<>(all.subList(0, Math.min(limit, all.size())));
    }
}