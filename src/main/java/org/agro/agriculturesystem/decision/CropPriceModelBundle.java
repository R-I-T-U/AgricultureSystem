package org.agro.agriculturesystem.decision;

import java.io.Serializable;

public class CropPriceModelBundle implements Serializable {
    private static final long serialVersionUID = 1L;

    private final CropPriceModel model;
    private final double avgMape;

    public CropPriceModelBundle(CropPriceModel model, double avgMape) {
        this.model = model;
        this.avgMape = avgMape;
    }

    public CropPriceModel getModel() { return model; }
    public double getAvgMape() { return avgMape; }
}