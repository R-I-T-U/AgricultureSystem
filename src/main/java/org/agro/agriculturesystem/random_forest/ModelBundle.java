package org.agro.agriculturesystem.random_forest;

import java.io.Serializable;

// Everything RandomForestService needs to skip retraining on the next startup.
public class ModelBundle implements Serializable {

    private static final long serialVersionUID = 1L;

    private final RandomForest forest;
    private final double testAccuracy;

    public ModelBundle(RandomForest forest, double testAccuracy) {
        this.forest = forest;
        this.testAccuracy = testAccuracy;
    }

    public RandomForest getForest() {
        return forest;
    }

    public double getTestAccuracy() {
        return testAccuracy;
    }
}