package org.agro.agriculturesystem.decision;

public class PredictionResponse {
    private double minPrice;
    private double avgPrice;
    private double maxPrice;
    private String confidenceLabel;
    private double confidenceScore;
    private String message;

    public PredictionResponse() {}

    public PredictionResponse(double minPrice, double avgPrice, double maxPrice,
                              String confidenceLabel, double confidenceScore, String message) {
        this.minPrice = minPrice;
        this.avgPrice = avgPrice;
        this.maxPrice = maxPrice;
        this.confidenceLabel = confidenceLabel;
        this.confidenceScore = confidenceScore;
        this.message = message;
    }

    public static PredictionResponse from(CropPriceModel.PriceRange range, String message) {
        return new PredictionResponse(range.min, range.avg, range.max,
                range.confidenceLabel, range.confidenceScore, message);
    }

    public double getMinPrice() { return minPrice; }
    public void setMinPrice(double minPrice) { this.minPrice = minPrice; }

    public double getAvgPrice() { return avgPrice; }
    public void setAvgPrice(double avgPrice) { this.avgPrice = avgPrice; }

    public double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(double maxPrice) { this.maxPrice = maxPrice; }

    public String getConfidenceLabel() { return confidenceLabel; }
    public void setConfidenceLabel(String confidenceLabel) { this.confidenceLabel = confidenceLabel; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}