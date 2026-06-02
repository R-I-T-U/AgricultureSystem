package org.agro.agriculturesystem.random_forest;

import java.util.List;

public class SplitResult {

    int featureIndex;
    double threshold;

    List<CropData> left;
    List<CropData> right;

    double gini;

    public SplitResult(int featureIndex,
                       double threshold,
                       List<CropData> left,
                       List<CropData> right,
                       double gini) {

        this.featureIndex = featureIndex;
        this.threshold = threshold;
        this.left = left;
        this.right = right;
        this.gini = gini;
    }
}
