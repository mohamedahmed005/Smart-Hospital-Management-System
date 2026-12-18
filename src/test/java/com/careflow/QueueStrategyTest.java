package com.careflow;

import com.careflow.model.QueueEntry;
import com.careflow.model.QueuePriority;
import com.careflow.pattern.strategy.FifoQueueStrategy;
import com.careflow.pattern.strategy.PriorityFirstQueueStrategy;
import com.careflow.pattern.strategy.QueueOrderingStrategy;
import com.careflow.pattern.strategy.WeightedWaitPriorityStrategy;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;

public class QueueStrategyTest {

    public static void main(String[] args) {
        QueueStrategyTest test = new QueueStrategyTest();
        test.testFifoStrategy();
        test.testPriorityFirstStrategy();
        test.testWeightedWaitPriorityStrategy();
        System.out.println("All QueueStrategyTest cases passed!");
    }

    public void testFifoStrategy() {
        QueueEntry first = entryWithTime("Q-001", QueuePriority.NORMAL, LocalDateTime.now().minusMinutes(30));
        QueueEntry second = entryWithTime("Q-002", QueuePriority.URGENT, LocalDateTime.now().minusMinutes(10));
        QueueEntry third = entryWithTime("Q-003", QueuePriority.HIGH, LocalDateTime.now().minusMinutes(20));

        QueueOrderingStrategy fifo = new FifoQueueStrategy();
        List<QueueEntry> sorted = fifo.sortQueue(List.of(second, third, first));

        assertEquals("Q-001", sorted.get(0).getTokenNumber(), "FIFO 1st");
        assertEquals("Q-003", sorted.get(1).getTokenNumber(), "FIFO 2nd");
        assertEquals("Q-002", sorted.get(2).getTokenNumber(), "FIFO 3rd");
        assertEquals("Q-001", fifo.selectNext(List.of(second, third, first)).orElseThrow().getTokenNumber(), "FIFO next");
    }

    public void testPriorityFirstStrategy() {
        QueueEntry normalOld = entryWithTime("Q-010", QueuePriority.NORMAL, LocalDateTime.now().minusMinutes(45));
        QueueEntry highMid = entryWithTime("Q-011", QueuePriority.HIGH, LocalDateTime.now().minusMinutes(15));
        QueueEntry urgentNew = entryWithTime("Q-012", QueuePriority.URGENT, LocalDateTime.now().minusMinutes(2));

        QueueOrderingStrategy priority = new PriorityFirstQueueStrategy();
        List<QueueEntry> sorted = priority.sortQueue(List.of(normalOld, highMid, urgentNew));

        assertEquals("Q-012", sorted.get(0).getTokenNumber(), "PriorityFirst 1st (URGENT)");
        assertEquals("Q-011", sorted.get(1).getTokenNumber(), "PriorityFirst 2nd (HIGH)");
        assertEquals("Q-010", sorted.get(2).getTokenNumber(), "PriorityFirst 3rd (NORMAL)");
    }

    public void testWeightedWaitPriorityStrategy() {
        QueueEntry normalLongWait = entryWithTime("Q-020", QueuePriority.NORMAL, LocalDateTime.now().minusMinutes(60));
        QueueEntry highShortWait = entryWithTime("Q-021", QueuePriority.HIGH, LocalDateTime.now().minusMinutes(5));
        QueueEntry urgentShortWait = entryWithTime("Q-022", QueuePriority.URGENT, LocalDateTime.now().minusMinutes(2));

        QueueOrderingStrategy weighted = new WeightedWaitPriorityStrategy(50.0, 20.0, 1.0);
        List<QueueEntry> sorted = weighted.sortQueue(List.of(highShortWait, urgentShortWait, normalLongWait));

        assertEquals("Q-020", sorted.get(0).getTokenNumber(), "Weighted 1st (60 min wait > 52 urgent score)");
        assertEquals("Q-022", sorted.get(1).getTokenNumber(), "Weighted 2nd (urgent score 52)");
        assertEquals("Q-021", sorted.get(2).getTokenNumber(), "Weighted 3rd (high score 25)");
    }

    private static QueueEntry entryWithTime(String token, QueuePriority priority, LocalDateTime checkInTime) {
        QueueEntry entry = new QueueEntry(token, "APT-" + token, "P-" + token, "D-101", priority);
        try {
            Field f = QueueEntry.class.getDeclaredField("checkInTime");
            f.setAccessible(true);
            f.set(entry, checkInTime);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        return entry;
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " -> expected: " + expected + ", actual: " + actual);
        }
    }
}