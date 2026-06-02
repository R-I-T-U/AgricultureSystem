package org.agro.agriculturesystem.random_forest;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CropRecommendationService {

    private RandomForest forest;

    @PostConstruct
    public void init() {

        List<CropData> trainingData =
                loadCsv();

        forest = new RandomForest(
                50,
                10,
                5
        );

        forest.train(trainingData);
    }

    public String predict(double[] features) {
        return forest.predict(features);
    }
}