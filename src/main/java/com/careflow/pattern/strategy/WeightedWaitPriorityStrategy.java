package com.careflow.pattern.strategy;

import com.careflow.model.QueueEntry;
import java.util.List;
import java.util.Optional;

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
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public List<QueueEntry> sortQueue(List<QueueEntry> waitingEntries) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public String getPolicyName() {
        return "Weighted Wait & Priority";
    }

    private double computePriorityScore(QueueEntry entry) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
