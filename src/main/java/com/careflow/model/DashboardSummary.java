package com.careflow.model;

public class DashboardSummary {
    private int patientsToday;
    private int appointmentsToday;
    private int awaitingCheckIn;
    private int waitingQueueCount;
    private double avgWaitMinutes;
    private int completedConsultations;
    private int cancelledCount;
    private double revenueToday;
    private int lowStockCount;

    public DashboardSummary(int patientsToday, int appointmentsToday, int awaitingCheckIn, int waitingQueueCount,
                            double avgWaitMinutes, int completedConsultations, int cancelledCount,
                            double revenueToday, int lowStockCount) {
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

    public boolean hasLowStockAlert() {
        return lowStockCount > 0;
    }
}
