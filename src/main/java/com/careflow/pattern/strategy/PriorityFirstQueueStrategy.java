package com.careflow.pattern.strategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.careflow.model.QueueEntry;
import com.careflow.model.QueuePriority;

public class PriorityFirstQueueStrategy implements QueueOrderingStrategy {
    private static int priorityRank(QueuePriority priority) {
        if (priority == null) {
            return 0;
        }
        return switch (priority) {
            case URGENT -> 3;
            case HIGH -> 2;
            case NORMAL -> 1;
        };
    }

    private static final Comparator<QueueEntry> PRIORITY_COMPARATOR = Comparator
            .comparingInt((QueueEntry e) -> priorityRank(e.getPriority())).reversed()
            .thenComparing(e -> e.getCheckInTime() != null ? e.getCheckInTime() : LocalDateTime.MAX)
            .thenComparing(e -> e.getTokenNumber() != null ? e.getTokenNumber() : "");

    @Override
    public Optional<QueueEntry> selectNext(List<QueueEntry> waitingEntries) {
        List<QueueEntry> sorted = sortQueue(waitingEntries);
        return sorted.isEmpty() ? Optional.empty() : Optional.of(sorted.get(0));
    }

    @Override
    public List<QueueEntry> sortQueue(List<QueueEntry> waitingEntries) {
        List<QueueEntry> result = new ArrayList<>();
        if (waitingEntries == null) {
            return result;
        }
        for (QueueEntry entry : waitingEntries) {
            if (entry != null) {
                result.add(entry);
            }
        }
        result.sort(PRIORITY_COMPARATOR);
        return result;
    }

    @Override
    public String getPolicyName() {
        return "Priority First";
    }
}