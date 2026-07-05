package org.agro.agriculturesystem.random_forest;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RandomForestService {

    private RandomForest forest;

    @PostConstruct
    public void trainModel() {
        try {
            List<DataRecord> trainingData = CSVLoader.load("datasets/crop_train.csv");

            forest = new RandomForest(
                    100, // number of trees
                    10,  // max depth per tree
                    5,   // min samples required to split a node
                    4    // features considered per split (~sqrt(14) features total)
            );

            forest.train(trainingData);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int predict(double[] features) {
        if (forest == null) {
            throw new IllegalStateException("Model has not been trained yet — check startup logs for a CSV load error");
        }
        return forest.predict(features);
    }
}