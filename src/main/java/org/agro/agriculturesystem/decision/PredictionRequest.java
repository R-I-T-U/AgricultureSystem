package org.agro.agriculturesystem.decision;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PredictionRequest {
    private String Crop;  // Changed to match CSV header
    private String Season;
    private String Region;
    @JsonProperty("Rainfall (mm)")
    private double rainfall;
    @JsonProperty("Temperature (°C)")
    private double temperature;
    private String SoilType;

    // Getters and setters need to match the CSV headers exactly
    public String getCrop() {
        return Crop;
    }

    public void setCrop(String crop) {
        this.Crop = crop;
    }

    public String getSeason() {
        return Season;
    }

    public void setSeason(String season) {
        this.Season = season;
    }

    public String getRegion() {
        return Region;
    }

    public void setRegion(String region) {
        this.Region = region;
    }

    public double getRainfall() {
        return rainfall;
    }

    public void setRainfall(double rainfall) {
        this.rainfall = rainfall;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public String getSoilType() {
        return SoilType;
    }

    public void setSoilType(String soilType) {
        this.SoilType = soilType;
    }
}