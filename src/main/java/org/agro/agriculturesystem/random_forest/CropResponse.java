package org.agro.agriculturesystem.random_forest;

import java.util.List;

public class CropResponse {

    private String recommendedCrop;
    private double confidence;      // % of the forest's trees that voted for this crop
    private double modelAccuracy;   // overall held-out test-set accuracy from training
    private List<CropVote> alternatives; // other candidates the forest considered

    public CropResponse(String recommendedCrop, double confidence, double modelAccuracy, List<CropVote> alternatives) {
        this.recommendedCrop = recommendedCrop;
        this.confidence = confidence;
        this.modelAccuracy = modelAccuracy;
        this.alternatives = alternatives;
    }

    public String getRecommendedCrop() {
        return recommendedCrop;
    }

    public double getConfidence() {
        return confidence;
    }

    public double getModelAccuracy() {
        return modelAccuracy;
    }

    public List<CropVote> getAlternatives() {
        return alternatives;
    }

    public static class CropVote {
        private final String crop;
        private final double votePercentage;

        public CropVote(String crop, double votePercentage) {
            this.crop = crop;
            this.votePercentage = votePercentage;
        }

        public String getCrop() {
            return crop;
        }

        public double getVotePercentage() {
            return votePercentage;
        }
    }
}