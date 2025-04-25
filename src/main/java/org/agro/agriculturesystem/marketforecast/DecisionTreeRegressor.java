package org.agro.agriculturesystem.marketforecast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Custom implementation of Decision Tree Regressor algorithm from scratch
 * without using any external machine learning libraries.
 */
public class DecisionTreeRegressor {

    private Node root;
    private final int maxDepth;
    private final int minSamplesSplit;
    private final double minImpurityDecrease;

    public DecisionTreeRegressor(int maxDepth, int minSamplesSplit, double minImpurityDecrease) {
        this.maxDepth = maxDepth;
        this.minSamplesSplit = minSamplesSplit;
        this.minImpurityDecrease = minImpurityDecrease;
    }

    public DecisionTreeRegressor() {
        this(5, 5, 0.0);
    }

    /**
     * Trains the decision tree on the provided data
     *
     * @param X Feature matrix where each row is a sample and each column is a feature
     * @param y Target values
     */
    public void fit(double[][] X, double[] y) {
        if (X.length == 0 || y.length == 0 || X.length != y.length) {
            throw new IllegalArgumentException("Invalid input data");
        }

        // Get number of features
        int nFeatures = X[0].length;

        // Create feature indices array
        int[] featureIndices = new int[nFeatures];
        for (int i = 0; i < nFeatures; i++) {
            featureIndices[i] = i;
        }

        // Build the tree recursively
        root = buildTree(X, y, featureIndices, 0);
    }

    /**
     * Predicts target values for the provided feature matrix
     *
     * @param X Feature matrix where each row is a sample and each column is a feature
     * @return Predicted target values
     */
    public double[] predict(double[][] X) {
        if (root == null) {
            throw new IllegalStateException("Model not trained. Call fit() first.");
        }

        double[] predictions = new double[X.length];
        for (int i = 0; i < X.length; i++) {
            predictions[i] = predictSample(X[i], root);
        }

        return predictions;
    }

    /**
     * Predicts a single sample by traversing the tree
     */
    private double predictSample(double[] x, Node node) {
        // If leaf node, return the value
        if (node.isLeaf) {
            return node.value;
        }

        // Otherwise, traverse left or right based on the split
        if (x[node.featureIndex] <= node.threshold) {
            return predictSample(x, node.left);
        } else {
            return predictSample(x, node.right);
        }
    }

    /**
     * Recursively builds the decision tree
     */
    private Node buildTree(double[][] X, double[] y, int[] featureIndices, int depth) {
        int nSamples = X.length;

        // Calculate current node value (mean of target values)
        double nodeValue = calculateMean(y);

        // Check stopping criteria
        if (depth >= maxDepth || nSamples < minSamplesSplit || isConstantTarget(y)) {
            return new Node(true, nodeValue);
        }

        // Find best split
        BestSplit bestSplit = findBestSplit(X, y, featureIndices);

        // If no good split found, return leaf node
        if (bestSplit.featureIndex == -1 || bestSplit.impurityDecrease < minImpurityDecrease) {
            return new Node(true, nodeValue);
        }

        // Split the data
        List<Integer> leftIndices = new ArrayList<>();
        List<Integer> rightIndices = new ArrayList<>();

        for (int i = 0; i < nSamples; i++) {
            if (X[i][bestSplit.featureIndex] <= bestSplit.threshold) {
                leftIndices.add(i);
            } else {
                rightIndices.add(i);
            }
        }

        // If split doesn't actually split the data, return leaf node
        if (leftIndices.isEmpty() || rightIndices.isEmpty()) {
            return new Node(true, nodeValue);
        }

        // Create left and right subsets
        double[][] XLeft = new double[leftIndices.size()][X[0].length];
        double[] yLeft = new double[leftIndices.size()];
        double[][] XRight = new double[rightIndices.size()][X[0].length];
        double[] yRight = new double[rightIndices.size()];

        for (int i = 0; i < leftIndices.size(); i++) {
            XLeft[i] = X[leftIndices.get(i)];
            yLeft[i] = y[leftIndices.get(i)];
        }

        for (int i = 0; i < rightIndices.size(); i++) {
            XRight[i] = X[rightIndices.get(i)];
            yRight[i] = y[rightIndices.get(i)];
        }

        // Recursively build left and right subtrees
        Node leftChild = buildTree(XLeft, yLeft, featureIndices, depth + 1);
        Node rightChild = buildTree(XRight, yRight, featureIndices, depth + 1);

        // Create and return internal node
        Node node = new Node(false, nodeValue);
        node.featureIndex = bestSplit.featureIndex;
        node.threshold = bestSplit.threshold;
        node.left = leftChild;
        node.right = rightChild;

        return node;
    }

