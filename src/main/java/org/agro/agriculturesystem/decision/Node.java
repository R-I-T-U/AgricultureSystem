package org.agro.agriculturesystem.decision;

import java.io.Serializable;

public class Node implements Serializable {
    private static final long serialVersionUID = 1L;
    private String feature;
    private Object splitValue;   // Double for numeric splits, String for categorical splits
    private boolean leaf;
    private double predictedValue;
    private double residualStdDev;  // spread of residuals within this leaf -- only meaningful when leaf == true
    private int sampleCount;     // how many training rows landed in this node (useful for debugging/trust)
    private Node left;           // numeric: value <= splitValue | categorical: value == splitValue
    private Node right;          // numeric: value >  splitValue | categorical: value != splitValue

    public String getFeature() { return feature; }
    public void setFeature(String feature) { this.feature = feature; }

    public Object getSplitValue() { return splitValue; }
    public void setSplitValue(Object splitValue) { this.splitValue = splitValue; }

    public boolean isLeaf() { return leaf; }
    public void setLeaf(boolean leaf) { this.leaf = leaf; }

    public double getPredictedValue() { return predictedValue; }
    public void setPredictedValue(double predictedValue) { this.predictedValue = predictedValue; }

    public double getResidualStdDev() { return residualStdDev; }
    public void setResidualStdDev(double residualStdDev) { this.residualStdDev = residualStdDev; }

    public int getSampleCount() { return sampleCount; }
    public void setSampleCount(int sampleCount) { this.sampleCount = sampleCount; }

    public Node getLeft() { return left; }
    public void setLeft(Node left) { this.left = left; }

    public Node getRight() { return right; }
    public void setRight(Node right) { this.right = right; }
}