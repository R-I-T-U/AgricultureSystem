//package org.agro.agriculturesystem.decision;
//
//import jakarta.annotation.PostConstruct;
//import org.springframework.core.io.ClassPathResource;
//import org.springframework.stereotype.Service;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.util.*;
//
//@Service
//public class PredictionService {
//
//    private DecisionTree decisionTree;
//    private List<Map<String, Object>> historicalData;
//    private static final String CSV_FILE_PATH = "datasets/nepal_crop_prices_per_kg.csv";
//
//    @PostConstruct
//    public void init() {
//        try {
//            historicalData = loadHistoricalDataFromCSV();
//
//            if (historicalData.isEmpty()) {
//                throw new IllegalStateException("No valid data loaded from CSV");
//            }
//
//            // Validate that all records have Price field
//            for (Map<String, Object> dataPoint : historicalData) {
//                if (!dataPoint.containsKey("Price") || !(dataPoint.get("Price") instanceof Number)) {
//                    throw new IllegalStateException("Invalid data point found - missing or invalid Price: " + dataPoint);
//                }
//            }
//
//            System.out.println("Building decision tree with " + historicalData.size() + " data points");
//            decisionTree = new DecisionTree();
//            decisionTree.buildTree(historicalData);
//        } catch (Exception e) {
//            System.err.println("Error initializing PredictionService: " + e.getMessage());
//            e.printStackTrace();
//            throw new RuntimeException("Failed to initialize PredictionService: " + e.getMessage(), e);
//        }
//    }
//
//    public double predictCropPrice(PredictionRequest request) {
//        // Convert request to match your CSV data structure EXACTLY
//        Map<String, Object> inputData = new HashMap<>();
//        inputData.put("Region", request.getRegion());
//        inputData.put("Crop", request.getCrop());
//        inputData.put("Rainfall", request.getRainfall());
//        inputData.put("Temperature", request.getTemperature());
//        inputData.put("Season", request.getSeason());
//        inputData.put("Soil Type", request.getSoilType());
//        inputData.put("Date", request.getDate());
//
//        // Add default values for other required fields
//        inputData.put("Holiday", 0);
//        inputData.put("Transport Cost", request.getTransportCost());
//        inputData.put("Demand Indicator", request.getDemandIndicator());
//
//        System.out.println("Input data for prediction: " + inputData); // Debug log
//
//        if (inputData.values().stream().anyMatch(Objects::isNull)) {
//            throw new IllegalArgumentException("Missing required prediction fields");
//        }
//
//        return decisionTree.predict(inputData);
//    }
//
//    private List<Map<String, Object>> loadHistoricalDataFromCSV() throws IOException {
//        List<Map<String, Object>> data = new ArrayList<>();
//        ClassPathResource resource = new ClassPathResource(CSV_FILE_PATH);
//
//        System.out.println("CSV file exists: " + resource.exists());
//        System.out.println("CSV file path: " + resource.getPath());
//        System.out.println("CSV file URI: " + resource.getURI());
//
//        try (InputStream inputStream = resource.getInputStream();
//             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
//
//            // Read header line
//            String headerLine = reader.readLine();
//            if (headerLine == null) {
//                throw new IOException("CSV file is empty");
//            }
//
//            // Clean headers
//            String[] headers = headerLine.trim().split("\\s*,\\s*");
//            System.out.println("Headers: " + Arrays.toString(headers));
//
//            // Read data lines
//            String line;
//            int lineNum = 1;
//            while ((line = reader.readLine()) != null) {
//                lineNum++;
//                line = line.trim();
//                if (line.isEmpty()) continue; // Skip empty lines
//
//                String[] values = line.split("\\s*,\\s*");
//                if (values.length != headers.length) {
//                    System.err.println("Skipping malformed line #" + lineNum + ": " + line);
//                    continue;
//                }
//
//                Map<String, Object> dataPoint = new HashMap<>();
//                try {
//                    for (int i = 0; i < headers.length; i++) {
//                        String header = headers[i];
//                        String value = values[i].trim();
//
//                        // Handle numeric fields
//                        if (header.equals("Price") ||
//                                header.equals("Rainfall") ||
//                                header.equals("Temperature") ||
//                                header.equals("Transport Cost")) {
//                            dataPoint.put(header, value.isEmpty() ? 0.0 : Double.parseDouble(value));
//                        }
//                        // Handle integer fields
//                        else if (header.equals("Holiday") || header.equals("Demand Indicator")) {
//                            dataPoint.put(header, value.isEmpty() ? 0 : Integer.parseInt(value));
//                        }
//                        // Handle all other fields as strings
//                        else {
//                            dataPoint.put(header, value);
//                        }
//                    }
//
//                    // Verify required price field
//                    if (!dataPoint.containsKey("Price")) {
//                        System.err.println("Missing price in line #" + lineNum);
//                        continue;
//                    }
//
//                    data.add(dataPoint);
//                } catch (Exception e) {
//                    System.err.println("Error processing line #" + lineNum + ": " + e.getMessage());
//                }
//            }
//        }
//
//        System.out.println("Successfully loaded " + data.size() + " valid data points");
//        if (!data.isEmpty()) {
//            System.out.println("First data point: " + data.get(0));
//        }
//
//        return data;
//    }
//}