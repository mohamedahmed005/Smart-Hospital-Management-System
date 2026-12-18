
package com.careflow.model;

public class DashboardSummary {
    private final int patientsToday;
    private final int appointmentsToday;
    private final int awaitingCheckIn;
    private final int waitingQueueCount;
    private final double avgWaitMinutes;
    private final int completedConsultations;
    private final int cancelledCount;
    private final double revenueToday;
    private final int lowStockCount;

    public DashboardSummary(int patientsToday, int appointmentsToday,
                            int awaitingCheckIn, int waitingQueueCount,
                            double avgWaitMinutes, int completedConsultations,
                            int cancelledCount, double revenueToday,
                            int lowStockCount) {

        this.patientsToday = patientsToday;
        this.appointmentsToday = appointmentsToday;
        this.awaitingCheckIn = awaitingCheckIn;
        this.waitingQueueCount = waitingQueueCount;
        this.avgWaitMinutes = avgWaitMinutes;
        this.completedConsultations = completedConsultations;
        this.cancelledCount = cancelledCount;
        this.revenueToday = revenueToday;
        this.lowStockCount = lowStockCount;
    }

    public int getPatientsToday() {
        return patientsToday;
    }

    public int getAppointmentsToday() {
        return appointmentsToday;
    }

    public int getAwaitingCheckIn() {
        return awaitingCheckIn;
    }

    public int getWaitingQueueCount() {
        return waitingQueueCount;
    }

    public double getAvgWaitMinutes() {
        return avgWaitMinutes;
    }

    public int getCompletedConsultations() {
        return completedConsultations;
    }

    public int getCancelledCount() {
        return cancelledCount;
    }

    public double getRevenueToday() {
        return revenueToday;
    }

    public int getLowStockCount() {
        return lowStockCount;
    }

    public boolean hasLowStockAlert() {
        return lowStockCount > 0;
    }
}
