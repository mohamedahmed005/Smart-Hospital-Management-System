package com.careflow.pattern.strategy;

import com.careflow.model.QueueEntry;
import java.util.List;
import java.util.Optional;

public class FifoQueueStrategy implements QueueOrderingStrategy {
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
        return "FIFO Arrival Order";
    }
}
