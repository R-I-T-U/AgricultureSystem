package org.agro.agriculturesystem.random_forest;

public class CropResponse {
    private String recommendedCrop;

    public CropResponse(String recommendedCrop) {
        this.recommendedCrop = recommendedCrop;
    }

    public String getRecommendedCrop() {
        return recommendedCrop;
    }
}
