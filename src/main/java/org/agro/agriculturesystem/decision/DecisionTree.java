package org.agro.agriculturesystem.decision;

import java.util.*;
import java.util.stream.Collectors;

public class DecisionTree {
    private Node root;
    private final int MAX_DEPTH = 5;
    private final int MIN_SAMPLES_SPLIT = 2;

    public void buildTree(List<Map<String, Object>> data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Cannot build tree with empty data");
        }

        List<String> features = new ArrayList<>(data.get(0).keySet());
        features.remove("Average");

        System.out.println("Building tree with features: " + features);
        root = buildTreeRecursive(data, features, 0);
    }

    private Node buildTreeRecursive(List<Map<String, Object>> data, List<String> features, int depth) {
        // Base cases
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

        // Create decision node
        Node node = new Node();
        node.setFeature(bestFeature);
        // CHANGE: Store normalized split value for categorical features
        node.setSplitValue(isNumeric(splitValue) ? splitValue : normalizeString(splitValue));
        node.setSplitValue(splitValue);

        // Split the data
        Map<String, List<Map<String, Object>>> splitData = splitData(data, bestFeature, splitValue);

        // Ensure both splits have data
        if (splitData.get("left").isEmpty() || splitData.get("right").isEmpty()) {
            return createLeafNode(data);
        }

        List<String> remainingFeatures = new ArrayList<>(features);
            node.setLeft(buildTreeRecursive(splitData.get("left"), remainingFeatures, depth + 1));
            node.setRight(buildTreeRecursive(splitData.get("right"), remainingFeatures, depth + 1));

        return node;
    }

