package org.agro.agriculturesystem.random_forest;

import java.util.*;

public class DecisionTree {

    private TreeNode root;

    private final int maxDepth;
    private final int minSamplesSplit;

    public DecisionTree(int maxDepth, int minSamplesSplit) {
        this.maxDepth = maxDepth;
        this.minSamplesSplit = minSamplesSplit;
    }

    public void train(List<CropData> data) {
        root = buildTree(data, 0);
    }

    private TreeNode buildTree(List<CropData> data, int depth) {

        TreeNode node = new TreeNode();

        if (data.isEmpty()) {
            return null;
        }

        if (isPure(data)
                || depth >= maxDepth
                || data.size() < minSamplesSplit) {

            node.label = majorityClass(data);
            return node;
        }

        SplitResult bestSplit = findBestSplit(data);

        if (bestSplit == null) {
            node.label = majorityClass(data);
            return node;
        }

        node.featureIndex = bestSplit.featureIndex;
        node.threshold = bestSplit.threshold;

        node.left = buildTree(bestSplit.left, depth + 1);
        node.right = buildTree(bestSplit.right, depth + 1);

        return node;
    }

    private SplitResult findBestSplit(List<CropData> data) {

        int featureCount = data.get(0).getFeatures().length;

        SplitResult best = null;
        double bestGini = Double.MAX_VALUE;

        for (int feature = 0; feature < featureCount; feature++) {

            for (CropData row : data) {

                double threshold =
                        row.getFeatures()[feature];

                List<CropData> left = new ArrayList<>();
                List<CropData> right = new ArrayList<>();

                for (CropData sample : data) {

                    if (sample.getFeatures()[feature] <= threshold)
                        left.add(sample);
                    else
                        right.add(sample);
                }

                if (left.isEmpty() || right.isEmpty())
                    continue;

                double gini = weightedGini(left, right);

                if (gini < bestGini) {

                    bestGini = gini;

                    best = new SplitResult(
                            feature,
                            threshold,
                            left,
                            right,
                            gini
                    );
                }
            }
        }

        return best;
    }

    private double weightedGini(
            List<CropData> left,
            List<CropData> right) {

        int total = left.size() + right.size();

        return (left.size() / (double) total) * gini(left)
                + (right.size() / (double) total) * gini(right);
    }

    private double gini(List<CropData> data) {

        Map<String, Integer> counts = new HashMap<>();

        for (CropData d : data) {
            counts.put(
                    d.getCrop(),
                    counts.getOrDefault(d.getCrop(), 0) + 1
            );
        }

        double impurity = 1.0;

        for (Integer count : counts.values()) {

            double p = count / (double) data.size();

            impurity -= p * p;
        }

        return impurity;
    }

    private boolean isPure(List<CropData> data) {

        String label = data.get(0).getCrop();

        for (CropData d : data) {
            if (!label.equals(d.getCrop()))
                return false;
        }

        return true;
    }

    private String majorityClass(List<CropData> data) {

        Map<String,Integer> counts = new HashMap<>();

        for (CropData d : data) {

            counts.put(
                    d.getCrop(),
                    counts.getOrDefault(d.getCrop(),0)+1
            );
        }

        return Collections.max(
                counts.entrySet(),
                Map.Entry.comparingByValue()
        ).getKey();
    }

    public String predict(double[] features) {

        TreeNode current = root;

        while (!current.isLeaf()) {

            if (features[current.featureIndex]
                    <= current.threshold)
                current = current.left;
            else
                current = current.right;
        }

        return current.label;
    }
}