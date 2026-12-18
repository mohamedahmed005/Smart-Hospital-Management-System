package com.careflow;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;
import com.careflow.pattern.state.BookedState;
import java.time.LocalDateTime;

public class AppointmentLifecycleTest {

    public static void main(String[] args) {
        AppointmentLifecycleTest test = new AppointmentLifecycleTest();
        test.testHappyPathLifecycle();
        test.testCancelAndNoShowTransitions();
        test.testInvalidTransitionsAndConflicts();
        System.out.println("All AppointmentLifecycleTest cases passed!");
    }

    public void testHappyPathLifecycle() {
        LocalDateTime slot = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        Appointment apt = new Appointment("APT-101", "P-101", "D-101", "DEP-01", slot, 30, new BookedState());

        assertEquals(AppointmentStatus.BOOKED, apt.getStatus(), "Initial status");

        LocalDateTime rescheduled = slot.plusHours(1);
        apt.reschedule(rescheduled);
        assertEquals(rescheduled, apt.getDateTime(), "Rescheduled time");
        assertEquals(AppointmentStatus.BOOKED, apt.getStatus(), "Still booked after reschedule");

        apt.checkIn();
        assertEquals(AppointmentStatus.CHECKED_IN, apt.getStatus(), "Checked in status");

        apt.startConsultation();
        assertEquals(AppointmentStatus.IN_PROGRESS, apt.getStatus(), "In progress status");

        apt.complete();
        assertEquals(AppointmentStatus.COMPLETED, apt.getStatus(), "Completed status");
    }

    public void testCancelAndNoShowTransitions() {
        LocalDateTime slot = LocalDateTime.now().plusDays(2).withHour(11).withMinute(0);

        Appointment cancelled = new Appointment("APT-102", "P-102", "D-101", "DEP-01", slot, 30, new BookedState());
        cancelled.cancel();
        assertEquals(AppointmentStatus.CANCELLED, cancelled.getStatus(), "Cancelled status");
        assertEquals(false, cancelled.conflictsWith(slot, 30), "Cancelled appointment should not conflict");

        Appointment noShow = new Appointment("APT-103", "P-103", "D-101", "DEP-01", slot, 30, new BookedState());
        noShow.markNoShow();
        assertEquals(AppointmentStatus.NO_SHOW, noShow.getStatus(), "No-show status");
        assertEquals(false, noShow.conflictsWith(slot, 30), "No-show appointment should not conflict");
    }

    public void testInvalidTransitionsAndConflicts() {
        LocalDateTime slot = LocalDateTime.now().plusDays(3).withHour(14).withMinute(0);
        Appointment apt = new Appointment("APT-104", "P-104", "D-101", "DEP-01", slot, 30, new BookedState());

        assertThrows(IllegalStateException.class, apt::startConsultation, "Cannot start before check-in");
        assertThrows(IllegalStateException.class, apt::complete, "Cannot complete before start");

        assertEquals(true, apt.conflictsWith(slot.plusMinutes(15), 30), "Overlapping slot conflicts");
        assertEquals(false, apt.conflictsWith(slot.plusMinutes(30), 30), "Adjacent slot does not conflict");

        apt.checkIn();
        assertThrows(IllegalStateException.class, () -> apt.reschedule(slot.plusHours(2)), "Cannot reschedule after check-in");

        apt.startConsultation();
        assertThrows(IllegalStateException.class, apt::cancel, "Cannot cancel in-progress appointment");

        apt.complete();
        assertThrows(IllegalStateException.class, apt::checkIn, "Cannot check in completed appointment");
        assertThrows(IllegalStateException.class, apt::cancel, "Cannot cancel completed appointment");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " -> expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return;
            }
            throw new AssertionError(message + " -> expected " + expectedType.getSimpleName() + " but got " + t);
        }
        throw new AssertionError(message + " -> expected " + expectedType.getSimpleName() + " to be thrown");
    }
}