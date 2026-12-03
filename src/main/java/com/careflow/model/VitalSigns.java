package com.careflow.model;

import java.io.Serializable;

public class VitalSigns implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bloodPressure;
    private int heartRate;
    private double temperature;
    private int oxygenSaturation;

    public VitalSigns(String bloodPressure, int heartRate, double temperature, int oxygenSaturation) {
        this.bloodPressure = bloodPressure;
        this.heartRate = heartRate;
        this.temperature = temperature;
        this.oxygenSaturation = oxygenSaturation;
    }

    public void validate() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
