package org.agro.agriculturesystem.random_forest;

public class TreeNode {

    int featureIndex;
    double threshold;

    TreeNode left;
    TreeNode right;

    String label;

    public boolean isLeaf() {
        return label != null;
    }
}