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

    public String getBloodPressure() {
        return bloodPressure;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getOxygenSaturation() {
        return oxygenSaturation;
    }

    public void validate() {
        if (bloodPressure == null || !bloodPressure.trim().matches("\\d{2,3}/\\d{2,3}")) {
            throw new IllegalArgumentException("Blood pressure must be in format systolic/diastolic (e.g., 120/80).");
        }
        String[] parts = bloodPressure.trim().split("/");
        int systolic = Integer.parseInt(parts[0]);
        int diastolic = Integer.parseInt(parts[1]);
        if (systolic < 50 || systolic > 260 || diastolic < 30 || diastolic > 180 || systolic <= diastolic) {
            throw new IllegalArgumentException("Blood pressure values are out of realistic clinical range.");
        }
        if (heartRate < 30 || heartRate > 250) {
            throw new IllegalArgumentException("Heart rate must be between 30 and 250 bpm.");
        }
        if (temperature < 30.0 || temperature > 45.0) {
            throw new IllegalArgumentException("Body temperature must be between 30.0 and 45.0 °C.");
        }
        if (oxygenSaturation < 50 || oxygenSaturation > 100) {
            throw new IllegalArgumentException("Oxygen saturation (SpO2) must be between 50% and 100%.");
        }
    }
}