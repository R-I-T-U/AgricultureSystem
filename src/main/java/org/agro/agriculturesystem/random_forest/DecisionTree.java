package org.agro.agriculturesystem.random_forest;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

public class DecisionTree implements Serializable {

    private static final long serialVersionUID = 1L;

    private static class Node implements Serializable {
        private static final long serialVersionUID = 1L;

        boolean isLeaf;
        int predictedClass;
        int featureIndex;
        double threshold;
        Node left;
        Node right;
    }

    private static class Split {
        int featureIndex;
        double threshold;
        double gain;
        List<DataRecord> leftData;
        List<DataRecord> rightData;
    }

    private final int maxDepth;
    private final int minSamplesSplit;
    private final int maxFeatures; // # features considered at each split — the "random" in random forest
    private final Random random;
    private Node root;

    public DecisionTree(int maxDepth, int minSamplesSplit, int maxFeatures, long seed) {
        this.maxDepth = maxDepth;
        this.minSamplesSplit = minSamplesSplit;
        this.maxFeatures = maxFeatures;
        this.random = new Random(seed);
    }

    public void train(List<DataRecord> data) {
        root = buildTree(data, 0);
    }

    public int predict(double[] features) {
        return predict(root, features);
    }

    private int predict(Node node, double[] features) {
        if (node.isLeaf) return node.predictedClass;
        return features[node.featureIndex] <= node.threshold
                ? predict(node.left, features)
                : predict(node.right, features);
    }

    private Node buildTree(List<DataRecord> data, int depth) {
        Node node = new Node();

        if (data.isEmpty()) {
            node.isLeaf = true;
            node.predictedClass = 0;
            return node;
        }

        if (isPure(data) || depth >= maxDepth || data.size() < minSamplesSplit) {
            node.isLeaf = true;
            node.predictedClass = majorityClass(data);
            return node;
        }

        Split best = findBestSplit(data);

        if (best == null || best.gain <= 0) {
            node.isLeaf = true;
            node.predictedClass = majorityClass(data);
            return node;
        }

        node.isLeaf = false;
        node.featureIndex = best.featureIndex;
        node.threshold = best.threshold;
        node.left = buildTree(best.leftData, depth + 1);
        node.right = buildTree(best.rightData, depth + 1);
        return node;
    }

    private boolean isPure(List<DataRecord> data) {
        int firstLabel = data.get(0).getLabel();
        for (DataRecord r : data) {
            if (r.getLabel() != firstLabel) return false;
        }
        return true;
    }

    private int majorityClass(List<DataRecord> data) {
        Map<Integer, Integer> counts = new HashMap<>();
        for (DataRecord r : data) {
            counts.merge(r.getLabel(), 1, Integer::sum);
        }
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(0);
    }

    private Split findBestSplit(List<DataRecord> data) {
        int numFeatures = data.get(0).getFeatures().length;
        double parentImpurity = giniImpurity(data);

        // Only consider a random subset of features at this node, not all of them —
        // this decorrelates the trees in the forest so they don't all learn the same splits.
        List<Integer> featureIndices = new ArrayList<>();
        for (int i = 0; i < numFeatures; i++) featureIndices.add(i);
        Collections.shuffle(featureIndices, random);
        int k = Math.min(maxFeatures, numFeatures);
        List<Integer> candidateFeatures = featureIndices.subList(0, k);

        Split best = null;

        for (int featureIndex : candidateFeatures) {
            Set<Double> thresholds = new TreeSet<>();
            for (DataRecord r : data) thresholds.add(r.getFeatures()[featureIndex]);

            for (double threshold : thresholds) {
                List<DataRecord> left = new ArrayList<>();
                List<DataRecord> right = new ArrayList<>();
                for (DataRecord r : data) {
                    if (r.getFeatures()[featureIndex] <= threshold) left.add(r);
                    else right.add(r);
                }

                if (left.isEmpty() || right.isEmpty()) continue;

                double weightedImpurity =
                        (left.size() / (double) data.size()) * giniImpurity(left) +
                                (right.size() / (double) data.size()) * giniImpurity(right);

                double gain = parentImpurity - weightedImpurity;

                if (best == null || gain > best.gain) {
                    best = new Split();
                    best.featureIndex = featureIndex;
                    best.threshold = threshold;
                    best.gain = gain;
                    best.leftData = left;
                    best.rightData = right;
                }
            }
        }

        return best;
    }

    private double giniImpurity(List<DataRecord> data) {
        Map<Integer, Integer> counts = new HashMap<>();
        for (DataRecord r : data) counts.merge(r.getLabel(), 1, Integer::sum);

        double impurity = 1.0;
        int total = data.size();
        for (int count : counts.values()) {
            double p = count / (double) total;
            impurity -= p * p;
        }
        return impurity;
    }
}