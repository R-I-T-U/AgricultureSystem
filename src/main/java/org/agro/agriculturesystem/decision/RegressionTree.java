package org.agro.agriculturesystem.decision;

import java.io.Serializable;
import java.util.*;

/**
 * A CART-style regression tree, built from scratch.
 *
 * Design notes (why this looks different from the old DecisionTree):
 *   - No "priority feature" list, no per-feature thresholds, no forced
 *     early splits. Every candidate split (for every feature, at every
 *     node) is scored purely by variance reduction, and the single best
 *     one wins. That's what makes this an actual decision tree learning
 *     from data, rather than a hand-shaped lookup table.
 *   - Numeric features (Month-as-angle, Temp, Humidity, Precipitation,
 *     YearsSinceStart if you choose to include it) are split by
 *     threshold: candidate thresholds are the midpoints between each
 *     pair of distinct sorted values actually seen in the data.
 *   - Categorical features (Commodity) are split by equality: "is it
 *     exactly this value, or not" -- tested for every distinct value
 *     seen at that node.
 *   - This tree is meant to be trained on a RESIDUAL target (price minus
 *     a linear time trend fit separately -- see TrendCalculator) rather
 *     than on raw price, so it never has to "invent" a Year-based split
 *     to fake a trend it structurally cannot extrapolate.
 */
