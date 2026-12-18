package com.careflow.model;

import java.io.Serializable;

import com.careflow.exception.ValidationException;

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

    public String getBloodPressure() { return bloodPressure; }

    public int getHeartRate() { return heartRate; }

    public double getTemperature() { return temperature; }

    public int getOxygenSaturation() { return oxygenSaturation; }

    public void validate() {
        if (bloodPressure == null || !bloodPressure.trim().matches("\\d{2,3}/\\d{2,3}(\\s*mmHg)?")) {
            throw new ValidationException("bloodPressure", "Blood pressure must look like 120/80.");
        }
        if (heartRate <= 0 || heartRate > 300) {
            throw new ValidationException("heartRate", "Heart rate must be between 1 and 300 bpm.");
        }
        if (!Double.isFinite(temperature) || temperature < 30 || temperature > 45) {
            throw new ValidationException("temperature", "Temperature must be between 30 and 45 C.");
        }
        if (oxygenSaturation < 0 || oxygenSaturation > 100) {
            throw new ValidationException("oxygenSaturation", "Oxygen saturation must be between 0 and 100.");
        }
    }
}