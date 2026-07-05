package org.agro.agriculturesystem.random_forest;

import com.fasterxml.jackson.annotation.JsonProperty;

// Field names/annotations match the payload built in crop-recommend.js.
// Categorical fields arrive as human-readable strings (e.g. "Loamy") —
// FeatureMapper converts them to their trained integer codes in the controller.
public class CropRequest {

    @JsonProperty("N") private double n;
    @JsonProperty("P") private double p;
    @JsonProperty("K") private double k;
    @JsonProperty("Soil_pH") private double soilPH;
    @JsonProperty("Soil_Type") private String soilType;
    @JsonProperty("Organic_Carbon") private double organicCarbon;
    @JsonProperty("Temperature") private double temperature;
    @JsonProperty("Humidity") private double humidity;
    @JsonProperty("Rainfall") private double rainfall;
    @JsonProperty("Wind_Speed") private double windSpeed;
    @JsonProperty("Elevation") private double altitude;
    @JsonProperty("Season") private String season;
    @JsonProperty("Irrigation_Type") private String irrigationType;
    @JsonProperty("Previous_Crop") private String previousCrop;

    public double getN() { return n; }
    public void setN(double n) { this.n = n; }

    public double getP() { return p; }
    public void setP(double p) { this.p = p; }

    public double getK() { return k; }
    public void setK(double k) { this.k = k; }

    public double getSoilPH() { return soilPH; }
    public void setSoilPH(double soilPH) { this.soilPH = soilPH; }

    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }

    public double getOrganicCarbon() { return organicCarbon; }
    public void setOrganicCarbon(double organicCarbon) { this.organicCarbon = organicCarbon; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public double getHumidity() { return humidity; }
    public void setHumidity(double humidity) { this.humidity = humidity; }

    public double getRainfall() { return rainfall; }
    public void setRainfall(double rainfall) { this.rainfall = rainfall; }

    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }

    public double getAltitude() { return altitude; }
    public void setAltitude(double altitude) { this.altitude = altitude; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public String getIrrigationType() { return irrigationType; }
    public void setIrrigationType(String irrigationType) { this.irrigationType = irrigationType; }

    public String getPreviousCrop() { return previousCrop; }
    public void setPreviousCrop(String previousCrop) { this.previousCrop = previousCrop; }
}