package com.careflow.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.careflow.model.ActivityLogEntry;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;
import com.careflow.repository.ActivityLogRepository;
import com.careflow.repository.Repository;

public class ActivityLogService implements HospitalEventListener {
    private final Repository<ActivityLogEntry, String> logRepo;

    public ActivityLogService(Repository<ActivityLogEntry, String> logRepo) {
        if (logRepo == null) {
            throw new IllegalArgumentException("Activity log repository cannot be null.");
        }
        this.logRepo = logRepo;
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        if (event == null) {
            return;
        }
        String entryId = "LOG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LocalDateTime timestamp = event.getTimestamp() != null ? event.getTimestamp() : LocalDateTime.now();
        ActivityLogEntry entry = new ActivityLogEntry(
                entryId,
                event.getEventType(),
                event.getMessage(),
                timestamp
        );
        logRepo.save(entry);
    }

    public List<ActivityLogEntry> getRecentActivities(int limit) {
        if (limit <= 0) {
            return new ArrayList<>();
        }
        if (logRepo instanceof ActivityLogRepository activityLogRepo) {
            return activityLogRepo.findLatest(limit);
        }
        List<ActivityLogEntry> all = new ArrayList<>(logRepo.findAll());
        all.sort(Comparator.comparing(
                ActivityLogEntry::getTimestamp,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return new ArrayList<>(all.subList(0, Math.min(limit, all.size())));
    }
}