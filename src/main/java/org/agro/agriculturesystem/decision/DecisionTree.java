package org.agro.agriculturesystem.decision;

import java.util.*;

public class DecisionTree {
    private Node root;
    private final int MAX_DEPTH = 5;
    private final int MIN_SAMPLES_SPLIT = 2;
    private final String TARGET = "Average";

    public void buildTree(List<Map<String, Object>> data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Cannot build tree with empty data");
        }

        List<String> features = Arrays.asList("Commodity", "Year", "Month");
        System.out.println("Building tree with features: " + features);
        root = buildTreeRecursive(data, features, 0);
    }

    private Node buildTreeRecursive(List<Map<String, Object>> data, List<String> features, int depth) {
        if (depth >= MAX_DEPTH || data.size() < MIN_SAMPLES_SPLIT || features.isEmpty()) {
            return createLeafNode(data);
        }

        Map.Entry<String, Object> bestSplit = findBestSplit(data, features);
        if (bestSplit == null) {
            return createLeafNode(data);
        }

        Node node = new Node();
        node.setFeature(bestSplit.getKey());
        node.setSplitValue(bestSplit.getValue());

        Map<String, List<Map<String, Object>>> splitData = splitData(data, bestSplit.getKey(), bestSplit.getValue());

        // Check if split actually separates the data
        if (splitData.get("left").isEmpty() || splitData.get("right").isEmpty()) {
            return createLeafNode(data);
        }

        List<String> remainingFeatures = new ArrayList<>(features);
        if (!isNumeric(bestSplit.getValue())) {
            remainingFeatures.remove(bestSplit.getKey());
        }

        node.setLeft(buildTreeRecursive(splitData.get("left"), remainingFeatures, depth + 1));
        node.setRight(buildTreeRecursive(splitData.get("right"), remainingFeatures, depth + 1));

        return node;
    }

    private Map.Entry<String, Object> findBestSplit(List<Map<String, Object>> data, List<String> features) {
        double bestGain = -1;
        Map.Entry<String, Object> bestSplit = null;

        for (String feature : features) {
            Set<Object> uniqueValues = new HashSet<>();
            for (Map<String, Object> point : data) {
                Object value = point.get(feature);
                if (value != null) {
                    uniqueValues.add(value);
                }
            }

            if (uniqueValues.isEmpty()) continue;

            Object firstValue = data.stream()
                    .map(point -> point.get(feature))
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(null);

            if (firstValue == null) continue;

            if (isNumeric(firstValue)) {
                List<Double> numericValues = new ArrayList<>();
                for (Object val : uniqueValues) {
                    if (val instanceof Number) {
                        numericValues.add(((Number) val).doubleValue());
                    }
                }
                Collections.sort(numericValues);

                for (int i = 0; i < numericValues.size() - 1; i++) {
                    double splitValue = (numericValues.get(i) + numericValues.get(i + 1)) / 2;
                    double gain = calculateInformationGain(data, feature, splitValue);
                    if (gain > bestGain) {
                        bestGain = gain;
                        bestSplit = new AbstractMap.SimpleEntry<>(feature, splitValue);
                    }
                }
            } else {
                for (Object value : uniqueValues) {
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
        double varianceBefore = calculateVariance(data);
        Map<String, List<Map<String, Object>>> splitData = splitData(data, feature, splitValue);

        double varianceAfter = 0;
        int totalSize = data.size();

        for (List<Map<String, Object>> subset : splitData.values()) {
            if (!subset.isEmpty()) {
                double weight = (double) subset.size() / totalSize;
                varianceAfter += weight * calculateVariance(subset);
            }
        }
        return varianceBefore - varianceAfter;
    }

    private double calculateVariance(List<Map<String, Object>> data) {
        if (data.isEmpty()) return 0;

        List<Double> values = new ArrayList<>();
        for (Map<String, Object> point : data) {
            Object val = point.get(TARGET);
            if (val instanceof Number) {
                values.add(((Number) val).doubleValue());
            }
        }

        if (values.isEmpty()) return 0;

        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = values.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .average()
                .orElse(0.0);

        return variance;
    }

    private Map<String, List<Map<String, Object>>> splitData(List<Map<String, Object>> data, String feature, Object splitValue) {
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        result.put("left", new ArrayList<>());
        result.put("right", new ArrayList<>());

        for (Map<String, Object> point : data) {
            Object value = point.get(feature);
            if (value == null) {
                // Handle null values by putting them in the right branch
                result.get("right").add(point);
                continue;
            }

            if (isNumeric(splitValue) && isNumeric(value)) {
                double numValue = ((Number) value).doubleValue();
                double threshold = ((Number) splitValue).doubleValue();
                if (numValue <= threshold) {
                    result.get("left").add(point);
                } else {
                    result.get("right").add(point);
                }
            } else {
                if (value.equals(splitValue)) {
                    result.get("left").add(point);
                } else {
                    result.get("right").add(point);
                }
            }
        }
        return result;
    }

    private Node createLeafNode(List<Map<String, Object>> data) {
        Node leaf = new Node();
        leaf.setLeaf(true);

        List<Double> values = new ArrayList<>();
        for (Map<String, Object> point : data) {
            Object val = point.get(TARGET);
            if (val instanceof Number) {
                values.add(((Number) val).doubleValue());
            }
        }

        double predictedValue = values.isEmpty() ? 0.0 :
                values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

        leaf.setPredictedValue(predictedValue);
        return leaf;
    }

    public double predict(Map<String, Object> input) {
        if (input == null || root == null) {
            throw new IllegalStateException("Model not properly initialized");
        }
        return predictRecursive(input, root);
    }

    private double predictRecursive(Map<String, Object> input, Node node) {
        if (node == null) {
            return 0.0; // Default value for null nodes
        }

        if (node.isLeaf()) {
            return node.getPredictedValue();
        }

        String feature = node.getFeature();
        Object featureValue = input.get(feature);

        // Handle missing feature values
        if (featureValue == null) {
            // Return average of both branches if available
            Node left = node.getLeft();
            Node right = node.getRight();

            if (left != null && right != null) {
                double leftPred = predictRecursive(input, left);
                double rightPred = predictRecursive(input, right);
                return (leftPred + rightPred) / 2;
            } else if (left != null) {
                return predictRecursive(input, left);
            } else if (right != null) {
                return predictRecursive(input, right);
            } else {
                return 0.0;
            }
        }

        Object splitValue = node.getSplitValue();
        if (isNumeric(splitValue) && isNumeric(featureValue)) {
            double value = ((Number) featureValue).doubleValue();
            double threshold = ((Number) splitValue).doubleValue();
            return value <= threshold ?
                    predictRecursive(input, node.getLeft()) :
                    predictRecursive(input, node.getRight());
        } else {
            return featureValue.equals(splitValue) ?
                    predictRecursive(input, node.getLeft()) :
                    predictRecursive(input, node.getRight());
        }
    }

    private boolean isNumeric(Object obj) {
        return obj instanceof Number;
    }
}
