package org.agro.agriculturesystem.decision;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

@Service
public class PredictionService {

    private static final String MODEL_PATH = "model_cache/decision_tree.model";
    private static final String CSV_FILE_PATH = "datasets/MonthlyAveragePrice.csv";

    private CropPriceModel model;
    private double avgMape = -1;

    @PostConstruct
    public void init() {
        File modelFile = new File(MODEL_PATH);

        if (modelFile.exists()) {
            if (loadFromDisk(modelFile)) {
                return; // successfully loaded — skip training entirely
            }
            System.out.println("[DecisionTree] Cached model unusable — retraining from scratch");
        }

        try {
            List<Map<String, Object>> historicalData = loadHistoricalDataFromCSV();

            if (historicalData.isEmpty()) {
                throw new IllegalStateException("No valid data loaded from CSV");
            }

            System.out.println("Training crop price model with " + historicalData.size() + " monthly data points");
            model = new CropPriceModel();
            model.train(historicalData);
            System.out.println("Model ready. Known commodities: " + model.getKnownCommodities());

            saveToDisk(modelFile);

        } catch (Exception e) {
            System.err.println("Error initializing PredictionService: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize PredictionService: " + e.getMessage(), e);
        }
    }

    private boolean loadFromDisk(File modelFile) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(modelFile))) {
            CropPriceModelBundle bundle = (CropPriceModelBundle) ois.readObject();
            this.model = bundle.getModel();
            this.avgMape = bundle.getAvgMape();
            System.out.println("[DecisionTree] Loaded cached model from " + MODEL_PATH + " — skipping training");
            return true;
        } catch (Exception e) {
            System.out.println("[DecisionTree] Failed to load cached model: " + e.getMessage());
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
                oos.writeObject(new CropPriceModelBundle(model, avgMape));
            }
            System.out.println("[DecisionTree] Saved trained model to " + modelFile.getPath() + " for future startups");
        } catch (IOException e) {
            System.out.println("[DecisionTree] Failed to save model to disk: " + e.getMessage());
        }
    }

    /**
     * @return the predicted Min/Avg/Max price range plus a confidence score,
     *         or throws IllegalArgumentException if the commodity wasn't in
     *         the training data.
     */
    public CropPriceModel.PriceRange predictCropPrice(PredictionRequest request) {
        String commodity = request.getCommodity();
        int year = (int) request.getYear();
        int month = (int) request.getMonth();

        System.out.println("Prediction request: Commodity=" + commodity + ", Year=" + year + ", Month=" + month);

        CropPriceModel.PriceRange result = model.predictPriceRange(commodity, year, month);

        System.out.println("Predicted range: " + result);
        return result;
    }

    public Set<String> getAvailableCommodities() {
        return model.getKnownCommodities();
    }

    private List<Map<String, Object>> loadHistoricalDataFromCSV() throws IOException {
        List<Map<String, Object>> data = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(CSV_FILE_PATH);

        System.out.println("CSV file exists: " + resource.exists());

        try (InputStream inputStream = resource.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IOException("CSV file is empty");
            }

            String[] headers = headerLine.trim().split("\\s*,\\s*");
            System.out.println("Headers: " + Arrays.toString(headers));

            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] values = line.split("\\s*,\\s*");
                if (values.length != headers.length) {
                    System.err.println("Skipping malformed line #" + lineNum + ": " + line);
                    continue;
                }

                Map<String, Object> dataPoint = new HashMap<>();
                try {
                    for (int i = 0; i < headers.length; i++) {
                        String header = headers[i];
                        String value = values[i].trim();

                        // Commodity is the only non-numeric column in prices_monthly_v2.csv
                        if (header.equals("Commodity")) {
                            dataPoint.put(header, value);
                        } else {
                            dataPoint.put(header, value.isEmpty() ? 0.0 : Double.parseDouble(value));
                        }
                    }
                    if (!dataPoint.containsKey("AvgPrice")) {
                        System.err.println("Missing price in line #" + lineNum);
                        continue;
                    }

                    data.add(dataPoint);
                } catch (Exception e) {
                    System.err.println("Error processing line #" + lineNum + ": " + e.getMessage());
                }
            }
        }

        System.out.println("Successfully loaded " + data.size() + " valid monthly data points");
        if (!data.isEmpty()) {
            System.out.println("First data point: " + data.get(0));
        }

        return data;
    }
}