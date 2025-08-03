package org.agro.agriculturesystem.decision;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

@Service
public class PredictionService {
    private DecisionTree decisionTree;
    private static final String CSV_FILE_PATH = "datasets/train.csv";

    @PostConstruct
    public void init() {
        try {
            List<Map<String, Object>> data = loadDataFromCSV();
            System.out.println("Loaded " + data.size() + " records");

            if (data.isEmpty()) {
                throw new RuntimeException("No data loaded from CSV file");
            }

            decisionTree = new DecisionTree();
            decisionTree.buildTree(data);
            System.out.println("Decision tree built successfully");
        } catch (Exception e) {
            System.err.println("Failed to initialize: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Initialization failed", e);
        }
    }

    public double predict(PredictionRequest request) {
        if (decisionTree == null) {
            throw new IllegalStateException("Decision tree not initialized");
        }

        Map<String, Object> input = new HashMap<>();
        input.put("Commodity", normalizeCommodity(request.getCommodity()));
        input.put("Year", request.getYear());
        input.put("Month", normalizeMonth(request.getMonth()));

        return decisionTree.predict(input);
    }

    private List<Map<String, Object>> loadDataFromCSV() throws IOException {
        List<Map<String, Object>> data = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(CSV_FILE_PATH);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream()))) {

            // Read and skip header
            String header = reader.readLine();
            if (header == null) {
                throw new IOException("CSV file is empty");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    String[] values = line.split(",");
                    if (values.length >= 8) {
                        // Validate and parse data
                        String commodity = values[0].trim();
                        String yearStr = values[6].trim();
                        String monthStr = values[7].trim();
                        String averageStr = values[5].trim();

                        if (!commodity.isEmpty() && !yearStr.isEmpty() &&
                                !monthStr.isEmpty() && !averageStr.isEmpty()) {

                            Map<String, Object> record = new HashMap<>();
                            record.put("Commodity", normalizeCommodity(commodity));
                            record.put("Year", Integer.parseInt(yearStr));
                            record.put("Month", normalizeMonth(monthStr));
                            record.put("Average", Double.parseDouble(averageStr));
                            data.add(record);
                        }
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Skipping invalid data at line " + lineNumber + ": " + line);
                }
            }
        }
        return data;
    }

    private String normalizeCommodity(String commodity) {
        if (commodity == null) return "";
        return commodity.trim().toLowerCase();
    }

    private String normalizeMonth(String month) {
        if (month == null || month.trim().isEmpty()) return "";
        String trimmed = month.trim();
        return trimmed.substring(0, 1).toUpperCase() +
                (trimmed.length() > 1 ? trimmed.substring(1).toLowerCase() : "");
    }
}
