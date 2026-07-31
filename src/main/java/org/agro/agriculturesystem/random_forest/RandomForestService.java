package org.agro.agriculturesystem.random_forest;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class RandomForestService {

    // Trained model is cached here after the first successful training run.
    // Delete this file (or the whole folder) to force a fresh retrain —
    // e.g. after changing crop_train.csv or the forest's hyperparameters.
    private static final String MODEL_PATH = "model_cache/random_forest.model";

    private RandomForest forest;
    private final CropMapper cropMapper;
    private double testAccuracy = -1; // -1 = not yet evaluated

    public RandomForestService(CropMapper cropMapper) {
        this.cropMapper = cropMapper;
    }

    @PostConstruct
    public void trainModel() {
        File modelFile = new File(MODEL_PATH);

        if (modelFile.exists()) {
            if (loadFromDisk(modelFile)) {
                return; // successfully loaded — skip training entirely
            }
            System.out.println("[RandomForest] Cached model unusable — retraining from scratch");
        }

        try {
            List<DataRecord> allData = CSVLoader.load("datasets/crop_train.csv");

            // Shuffle with a fixed seed so runs are reproducible, then split 80/20.
            List<DataRecord> shuffled = new ArrayList<>(allData);
            Collections.shuffle(shuffled, new Random(42));

            int splitIndex = (int) (shuffled.size() * 0.8);
            List<DataRecord> trainSet = shuffled.subList(0, splitIndex);
            List<DataRecord> testSet  = shuffled.subList(splitIndex, shuffled.size());

            System.out.println("[RandomForest] Split " + allData.size() + " records → "
                    + trainSet.size() + " train / " + testSet.size() + " test");

            forest = new RandomForest(
                    100, // number of trees
                    10,  // max depth per tree
                    5,   // min samples required to split a node
                    4    // features considered per split (~sqrt(14) features total)
            );

            System.out.println("[RandomForest] Training 100 trees on " + trainSet.size() + " records...");
            forest.train(trainSet);
            System.out.println("[RandomForest] Training complete — 100 trees built");

            evaluate(testSet);
            saveToDisk(modelFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean loadFromDisk(File modelFile) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(modelFile))) {
            ModelBundle bundle = (ModelBundle) ois.readObject();
            this.forest = bundle.getForest();
            this.testAccuracy = bundle.getTestAccuracy();
            System.out.println("[RandomForest] Loaded cached model from " + MODEL_PATH + " — skipping training");
            return true;
        } catch (Exception e) {
            System.out.println("[RandomForest] Failed to load cached model: " + e.getMessage());
            return false;
        }
    }

    private void saveToDisk(File modelFile) {
        try {
            File parent = modelFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(modelFile))) {
                oos.writeObject(new ModelBundle(forest, testAccuracy));
            }

            System.out.println("[RandomForest] Saved trained model to " + modelFile.getPath() + " for future startups");
        } catch (IOException e) {
            System.out.println("[RandomForest] Failed to save model to disk: " + e.getMessage());
        }
    }

    // Computes test accuracy silently — no console output. The result is
    // stored via getTestAccuracy() and surfaced through the API response.
    private void evaluate(List<DataRecord> testSet) {
        int correct = 0;

        try (PrintWriter writer = new PrintWriter(new FileWriter("model_cache/rf_predictions.csv"))) {
            writer.println("actual,predicted");

            for (DataRecord record : testSet) {
                int predicted = forest.predict(record.getFeatures());
                int actual = record.getLabel();

                writer.println(actual + "," + predicted);

                if (predicted == actual) correct++;
            }
        } catch (IOException e) {
            System.out.println("[RandomForest] Failed to write predictions CSV: " + e.getMessage());
        }

        this.testAccuracy = (correct / (double) testSet.size()) * 100.0;
    }

    public int predict(double[] features) {
        if (forest == null) {
            throw new IllegalStateException("Model has not been trained yet — check startup logs for a CSV load error");
        }
        return forest.predict(features);
    }

    public RandomForest.PredictionResult predictWithDetails(double[] features) {
        if (forest == null) {
            throw new IllegalStateException("Model has not been trained yet — check startup logs for a CSV load error");
        }
        return forest.predictWithDetails(features);
    }

    public double getTestAccuracy() {
        return testAccuracy;
    }
}