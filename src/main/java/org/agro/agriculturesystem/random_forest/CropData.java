package org.agro.agriculturesystem.random_forest;

public class CropData {

    private double[] features;
    private String crop;

    public CropData(double[] features, String crop) {
        this.features = features;
        this.crop = crop;
    }

    public double[] getFeatures() {
        return features;
    }

    public String getCrop() {
        return crop;
    }
}