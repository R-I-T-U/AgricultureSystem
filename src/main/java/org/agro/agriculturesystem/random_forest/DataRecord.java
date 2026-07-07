package org.agro.agriculturesystem.random_forest;

public class DataRecord {

    private final double[] features;
    private final int label;

    public DataRecord(double[] features, int label) {
        this.features = features;
        this.label = label;
    }

    public double[] getFeatures() {
        return features;
    }

    public int getLabel() {
        return label;
    }
}