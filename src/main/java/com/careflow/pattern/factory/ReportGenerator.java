package com.careflow.pattern.factory;

public abstract class ReportGenerator {
    public Report generateReport() {
        return createReport();
    }

    protected abstract Report createReport();
}
