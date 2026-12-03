package com.careflow.pattern.strategy;

import com.careflow.model.QueueEntry;
import java.util.List;
import java.util.Optional;

public interface QueueOrderingStrategy {
    Optional<QueueEntry> selectNext(List<QueueEntry> waitingEntries);
    List<QueueEntry> sortQueue(List<QueueEntry> waitingEntries);
    String getPolicyName();
}
