package org.agro.agriculturesystem.random_forest;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class RandomForest implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int numTrees;
    private final int maxDepth;
    private final int minSamplesSplit;
    private final int maxFeatures;
    private final List<DecisionTree> trees = new ArrayList<>();
    private final Random random = new Random();

    public RandomForest(int numTrees, int maxDepth, int minSamplesSplit, int maxFeatures) {
        this.numTrees = numTrees;
        this.maxDepth = maxDepth;
        this.minSamplesSplit = minSamplesSplit;
        this.maxFeatures = maxFeatures;
    }

    public void train(List<DataRecord> data) {
        trees.clear();
        System.out.println("[RandomForest] Training " + numTrees + " trees on " + data.size() + " records...");

        for (int i = 0; i < numTrees; i++) {
            // Bootstrap sample: sample data.size() records WITH replacement.
            // Each tree sees a different (overlapping) view of the training set — this is "bagging".
            List<DataRecord> bootstrap = bootstrapSample(data);
            DecisionTree tree = new DecisionTree(maxDepth, minSamplesSplit, maxFeatures, random.nextLong());
            tree.train(bootstrap);
            trees.add(tree);
        }

        System.out.println("[RandomForest] Training complete — " + trees.size() + " trees built");
    }

    private List<DataRecord> bootstrapSample(List<DataRecord> data) {
        List<DataRecord> sample = new ArrayList<>(data.size());
        for (int i = 0; i < data.size(); i++) {
            sample.add(data.get(random.nextInt(data.size())));
        }
        return sample;
    }

    public int predict(double[] features) {
        return predictWithDetails(features).getPredictedClass();
    }

    // Returns not just the winning class, but how many of the trees agreed —
    // that agreement rate is a natural per-prediction confidence score.
    public PredictionResult predictWithDetails(double[] features) {
        Map<Integer, Integer> votes = new HashMap<>();
        for (DecisionTree tree : trees) {
            votes.merge(tree.predict(features), 1, Integer::sum);
        }

        int totalVotes = trees.size();
        int predictedClass = votes.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(-1);
        int winningVotes = votes.getOrDefault(predictedClass, 0);
        double confidence = totalVotes > 0 ? (winningVotes / (double) totalVotes) * 100.0 : 0.0;

        return new PredictionResult(predictedClass, confidence, votes, totalVotes);
    }

    public static class PredictionResult implements Serializable {
        private static final long serialVersionUID = 1L;

        private final int predictedClass;
        private final double confidence;
        private final Map<Integer, Integer> votes;
        private final int totalVotes;

        public PredictionResult(int predictedClass, double confidence, Map<Integer, Integer> votes, int totalVotes) {
            this.predictedClass = predictedClass;
            this.confidence = confidence;
            this.votes = votes;
            this.totalVotes = totalVotes;
        }

        public int getPredictedClass() { return predictedClass; }
        public double getConfidence() { return confidence; }
        public Map<Integer, Integer> getVotes() { return votes; }
        public int getTotalVotes() { return totalVotes; }
    }
}