    /**
     * Finds the best split for the given data
     */
    private BestSplit findBestSplit(double[][] X, double[] y, int[] featureIndices) {
        int nSamples = X.length;
        int nFeatures = featureIndices.length;

        double currentImpurity = calculateMSE(y);
        double bestImpurityDecrease = 0.0;
        int bestFeatureIndex = -1;
        double bestThreshold = 0.0;

        // Try each feature
        for (int featureIdx : featureIndices) {
            // Get unique values for this feature
            List<Double> uniqueValues = new ArrayList<>();
            for (int i = 0; i < nSamples; i++) {
                if (!uniqueValues.contains(X[i][featureIdx])) {
                    uniqueValues.add(X[i][featureIdx]);
                }
            }

            // Sort unique values
            uniqueValues.sort(null);

            // Try each threshold (midpoint between consecutive unique values)
            for (int i = 0; i < uniqueValues.size() - 1; i++) {
                double threshold = (uniqueValues.get(i) + uniqueValues.get(i + 1)) / 2.0;

                // Split the data
                List<Double> leftY = new ArrayList<>();
                List<Double> rightY = new ArrayList<>();

                for (int j = 0; j < nSamples; j++) {
                    if (X[j][featureIdx] <= threshold) {
                        leftY.add(y[j]);
                    } else {
                        rightY.add(y[j]);
                    }
                }

                // Skip if split doesn't actually split the data
                if (leftY.isEmpty() || rightY.isEmpty()) {
                    continue;
                }

                // Calculate impurity decrease
                double leftImpurity = calculateMSE(leftY);
                double rightImpurity = calculateMSE(rightY);

                double leftWeight = (double) leftY.size() / nSamples;
                double rightWeight = (double) rightY.size() / nSamples;

                double weightedImpurity = leftWeight * leftImpurity + rightWeight * rightImpurity;
                double impurityDecrease = currentImpurity - weightedImpurity;

                // Update best split if this is better
                if (impurityDecrease > bestImpurityDecrease) {
                    bestImpurityDecrease = impurityDecrease;
                    bestFeatureIndex = featureIdx;
                    bestThreshold = threshold;
                }
            }
        }

        return new BestSplit(bestFeatureIndex, bestThreshold, bestImpurityDecrease);
    }

    /**
     * Calculates Mean Squared Error (MSE) for a list of target values
     */
    private double calculateMSE(List<Double> y) {
        if (y.isEmpty()) {
            return 0.0;
        }

        double mean = calculateMean(y);
        double sumSquaredError = 0.0;

        for (double value : y) {
            sumSquaredError += Math.pow(value - mean, 2);
        }

        return sumSquaredError / y.size();
    }

    /**
     * Calculates Mean Squared Error (MSE) for an array of target values
     */
    private double calculateMSE(double[] y) {
        if (y.length == 0) {
            return 0.0;
        }

        double mean = calculateMean(y);
        double sumSquaredError = 0.0;

        for (double value : y) {
            sumSquaredError += Math.pow(value - mean, 2);
        }

        return sumSquaredError / y.length;
    }

    /**
     * Calculates the mean of a list of values
     */
    private double calculateMean(List<Double> values) {
        if (values.isEmpty()) {
            return 0.0;
        }

        double sum = 0.0;
        for (double value : values) {
            sum += value;
        }

        return sum / values.size();
    }

    /**
     * Calculates the mean of an array of values
     */
    private double calculateMean(double[] values) {
        if (values.length == 0) {
            return 0.0;
        }

        double sum = 0.0;
        for (double value : values) {
            sum += value;
        }

        return sum / values.length;
    }

    /**
     * Checks if all target values are the same
     */
    private boolean isConstantTarget(double[] y) {
        if (y.length <= 1) {
            return true;
        }

        double firstValue = y[0];
        for (int i = 1; i < y.length; i++) {
            if (Math.abs(y[i] - firstValue) > 1e-10) {
                return false;
            }
        }

        return true;
    }

    /**
     * Node class for the decision tree
     */
    private static class Node {
        boolean isLeaf;
        double value;
        int featureIndex;
        double threshold;
        Node left;
        Node right;

        Node(boolean isLeaf, double value) {
            this.isLeaf = isLeaf;
            this.value = value;
        }
    }

    /**
     * Helper class to store information about the best split
     */
    private static class BestSplit {
        int featureIndex;
        double threshold;
        double impurityDecrease;

        BestSplit(int featureIndex, double threshold, double impurityDecrease) {
            this.featureIndex = featureIndex;
            this.threshold = threshold;
            this.impurityDecrease = impurityDecrease;
        }
    }

    /**
     * Returns a string representation of the tree (for debugging)
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        printTree(root, 0, sb);
        return sb.toString();
    }

    /**
     * Helper method to print the tree recursively
     */
    private void printTree(Node node, int depth, StringBuilder sb) {
        if (node == null) {
            return;
        }

        // Indent based on depth
        for (int i = 0; i < depth; i++) {
            sb.append("  ");
        }

        // Print node information
        if (node.isLeaf) {
            sb.append("Leaf: value=").append(node.value).append("\n");
        } else {
            sb.append("Node: feature=").append(node.featureIndex)
                    .append(", threshold=").append(node.threshold)
                    .append(", value=").append(node.value).append("\n");

            printTree(node.left, depth + 1, sb);
            printTree(node.right, depth + 1, sb);
        }
    }
}