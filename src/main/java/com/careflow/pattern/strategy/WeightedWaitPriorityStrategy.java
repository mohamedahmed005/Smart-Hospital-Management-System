package com.careflow.pattern.strategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.careflow.model.QueueEntry;
import com.careflow.model.QueuePriority;

public class WeightedWaitPriorityStrategy implements QueueOrderingStrategy {
    private final double urgentWeight;
    private final double highWeight;
    private final double waitMinuteFactor;

    public WeightedWaitPriorityStrategy(double urgentWeight, double highWeight, double waitMinuteFactor) {
        this.urgentWeight = urgentWeight;
        this.highWeight = highWeight;
        this.waitMinuteFactor = waitMinuteFactor;
    }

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
        result.sort(Comparator
                .comparingDouble(this::computePriorityScore).reversed()
                .thenComparing(e -> e.getCheckInTime() != null ? e.getCheckInTime() : LocalDateTime.MAX)
                .thenComparing(e -> e.getTokenNumber() != null ? e.getTokenNumber() : ""));
        return result;
    }

    @Override
    public String getPolicyName() {
        return "Weighted Wait & Priority";
    }

    private double computePriorityScore(QueueEntry entry) {
        double baseWeight = 0.0;
        QueuePriority priority = entry.getPriority();
        if (priority == QueuePriority.URGENT) {
            baseWeight = urgentWeight;
        } else if (priority == QueuePriority.HIGH) {
            baseWeight = highWeight;
        }
        return baseWeight + (entry.getWaitTimeMinutes() * waitMinuteFactor);
    }
}