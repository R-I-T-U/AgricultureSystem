package org.agro.agriculturesystem.random_forest;

public class CropRequest {
    private double n;
    private double p;
    private double k;
    private double soilPH;
    private int soilType;
    private double organicCarbon;
    private double temperature;
    private double humidity;
    private double rainfall;
    private double windSpeed;
    private double altitude;
    private int season;
    private int irrigationType;
    private int previousCrop;

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public double getN() {
        return n;
    }

    public void setN(double n) {
        this.n = n;
    }

    public double getP() {
        return p;
    }

    public void setP(double p) {
        this.p = p;
    }

    public double getK() {
        return k;
    }

    public void setK(double k) {
        this.k = k;
    }

    public double getSoilPH() {
        return soilPH;
    }

    public void setSoilPH(double soilPH) {
        this.soilPH = soilPH;
    }

    public int getSoilType() {
        return soilType;
    }

    public void setSoilType(int soilType) {
        this.soilType = soilType;
    }

    public double getOrganicCarbon() {
        return organicCarbon;
    }

    public void setOrganicCarbon(double organicCarbon) {
        this.organicCarbon = organicCarbon;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getHumidity() {
        return humidity;
    }

    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }

    public double getRainfall() {
        return rainfall;
    }

    public void setRainfall(double rainfall) {
        this.rainfall = rainfall;
    }

    public double getAltitude() {
        return altitude;
    }

    public void setAltitude(double altitude) {
        this.altitude = altitude;
    }

    public int getSeason() {
        return season;
    }

    public void setSeason(int season) {
        this.season = season;
    }

    public int getIrrigationType() {
        return irrigationType;
    }

    public void setIrrigationType(int irrigationType) {
        this.irrigationType = irrigationType;
    }

    public int getPreviousCrop() {
        return previousCrop;
    }

    public void setPreviousCrop(int previousCrop) {
        this.previousCrop = previousCrop;
    }
}
