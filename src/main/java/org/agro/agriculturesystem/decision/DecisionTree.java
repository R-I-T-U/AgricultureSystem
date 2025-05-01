package org.agro.agriculturesystem.decision;

import java.util.*;

public class DecisionTree {
    private Node root;
    private final int MAX_DEPTH = 5;
    private final int MIN_SAMPLES_SPLIT = 2;

    public void buildTree(List<Map<String, Object>> data) {
        List<String> features = new ArrayList<>(data.get(0).keySet());
        features.remove("price"); // Remove the target variable

        root = buildTreeRecursive(data, features, 0);
    }

    private Node buildTreeRecursive(List<Map<String, Object>> data, List<String> features, int depth) {
        // Base case: if max depth is reached or not enough samples to split
        if (depth >= MAX_DEPTH || data.size() < MIN_SAMPLES_SPLIT || features.isEmpty()) {
            return createLeafNode(data);
        }

        // Find the best feature and split point
        Map.Entry<String, Object> bestSplit = findBestSplit(data, features);

        if (bestSplit == null) {
            return createLeafNode(data);
        }

        String bestFeature = bestSplit.getKey();
        Object splitValue = bestSplit.getValue();

        // Create a decision node
        Node node = new Node();
        node.setFeature(bestFeature);
        node.setSplitValue(splitValue);

        // Split the data
        Map<String, List<Map<String, Object>>> splitData = splitData(data, bestFeature, splitValue);

        // Create child nodes recursively
        List<String> remainingFeatures = new ArrayList<>(features);
        if (isNumeric(splitValue)) {
            // For numeric features, we can reuse the feature for further splits
            node.setLeft(buildTreeRecursive(splitData.get("left"), remainingFeatures, depth + 1));
            node.setRight(buildTreeRecursive(splitData.get("right"), remainingFeatures, depth + 1));
        } else {
            // For categorical features, remove the feature from consideration
            remainingFeatures.remove(bestFeature);
            node.setLeft(buildTreeRecursive(splitData.get("left"), remainingFeatures, depth + 1));
            node.setRight(buildTreeRecursive(splitData.get("right"), remainingFeatures, depth + 1));
        }

        return node;
    }

    private Map.Entry<String, Object> findBestSplit(List<Map<String, Object>> data, List<String> features) {
        double bestGain = -1;
        Map.Entry<String, Object> bestSplit = null;

        for (String feature : features) {
            // Get unique values for the feature
            Set<Object> uniqueValues = new HashSet<>();
            for (Map<String, Object> dataPoint : data) {
                uniqueValues.add(dataPoint.get(feature));
            }

            // For numeric features, find the best split point
            if (isNumeric(data.get(0).get(feature))) {
                List<Double> numericValues = new ArrayList<>();
                for (Object value : uniqueValues) {
                    numericValues.add(((Number) value).doubleValue());
                }
                Collections.sort(numericValues);

                // Try different split points
                for (int i = 0; i < numericValues.size() - 1; i++) {
                    double splitValue = (numericValues.get(i) + numericValues.get(i + 1)) / 2;

                    // Calculate information gain
                    double gain = calculateInformationGain(data, feature, splitValue);

                    if (gain > bestGain) {
                        bestGain = gain;
                        bestSplit = new AbstractMap.SimpleEntry<>(feature, splitValue);
                    }
                }
            } else {
                // For categorical features, try each unique value as a split
                for (Object value : uniqueValues) {
                    // Calculate information gain
                    double gain = calculateInformationGain(data, feature, value);

                    if (gain > bestGain) {
                        bestGain = gain;
                        bestSplit = new AbstractMap.SimpleEntry<>(feature, value);
                    }
                }
            }
        }

        return bestSplit;
    }

    private double calculateInformationGain(List<Map<String, Object>> data, String feature, Object splitValue) {
        // Calculate variance before split
        double varianceBefore = calculateVariance(data);

        // Split the data
        Map<String, List<Map<String, Object>>> splitData = splitData(data, feature, splitValue);

        // Calculate weighted variance after split
        double varianceAfter = 0;
        for (List<Map<String, Object>> subset : splitData.values()) {
            double weight = (double) subset.size() / data.size();
            varianceAfter += weight * calculateVariance(subset);
        }

        // Information gain is the reduction in variance
        return varianceBefore - varianceAfter;
    }

    private double calculateVariance(List<Map<String, Object>> data) {
        if (data.isEmpty()) {
            return 0;
        }

        // Calculate mean
        double sum = 0;
        for (Map<String, Object> dataPoint : data) {
            sum += ((Number) dataPoint.get("price")).doubleValue();
        }
        double mean = sum / data.size();

        // Calculate variance
        double variance = 0;
        for (Map<String, Object> dataPoint : data) {
            double diff = ((Number) dataPoint.get("price")).doubleValue() - mean;
            variance += diff * diff;
        }

        return variance / data.size();
    }

    private Map<String, List<Map<String, Object>>> splitData(List<Map<String, Object>> data, String feature, Object splitValue) {
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        result.put("left", new ArrayList<>());
        result.put("right", new ArrayList<>());

        for (Map<String, Object> dataPoint : data) {
            if (isNumeric(splitValue)) {
                double value = ((Number) dataPoint.get(feature)).doubleValue();
                double threshold = ((Number) splitValue).doubleValue();

                if (value <= threshold) {
                    result.get("left").add(dataPoint);
                } else {
                    result.get("right").add(dataPoint);
                }
            } else {
                if (dataPoint.get(feature).equals(splitValue)) {
                    result.get("left").add(dataPoint);
                } else {
                    result.get("right").add(dataPoint);
                }
            }
        }

        return result;
    }

    private Node createLeafNode(List<Map<String, Object>> data) {
        Node leaf = new Node();
        leaf.setLeaf(true);

        // Calculate the average price for the leaf node
        double sum = 0;
        for (Map<String, Object> dataPoint : data) {
            sum += ((Number) dataPoint.get("price")).doubleValue();
        }

        leaf.setPredictedValue(data.isEmpty() ? 0 : sum / data.size());
        return leaf;
    }

    public double predict(Map<String, Object> input) {
        return predictRecursive(input, root);
    }

    private double predictRecursive(Map<String, Object> input, Node node) {
        if (node.isLeaf()) {
            return node.getPredictedValue();
        }

        String feature = node.getFeature();
        Object splitValue = node.getSplitValue();

        if (isNumeric(splitValue)) {
            double value = ((Number) input.get(feature)).doubleValue();
            double threshold = ((Number) splitValue).doubleValue();

            if (value <= threshold) {
                return predictRecursive(input, node.getLeft());
            } else {
                return predictRecursive(input, node.getRight());
            }
        } else {
            if (input.get(feature).equals(splitValue)) {
                return predictRecursive(input, node.getLeft());
            } else {
                return predictRecursive(input, node.getRight());
            }
        }
    }

    private boolean isNumeric(Object obj) {
        return obj instanceof Number;
    }
}