public class RegressionTree implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int maxDepth;
    private final int minSamplesSplit;
    private final int minSamplesLeaf;
    private final double minVarianceReduction;

    private Node root;

    public RegressionTree() {
        this(8, 10, 4, 0.01);
    }

    public RegressionTree(int maxDepth, int minSamplesSplit, int minSamplesLeaf, double minVarianceReduction) {
        this.maxDepth = maxDepth;
        this.minSamplesSplit = minSamplesSplit;
        this.minSamplesLeaf = minSamplesLeaf;
        this.minVarianceReduction = minVarianceReduction;
    }

    /**
     * @param data           training rows, each a feature-name -> value map
     * @param targetKey      key in each row holding the numeric target (e.g. "Residual")
     * @param numericFeatures feature names to treat as continuous (threshold splits)
     * @param categoricalFeatures feature names to treat as categorical (equality splits)
     */
    public void fit(List<Map<String, Object>> data, String targetKey,
                    List<String> numericFeatures, List<String> categoricalFeatures) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Cannot build a tree with no training data");
        }
        List<String> allFeatures = new ArrayList<>();
        allFeatures.addAll(numericFeatures);
        allFeatures.addAll(categoricalFeatures);

        Set<String> categoricalSet = new HashSet<>(categoricalFeatures);
        root = buildRecursive(data, targetKey, allFeatures, categoricalSet, 0);
    }

    private Node buildRecursive(List<Map<String, Object>> data, String targetKey,
                                List<String> features, Set<String> categoricalSet, int depth) {
        Node node = new Node();
        node.setSampleCount(data.size());

        boolean shouldStop = depth >= maxDepth
                || data.size() < minSamplesSplit
                || variance(data, targetKey) < 1e-9; // already pure enough

        if (shouldStop) {
            return makeLeaf(data, targetKey);
        }

        Split best = findBestSplit(data, targetKey, features, categoricalSet);

        if (best == null || best.varianceReduction < minVarianceReduction) {
            return makeLeaf(data, targetKey);
        }
        if (best.left.size() < minSamplesLeaf || best.right.size() < minSamplesLeaf) {
            return makeLeaf(data, targetKey);
        }

        node.setFeature(best.feature);
        node.setSplitValue(best.splitValue);
        node.setLeaf(false);
        node.setLeft(buildRecursive(best.left, targetKey, features, categoricalSet, depth + 1));
        node.setRight(buildRecursive(best.right, targetKey, features, categoricalSet, depth + 1));
        return node;
    }

    private Node makeLeaf(List<Map<String, Object>> data, String targetKey) {
        Node leaf = new Node();
        leaf.setLeaf(true);
        leaf.setSampleCount(data.size());
        leaf.setPredictedValue(mean(data, targetKey));
        leaf.setResidualStdDev(Math.sqrt(variance(data, targetKey)));
        return leaf;
    }

    private static class Split {
        String feature;
        Object splitValue;
        double varianceReduction;
        List<Map<String, Object>> left;
        List<Map<String, Object>> right;
    }

    private Split findBestSplit(List<Map<String, Object>> data, String targetKey,
                                List<String> features, Set<String> categoricalSet) {
        double varianceBefore = variance(data, targetKey);
        Split best = null;
        double bestReduction = 0;

        for (String feature : features) {
            boolean isCategorical = categoricalSet.contains(feature);

            if (isCategorical) {
                Set<Object> distinctValues = new LinkedHashSet<>();
                for (Map<String, Object> row : data) {
                    Object v = row.get(feature);
                    if (v != null) distinctValues.add(v.toString());
                }
                for (Object value : distinctValues) {
                    List<Map<String, Object>> left = new ArrayList<>();
                    List<Map<String, Object>> right = new ArrayList<>();
                    for (Map<String, Object> row : data) {
                        Object v = row.get(feature);
                        if (v != null && v.toString().equals(value)) left.add(row);
                        else right.add(row);
                    }
                    if (left.isEmpty() || right.isEmpty()) continue;

                    double reduction = varianceReduction(varianceBefore, left, right, targetKey);
                    if (reduction > bestReduction) {
                        bestReduction = reduction;
                        best = new Split();
                        best.feature = feature;
                        best.splitValue = value;
                        best.varianceReduction = reduction;
                        best.left = left;
                        best.right = right;
                    }
                }
            } else {
                List<Double> values = new ArrayList<>();
                for (Map<String, Object> row : data) {
                    Object v = row.get(feature);
                    if (v instanceof Number) values.add(((Number) v).doubleValue());
                }
                if (values.size() < 2) continue;
                Collections.sort(values);

                // candidate thresholds: midpoints between distinct consecutive values
                List<Double> candidates = new ArrayList<>();
                for (int i = 1; i < values.size(); i++) {
                    if (!values.get(i).equals(values.get(i - 1))) {
                        candidates.add((values.get(i) + values.get(i - 1)) / 2.0);
                    }
                }

                for (double threshold : candidates) {
                    List<Map<String, Object>> left = new ArrayList<>();
                    List<Map<String, Object>> right = new ArrayList<>();
                    for (Map<String, Object> row : data) {
                        Object v = row.get(feature);
                        if (!(v instanceof Number)) continue;
                        if (((Number) v).doubleValue() <= threshold) left.add(row);
                        else right.add(row);
                    }
                    if (left.isEmpty() || right.isEmpty()) continue;

                    double reduction = varianceReduction(varianceBefore, left, right, targetKey);
                    if (reduction > bestReduction) {
                        bestReduction = reduction;
                        best = new Split();
                        best.feature = feature;
                        best.splitValue = threshold;
                        best.varianceReduction = reduction;
                        best.left = left;
                        best.right = right;
                    }
                }
            }
        }

        return best;
    }

    private double varianceReduction(double varianceBefore, List<Map<String, Object>> left,
                                     List<Map<String, Object>> right, String targetKey) {
        int total = left.size() + right.size();
        double weightedAfter = ((double) left.size() / total) * variance(left, targetKey)
                + ((double) right.size() / total) * variance(right, targetKey);
        return varianceBefore - weightedAfter;
    }

    private double mean(List<Map<String, Object>> data, String targetKey) {
        double sum = 0;
        int count = 0;
        for (Map<String, Object> row : data) {
            Object v = row.get(targetKey);
            if (v instanceof Number) {
                sum += ((Number) v).doubleValue();
                count++;
            }
        }
        return count == 0 ? 0.0 : sum / count;
    }

    private double variance(List<Map<String, Object>> data, String targetKey) {
        if (data.isEmpty()) return 0;
        double m = mean(data, targetKey);
        double sumSq = 0;
        int count = 0;
        for (Map<String, Object> row : data) {
            Object v = row.get(targetKey);
            if (v instanceof Number) {
                double diff = ((Number) v).doubleValue() - m;
                sumSq += diff * diff;
                count++;
            }
        }
        return count == 0 ? 0 : sumSq / count;
    }

    public double predict(Map<String, Object> input) {
        if (root == null) throw new IllegalStateException("Tree has not been trained yet -- call fit() first");
        return predictRecursive(input, root);
    }

    /** Same traversal as predict(), but returns the actual leaf node reached
     *  instead of just its value -- gives callers access to sampleCount and
     *  residualStdDev for building a confidence estimate. */
    public Node predictLeaf(Map<String, Object> input) {
        if (root == null) throw new IllegalStateException("Tree has not been trained yet -- call fit() first");
        return findLeafRecursive(input, root);
    }

    private Node findLeafRecursive(Map<String, Object> input, Node node) {
        if (node.isLeaf()) return node;

        Object featureValue = input.get(node.getFeature());
        Object splitValue = node.getSplitValue();

        if (featureValue == null) {
            return node.getRight() != null ? findLeafRecursive(input, node.getRight())
                    : findLeafRecursive(input, node.getLeft());
        }

        if (splitValue instanceof Number) {
            double inputVal;
            if (featureValue instanceof Number) inputVal = ((Number) featureValue).doubleValue();
            else inputVal = Double.parseDouble(featureValue.toString());

            double threshold = ((Number) splitValue).doubleValue();
            return inputVal <= threshold ? findLeafRecursive(input, node.getLeft())
                    : findLeafRecursive(input, node.getRight());
        } else {
            boolean matches = featureValue.toString().equals(splitValue.toString());
            return matches ? findLeafRecursive(input, node.getLeft())
                    : findLeafRecursive(input, node.getRight());
        }
    }

    private double predictRecursive(Map<String, Object> input, Node node) {
        if (node.isLeaf()) return node.getPredictedValue();

        Object featureValue = input.get(node.getFeature());
        Object splitValue = node.getSplitValue();

        if (featureValue == null) {
            // Missing feature at prediction time: fall back to the larger/more
            // representative branch rather than guessing. Right branch tends
            // to hold "everything else", so default there.
            return node.getRight() != null ? predictRecursive(input, node.getRight())
                    : predictRecursive(input, node.getLeft());
        }

        if (splitValue instanceof Number) {
            double inputVal;
            if (featureValue instanceof Number) inputVal = ((Number) featureValue).doubleValue();
            else inputVal = Double.parseDouble(featureValue.toString());

            double threshold = ((Number) splitValue).doubleValue();
            return inputVal <= threshold ? predictRecursive(input, node.getLeft())
                    : predictRecursive(input, node.getRight());
        } else {
            boolean matches = featureValue.toString().equals(splitValue.toString());
            return matches ? predictRecursive(input, node.getLeft())
                    : predictRecursive(input, node.getRight());
        }
    }

    /** Simple text dump of the tree, useful for sanity-checking what it actually learned. */
    public void printTree() {
        printRecursive(root, 0);
    }

    private void printRecursive(Node node, int depth) {
        String indent = "  ".repeat(depth);
        if (node == null) return;
        if (node.isLeaf()) {
            System.out.printf("%sLeaf: predict=%.3f (n=%d)%n", indent, node.getPredictedValue(), node.getSampleCount());
        } else {
            System.out.printf("%s[%s] <= %s ? (n=%d)%n", indent, node.getFeature(), node.getSplitValue(), node.getSampleCount());
            printRecursive(node.getLeft(), depth + 1);
            printRecursive(node.getRight(), depth + 1);
        }
    }
}