// helper method for case normalization
    private String normalizeString(Object value) {
        return value.toString().toLowerCase().trim();
    }

    private Map.Entry<String, Object> findBestSplit(List<Map<String, Object>> data, List<String> features) {
        double bestGain = -1;
        Map.Entry<String, Object> bestSplit = null;

        // Process Commodity first if present
        if (features.contains("Commodity")) {
            Set<String> commodities = data.stream()
                    .map(d -> d.get("Commodity"))
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(this::normalizeString)
                    .collect(Collectors.toSet());

            for (String commodity : commodities) {
                double gain = calculateInformationGain(data, "Commodity", commodity);
                if (gain > bestGain) {
                    bestGain = gain;
                    bestSplit = new AbstractMap.SimpleEntry<>("Commodity", commodity);
                }
            }

            // Early exit if we found a strong commodity split
            if (bestGain > 0.1) {
                System.out.println("Best split: Commodity = " + bestSplit.getValue() + " (gain: " + bestGain + ")");
                return bestSplit;
            }
        }

        // Process other features
        for (String feature : features.stream()
                .filter(f -> !f.equals("Commodity"))
                .toList()) {

            boolean isNumeric = isNumeric(data.get(0).get(feature));
            Set<Object> uniqueValues = new HashSet<>();

            for (Map<String, Object> dataPoint : data) {
                Object value = dataPoint.get(feature);
                if (value != null) {
                    uniqueValues.add(isNumeric ? value : normalizeString(value.toString()));
                }
            }

            if (uniqueValues.size() < 2) continue;

            if (isNumeric) {
                List<Double> numericValues = uniqueValues.stream()
                        .filter(Number.class::isInstance)
                        .map(v -> ((Number)v).doubleValue())
                        .sorted()
                        .toList();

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

        if (bestSplit != null) {
            System.out.println("Best split: " + bestSplit.getKey() + " = " + bestSplit.getValue() +
                    " (gain: " + bestGain + ")");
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
            if (!subset.isEmpty()) {
                double weight = (double) subset.size() / data.size();
                varianceAfter += weight * calculateVariance(subset);
            }
        }

        // Information gain is the reduction in variance
        return varianceBefore - varianceAfter;
    }

    private double calculateVariance(List<Map<String, Object>> data) {
        if (data.isEmpty()) return 0;

        // Calculate mean
        double sum = 0;
        int validCount = 0;
        for (Map<String, Object> dataPoint : data) {
            Object priceObj = dataPoint.get("Average");
            if (priceObj instanceof Number) {
                sum += ((Number) priceObj).doubleValue();
                validCount++;
            }
        }

        if (validCount == 0) return 0;
        double mean = sum / validCount;

        // Calculate variance
        double variance = 0;
        for (Map<String, Object> dataPoint : data) {
            Object priceObj = dataPoint.get("Average");
            if (priceObj instanceof Number) {
                double diff = ((Number) priceObj).doubleValue() - mean;
                variance += diff * diff;
            }
        }

        return variance / validCount;
    }

    private Map<String, List<Map<String, Object>>> splitData(List<Map<String, Object>> data,
                                                             String feature, Object splitValue) {
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        result.put("left", new ArrayList<>());
        result.put("right", new ArrayList<>());

        for (Map<String, Object> dataPoint : data) {
            Object featureValue = dataPoint.get(feature);
            if (featureValue == null) continue;

            if (isNumeric(splitValue)) {
                double value = ((Number) featureValue).doubleValue();
                double threshold = ((Number) splitValue).doubleValue();
                if (value <= threshold) {
                    result.get("left").add(dataPoint);
                } else {
                    result.get("right").add(dataPoint);
                }
            } else {
//                 Special handling for Commodity feature
                if (feature.equals("Commodity")) {
                    // Only match if the commodity EXACTLY matches the split value
                    if (normalizeString(featureValue).equals(normalizeString(splitValue))) {
                        result.get("left").add(dataPoint);
                    } else {
                        result.get("right").add(dataPoint);
                    }
                } else {
                    if (featureValue.equals(splitValue)) {
                        result.get("left").add(dataPoint);
                    } else {
                        result.get("right").add(dataPoint);
                    }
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
        int count = 0;
        for (Map<String, Object> dataPoint : data) {
            Object priceObj = dataPoint.get("Average");
            if (priceObj instanceof Number) {
                sum += ((Number) priceObj).doubleValue();
                count++;
            }
        }

        leaf.setPredictedValue(count > 0 ? sum / count : 0);
        return leaf;
    }

    public double predict(Map<String, Object> input) {
        if (input == null) {
            throw new IllegalArgumentException("Input cannot be null");
        }
        if (root == null) {
            throw new IllegalStateException("Decision tree has not been trained");
        }

        try {
            double prediction = predictRecursive(input, root);
            return Double.isNaN(prediction) ? 0.0 : prediction;
        } catch (Exception e) {
            System.err.println("Prediction failed: " + e.getMessage());
            return 0.0; // Return default value instead of throwing
        }
    }

    private double predictRecursive(Map<String, Object> input, Node node) {
        if (node.isLeaf()) {
            System.out.println("Reached leaf node with prediction: " + node.getPredictedValue());
            return node.getPredictedValue();
        }

        String feature = node.getFeature();
        Object splitValue = node.getSplitValue();

        System.out.println("Evaluating feature: " + feature + " with split value: " + splitValue);

        if (!input.containsKey(feature)) {
            System.out.println("Feature " + feature + " not found in input, going right");
            return node.getRight() != null ? predictRecursive(input, node.getRight()) :
                    (node.getLeft() != null ? predictRecursive(input, node.getLeft()) : 0.0);
        }

        Object featureValue = input.get(feature);
        if (featureValue == null) {
            System.out.println("Feature " + feature + " is null, going right");
            return node.getRight() != null ? predictRecursive(input, node.getRight()) : 0.0;
        }

        System.out.println("Input feature value: " + featureValue);

        if (isNumeric(splitValue)) {
            try {
                double inputValue = convertToDouble(featureValue);
                double splitValueNum = convertToDouble(splitValue);

                // Special handling for Year (exact match)
                if (node.getFeature().equals("Year")) {
                    if (Math.abs(inputValue - splitValueNum) < 0.0001) { // Floating point comparison
                        System.out.println("Going left: Year matches " + splitValue);
                        return predictRecursive(input, node.getLeft());
                    } else {
                        System.out.println("Going right: Year doesn't match " + splitValue);
                        return predictRecursive(input, node.getRight());
                    }
                }
                // Normal numeric comparison for other features
                else if (inputValue <= splitValueNum) {
                    System.out.println("Going left: " + inputValue + " <= " + splitValueNum);
                    return predictRecursive(input, node.getLeft());
                } else {
                    System.out.println("Going right: " + inputValue + " > " + splitValueNum);
                    return predictRecursive(input, node.getRight());
                }
            } catch (NumberFormatException e) {
                System.err.println("Numeric conversion failed for " + feature);
                return predictRecursive(input, node.getRight());
            }
        } else {
            // CHANGE: Special handling for Commodity
            if (node.getFeature().equals("Commodity")) {
                if (normalizeString(featureValue).equals(normalizeString(splitValue))) {
                    System.out.println("Going left: Commodity matches " + splitValue);
                    return predictRecursive(input, node.getLeft());
                } else {
                    System.out.println("Going right: Commodity doesn't match " + splitValue);
                    return predictRecursive(input, node.getRight());
                }
            } else {
                if (featureValue.equals(splitValue)) {
                    System.out.println("Going left: " + featureValue + " equals " + splitValue);
                    return predictRecursive(input, node.getLeft());
                } else {
                    System.out.println("Going right: " + featureValue + " does not equal " + splitValue);
                    return predictRecursive(input, node.getRight());
                }
            }
        }
    }

    private double convertToDouble(Object value) throws NumberFormatException {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(value.toString());
    }

    private boolean isNumeric(Object obj) {
        return obj instanceof Number;
    }
}
