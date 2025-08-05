//package org.agro.agriculturesystem.decision;
//
//import java.util.*;
//
//public class DecisionTree {
//    private Node root;
//    private final int MAX_DEPTH = 8; // Increased depth for better predictions
//    private final int MIN_SAMPLES_SPLIT = 3;
//
//    public void buildTree(List<Map<String, Object>> data) {
//        if (data == null || data.isEmpty()) {
//            throw new IllegalArgumentException("Cannot build tree with empty data");
//        }
//
//        List<String> features = new ArrayList<>(data.get(0).keySet());
//        features.remove("Price"); // Remove target variable
//        features.remove("Average"); // Remove duplicate price field
//        features.remove("Date"); // Remove date string
//        features.remove("datetime"); // Remove datetime string
//        features.remove("Unit"); // Remove unit field
//
//        System.out.println("Building tree with features: " + features);
//        root = buildTreeRecursive(data, features, 0);
//    }
//
//    private Node buildTreeRecursive(List<Map<String, Object>> data, List<String> features, int depth) {
//        // Base cases
//        if (depth >= MAX_DEPTH || data.size() < MIN_SAMPLES_SPLIT || features.isEmpty()) {
//            return createLeafNode(data);
//        }
//
//        // Check if all target values are the same
//        if (isHomogeneous(data)) {
//            return createLeafNode(data);
//        }
//
//        // Find the best feature and split point
//        Map.Entry<String, Object> bestSplit = findBestSplit(data, features);
//        if (bestSplit == null) {
//            return createLeafNode(data);
//        }
//
//        String bestFeature = bestSplit.getKey();
//        Object splitValue = bestSplit.getValue();
//
//        // Create decision node
//        Node node = new Node();
//        node.setFeature(bestFeature);
//        node.setSplitValue(splitValue);
//
//        // Split the data
//        Map<String, List<Map<String, Object>>> splitData = splitData(data, bestFeature, splitValue);
//
//        // Ensure both splits have data
//        if (splitData.get("left").isEmpty() || splitData.get("right").isEmpty()) {
//            return createLeafNode(data);
//        }
//
//        // Create child nodes recursively
//        List<String> remainingFeatures = new ArrayList<>(features);
//        node.setLeft(buildTreeRecursive(splitData.get("left"), remainingFeatures, depth + 1));
//        node.setRight(buildTreeRecursive(splitData.get("right"), remainingFeatures, depth + 1));
//
//        return node;
//    }
//
//    private boolean isHomogeneous(List<Map<String, Object>> data) {
//        if (data.size() <= 1) return true;
//
//        double firstPrice = ((Number) data.get(0).get("Price")).doubleValue();
//        return data.stream()
//                .allMatch(d -> Math.abs(((Number) d.get("Price")).doubleValue() - firstPrice) < 0.01);
//    }
//
//    private Map.Entry<String, Object> findBestSplit(List<Map<String, Object>> data, List<String> features) {
//        double bestGain = -1;
//        Map.Entry<String, Object> bestSplit = null;
//
//        // Prioritize Commodity feature for better differentiation
//        List<String> prioritizedFeatures = new ArrayList<>();
//        if (features.contains("Commodity")) {
//            prioritizedFeatures.add("Commodity");
//        }
//        prioritizedFeatures.addAll(features.stream().filter(f -> !f.equals("Commodity")).toList());
//
//        for (String feature : prioritizedFeatures) {
//            Set<Object> uniqueValues = new HashSet<>();
//            for (Map<String, Object> dataPoint : data) {
//                Object value = dataPoint.get(feature);
//                if (value != null) {
//                    uniqueValues.add(value);
//                }
//            }
//
//            if (uniqueValues.size() < 2) continue; // Skip features with only one value
//
//            // Handle numeric features
//            if (isNumeric(data.get(0).get(feature))) {
//                List<Double> numericValues = new ArrayList<>();
//                for (Object value : uniqueValues) {
//                    if (value instanceof Number) {
//                        numericValues.add(((Number) value).doubleValue());
//                    }
//                }
//                Collections.sort(numericValues);
//
//                // Try different split points
//                for (int i = 0; i < numericValues.size() - 1; i++) {
//                    double splitValue = (numericValues.get(i) + numericValues.get(i + 1)) / 2;
//                    double gain = calculateInformationGain(data, feature, splitValue);
//                    if (gain > bestGain) {
//                        bestGain = gain;
//                        bestSplit = new AbstractMap.SimpleEntry<>(feature, splitValue);
//                    }
//                }
//            } else {
//                // Handle categorical features - try each unique value as a split
//                for (Object value : uniqueValues) {
//                    double gain = calculateInformationGain(data, feature, value);
//                    if (gain > bestGain) {
//                        bestGain = gain;
//                        bestSplit = new AbstractMap.SimpleEntry<>(feature, value);
//                    }
//                }
//            }
//
//            // If we found a good split with Commodity, prefer it
//            if (feature.equals("Commodity") && bestGain > 0.1) {
//                break;
//            }
//        }
//
//        if (bestSplit != null) {
//            System.out.println("Best split: " + bestSplit.getKey() + " = " + bestSplit.getValue() + " (gain: " + bestGain + ")");
//        }
//
//        return bestSplit;
//    }
//
//    private double calculateInformationGain(List<Map<String, Object>> data, String feature, Object splitValue) {
//        double varianceBefore = calculateVariance(data);
//        Map<String, List<Map<String, Object>>> splitData = splitData(data, feature, splitValue);
//
//        double varianceAfter = 0;
//        for (List<Map<String, Object>> subset : splitData.values()) {
//            if (!subset.isEmpty()) {
//                double weight = (double) subset.size() / data.size();
//                varianceAfter += weight * calculateVariance(subset);
//            }
//        }
//
//        return varianceBefore - varianceAfter;
//    }
//
//    private double calculateVariance(List<Map<String, Object>> data) {
//        if (data.isEmpty()) return 0;
//
//        double sum = 0;
//        int validCount = 0;
//        for (Map<String, Object> dataPoint : data) {
//            Object priceObj = dataPoint.get("Price");
//            if (priceObj instanceof Number) {
//                sum += ((Number) priceObj).doubleValue();
//                validCount++;
//            }
//        }
//
//        if (validCount == 0) return 0;
//        double mean = sum / validCount;
//
//        double variance = 0;
//        for (Map<String, Object> dataPoint : data) {
//            Object priceObj = dataPoint.get("Price");
//            if (priceObj instanceof Number) {
//                double diff = ((Number) priceObj).doubleValue() - mean;
//                variance += diff * diff;
//            }
//        }
//
//        return validCount > 1 ? variance / validCount : 0;
//    }
//
//    private Map<String, List<Map<String, Object>>> splitData(List<Map<String, Object>> data,
//                                                             String feature, Object splitValue) {
//        Map<String, List<Map<String, Object>>> result = new HashMap<>();
//        result.put("left", new ArrayList<>());
//        result.put("right", new ArrayList<>());
//
//        for (Map<String, Object> dataPoint : data) {
//            Object featureValue = dataPoint.get(feature);
//            if (featureValue == null) continue;
//
//            if (isNumeric(splitValue)) {
//                double value = ((Number) featureValue).doubleValue();
//                double threshold = ((Number) splitValue).doubleValue();
//                if (value <= threshold) {
//                    result.get("left").add(dataPoint);
//                } else {
//                    result.get("right").add(dataPoint);
//                }
//            } else {
//                if (featureValue.equals(splitValue)) {
//                    result.get("left").add(dataPoint);
//                } else {
//                    result.get("right").add(dataPoint);
//                }
//            }
//        }
//
//        return result;
//    }
//
//    private Node createLeafNode(List<Map<String, Object>> data) {
//        Node leaf = new Node();
//        leaf.setLeaf(true);
//
//        double sum = 0;
//        int count = 0;
//        for (Map<String, Object> dataPoint : data) {
//            Object priceObj = dataPoint.get("Price");
//            if (priceObj instanceof Number) {
//                sum += ((Number) priceObj).doubleValue();
//                count++;
//            }
//        }
//
//        leaf.setPredictedValue(count > 0 ? sum / count : 0);
//        return leaf;
//    }
//
//    public double predict(Map<String, Object> input) {
//        if (input == null) {
//            throw new IllegalArgumentException("Input cannot be null");
//        }
//        if (root == null) {
//            throw new IllegalStateException("Decision tree has not been trained");
//        }
//
//        try {
//            double prediction = predictRecursive(input, root);
//            return Double.isNaN(prediction) ? 0.0 : prediction;
//        } catch (Exception e) {
//            System.err.println("Prediction failed: " + e.getMessage());
//            return 0.0; // Return default value instead of throwing
//        }
//    }
//
//    private double predictRecursive(Map<String, Object> input, Node node) {
//        if (node.isLeaf()) {
//            System.out.println("Reached leaf node with prediction: " + node.getPredictedValue());
//            return node.getPredictedValue();
//        }
//
//        String feature = node.getFeature();
//        Object splitValue = node.getSplitValue();
//
//        System.out.println("Evaluating feature: " + feature + " with split value: " + splitValue);
//
//        if (!input.containsKey(feature)) {
//            System.out.println("Feature " + feature + " not found in input, going right");
//            return node.getRight() != null ? predictRecursive(input, node.getRight()) :
//                    (node.getLeft() != null ? predictRecursive(input, node.getLeft()) : 0.0);
//        }
//
//        Object featureValue = input.get(feature);
//        if (featureValue == null) {
//            System.out.println("Feature " + feature + " is null, going right");
//            return node.getRight() != null ? predictRecursive(input, node.getRight()) : 0.0;
//        }
//
//        System.out.println("Input feature value: " + featureValue);
//
//        if (isNumeric(splitValue)) {
//            try {
//                double value = ((Number) featureValue).doubleValue();
//                double threshold = ((Number) splitValue).doubleValue();
//                if (value <= threshold) {
//                    System.out.println("Going left: " + value + " <= " + threshold);
//                    return predictRecursive(input, node.getLeft());
//                } else {
//                    System.out.println("Going right: " + value + " > " + threshold);
//                    return predictRecursive(input, node.getRight());
//                }
//            } catch (ClassCastException e) {
//                System.out.println("Type mismatch for numeric feature, returning 0");
//                return 0.0;
//            }
//        } else {
//            // For categorical features, exact match goes left, others go right
//            if (featureValue.equals(splitValue)) {
//                System.out.println("Going left: " + featureValue + " equals " + splitValue);
//                return predictRecursive(input, node.getLeft());
//            } else {
//                System.out.println("Going right: " + featureValue + " does not equal " + splitValue);
//                return predictRecursive(input, node.getRight());
//            }
//        }
//    }
//
//    private boolean isNumeric(Object obj) {
//        return obj instanceof Number;
//    }
//}
