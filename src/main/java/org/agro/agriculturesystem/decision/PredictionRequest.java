package org.agro.agriculturesystem.decision;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PredictionRequest {
    @JsonProperty("Crop")
    private String Crop;

    @JsonProperty("Season") // Changed to match CSV header
    private String Season;

    @JsonProperty("Region")
    private String Region;

    @JsonProperty("Date")
    private String Date;

    @JsonProperty("Rainfall")
    private double rainfall;

    @JsonProperty("Temperature")
    private double temperature;

    @JsonProperty("Soil Type")
    private String SoilType;

    @JsonProperty("Transport Cost")
    private double TransportCost;

    @JsonProperty("Demand Indicator")
    private double DemandIndicator;

    public String getCrop() {
        return Crop;
    }

    public void setCrop(String crop) {
        Crop = crop;
    }

    public String getSeason() {
        return Season;
    }

    public void setSeason(String season) {
        Season = season;
    }

    public String getRegion() {
        return Region;
    }

    public void setRegion(String region) {
        Region = region;
    }

    public String getDate() {
        return Date;
    }

    public void setDate(String date) {
        Date = date;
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
        SoilType = soilType;
    }

    public double getTransportCost() {
        return TransportCost;
    }

    public void setTransportCost(double transportCost) {
        TransportCost = transportCost;
    }

    public double getDemandIndicator() {
        return DemandIndicator;
    }

    public void setDemandIndicator(double demandIndicator) {
        DemandIndicator = demandIndicator;
    }
}