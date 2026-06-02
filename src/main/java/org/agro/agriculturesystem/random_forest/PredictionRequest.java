package org.agro.agriculturesystem.random_forest;

import lombok.Data;

@Data
public class PredictionRequest {

    private double n;
    private double p;
    private double k;
    private double soilPH;

    private String soilType;

    private double organicCarbon;
    private double temperature;
    private double humidity;
    private double rainfall;
    private double windSpeed;
    private double altitude;

    private String season;
    private String irrigationType;
    private String previousCrop;
}