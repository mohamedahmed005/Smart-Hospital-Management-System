package com.careflow.service;

import com.careflow.model.ActivityLogEntry;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;
import com.careflow.repository.Repository;
import java.util.List;

public class ActivityLogService implements HospitalEventListener {
    private final Repository<ActivityLogEntry, String> logRepo;

    public ActivityLogService(Repository<ActivityLogEntry, String> logRepo) {
        this.logRepo = logRepo;
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<ActivityLogEntry> getRecentActivities(int limit) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
