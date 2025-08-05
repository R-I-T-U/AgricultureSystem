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
//import java.util.stream.Collectors;
//
//@Service
//public class PredictionService {
//    private DecisionTree decisionTree;
//    private List<Map<String, Object>> mergedData;
//    private Map<String, Double> commodityAverages;
//    private Map<String, Map<Integer, Double>> commodityMonthlyAverages;
//
//    // CSV file paths
//    private static final String COMMODITY_CSV_PATH = "datasets/commodity_prices.csv";
//    private static final String WEATHER_CSV_PATH = "datasets/weather_data.csv";
//
//    @PostConstruct
//    public void init() {
//        try {
//            System.out.println("=== INITIALIZING PREDICTION SERVICE ===");
//
//            // Load both CSV files
//            List<Map<String, Object>> commodityData = loadCommodityDataFromCSV();
//            List<Map<String, Object>> weatherData = loadWeatherDataFromCSV();
//
//            System.out.println("Loaded " + commodityData.size() + " commodity records");
//            System.out.println("Loaded " + weatherData.size() + " weather records");
//
//            // Merge the data based on year and month
//            mergedData = mergeDatasets(commodityData, weatherData);
//
//            if (mergedData.isEmpty()) {
//                throw new IllegalStateException("No valid merged data available");
//            }
//
//            // Calculate commodity averages for fallback
//            calculateCommodityAverages();
//
//            System.out.println("Building decision tree with " + mergedData.size() + " merged data points");
//            decisionTree = new DecisionTree();
//            decisionTree.buildTree(mergedData);
//
//            // Analyze the training data
//            analyzeTrainingData();
//
//            System.out.println("=== INITIALIZATION COMPLETE ===\n");
//
//        } catch (Exception e) {
//            System.err.println("Error initializing PredictionService: " + e.getMessage());
//            e.printStackTrace();
//            throw new RuntimeException("Failed to initialize PredictionService: " + e.getMessage(), e);
//        }
//    }
//
//    public double predictCropPrice(PredictionRequest request) {
//        try {
//            System.out.println("\n=== MAKING PREDICTION WITH REAL-TIME WEATHER ===");
//            System.out.println("Request: " + request.getCommodity() + ", " + request.getYear() + "-" + request.getMonth());
//            System.out.println("Current Weather - Temp: " + request.getTemperature() + "°C, " +
//                    "Humidity: " + request.getHumidity() + "%, " +
//                    "Precipitation: " + request.getPrecipitation() + "mm");
//
//            // Create input data with real-time weather
//            Map<String, Object> inputData = new HashMap<>();
//            inputData.put("Commodity", request.getCommodity());
//            inputData.put("Year", request.getYear());
//            inputData.put("Month", request.getMonth());
//            inputData.put("Temperature", request.getTemperature());
//            inputData.put("Humidity", request.getHumidity());
//            inputData.put("Precipitation", request.getPrecipitation());
//
//            System.out.println("Input data: " + inputData);
//
//            // Check if commodity exists in training data
//            boolean commodityExists = commodityAverages.containsKey(request.getCommodity());
//            System.out.println("Commodity exists in training data: " + commodityExists);
//
//            if (!commodityExists) {
//                System.out.println("Available commodities: " + commodityAverages.keySet());
//                // Use overall average with weather adjustment
//                double overallAvg = mergedData.stream()
//                        .mapToDouble(data -> ((Number) data.get("Price")).doubleValue())
//                        .average().orElse(100.0);
//                double adjustedPrice = adjustPriceForCurrentWeather(overallAvg, request);
//                System.out.println("Using weather-adjusted overall average: " + adjustedPrice);
//                return adjustedPrice;
//            }
//
//            // Try decision tree prediction
//            double treePrediction = decisionTree.predict(inputData);
//            System.out.println("Decision tree prediction: " + treePrediction);
//
//            // Get base commodity price
//            double commodityAvg = commodityAverages.get(request.getCommodity());
//            double monthlyAvg = commodityMonthlyAverages
//                    .getOrDefault(request.getCommodity(), new HashMap<>())
//                    .getOrDefault(request.getMonth(), commodityAvg);
//
//            System.out.println("Commodity average: " + commodityAvg);
//            System.out.println("Monthly average: " + monthlyAvg);
//
//            // Apply real-time weather adjustments
//            double weatherAdjustedPrice = adjustPriceForCurrentWeather(monthlyAvg, request);
//            System.out.println("Weather-adjusted price: " + weatherAdjustedPrice);
//
//            // Use hybrid approach: combine tree prediction with weather-adjusted price
//            double overallAvg = mergedData.stream()
//                    .mapToDouble(data -> ((Number) data.get("Price")).doubleValue())
//                    .average().orElse(100.0);
//
//            double finalPrediction;
//            if (Math.abs(treePrediction - overallAvg) < 10.0) {
//                // Tree prediction is too generic, use weather-adjusted commodity price
//                finalPrediction = weatherAdjustedPrice;
//                System.out.println("Using weather-adjusted commodity price: " + finalPrediction);
//            } else {
//                // Blend tree prediction with weather adjustment
//                finalPrediction = (treePrediction * 0.7) + (weatherAdjustedPrice * 0.3);
//                System.out.println("Using blended prediction: " + finalPrediction);
//            }
//
//            System.out.println("Final prediction: " + finalPrediction);
//            System.out.println("========================\n");
//
//            return Math.max(0, finalPrediction); // Ensure non-negative price
//
//        } catch (Exception e) {
//            System.err.println("Error in predictCropPrice: " + e.getMessage());
//            e.printStackTrace();
//
//            // Fallback to weather-adjusted commodity average
//            double fallback = commodityAverages.getOrDefault(request.getCommodity(), 100.0);
//            fallback = adjustPriceForCurrentWeather(fallback, request);
//            System.out.println("Using fallback prediction: " + fallback);
//            return fallback;
//        }
//    }
//
//    private double adjustPriceForCurrentWeather(double basePrice, PredictionRequest request) {
//        double temperature = request.getTemperature();
//        double humidity = request.getHumidity();
//        double precipitation = request.getPrecipitation();
//        String commodity = request.getCommodity().toLowerCase();
//
//        double adjustment = 1.0;
//
//        System.out.println("Applying weather adjustments for " + commodity);
//
//        // Commodity-specific weather adjustments based on current conditions
//        switch (commodity) {
//            case "carrot(local)":
//            case "carrot":
//                // Carrots prefer cooler weather (15-20°C) and moderate moisture
//                if (temperature > 30) {
//                    adjustment -= 0.15; // Hot weather reduces quality/supply
//                    System.out.println("Hot weather penalty: -15%");
//                } else if (temperature < 10) {
//                    adjustment -= 0.10; // Too cold also affects growth
//                    System.out.println("Cold weather penalty: -10%");
//                } else if (temperature >= 15 && temperature <= 25) {
//                    adjustment += 0.05; // Optimal temperature
//                    System.out.println("Optimal temperature bonus: +5%");
//                }
//
//                if (precipitation > 150) {
//                    adjustment += 0.08; // Good moisture helps growth
//                    System.out.println("Good moisture bonus: +8%");
//                } else if (precipitation < 20) {
//                    adjustment -= 0.12; // Drought stress
//                    System.out.println("Drought penalty: -12%");
//                }
//                break;
//
//            case "chilli dry":
//            case "chilli":
//                // Chillies prefer warm weather (25-35°C) and less moisture when drying
//                if (temperature >= 25 && temperature <= 35) {
//                    adjustment += 0.10; // Optimal temperature for drying
//                    System.out.println("Optimal drying temperature bonus: +10%");
//                } else if (temperature < 20) {
//                    adjustment -= 0.08; // Too cool for good drying
//                    System.out.println("Cool weather penalty: -8%");
//                }
//
//                if (precipitation > 100) {
//                    adjustment -= 0.15; // Too much rain bad for drying process
//                    System.out.println("High moisture penalty: -15%");
//                } else if (precipitation < 10 && humidity < 50) {
//                    adjustment += 0.12; // Perfect drying conditions
//                    System.out.println("Perfect drying conditions bonus: +12%");
//                }
//                break;
//
//            case "ginger":
//                // Ginger prefers warm, humid conditions (25-30°C, 70-80% humidity)
//                if (temperature >= 25 && temperature <= 30 && humidity >= 70) {
//                    adjustment += 0.15; // Optimal growing conditions
//                    System.out.println("Optimal growing conditions bonus: +15%");
//                } else if (temperature < 20) {
//                    adjustment -= 0.10; // Too cool
//                    System.out.println("Cool weather penalty: -10%");
//                } else if (temperature > 35) {
//                    adjustment -= 0.08; // Too hot
//                    System.out.println("Hot weather penalty: -8%");
//                }
//
//                if (precipitation < 50 && humidity < 60) {
//                    adjustment -= 0.12; // Needs adequate moisture
//                    System.out.println("Low moisture penalty: -12%");
//                } else if (precipitation >= 100 && precipitation <= 200) {
//                    adjustment += 0.08; // Good moisture levels
//                    System.out.println("Good moisture bonus: +8%");
//                }
//                break;
//
//            default:
//                // General adjustments for unknown commodities
//                if (temperature < 5 || temperature > 45) {
//                    adjustment -= 0.10; // Extreme temperatures generally bad
//                    System.out.println("Extreme temperature penalty: -10%");
//                }
//                if (precipitation > 250) {
//                    adjustment -= 0.08; // Excessive rain generally problematic
//                    System.out.println("Excessive rain penalty: -8%");
//                } else if (precipitation >= 50 && precipitation <= 150) {
//                    adjustment += 0.03; // Moderate rain generally good
//                    System.out.println("Moderate rain bonus: +3%");
//                }
//                break;
//        }
//
//        // Additional seasonal adjustments
//        int month = request.getMonth();
//        if (month >= 6 && month <= 9) { // Monsoon season in Nepal
//            if (precipitation > 200) {
//                adjustment -= 0.05; // Heavy monsoon can affect supply chains
//                System.out.println("Heavy monsoon penalty: -5%");
//            }
//        } else if (month >= 12 || month <= 2) { // Winter season
//            if (temperature < 10) {
//                adjustment += 0.03; // Winter scarcity can increase prices
//                System.out.println("Winter scarcity bonus: +3%");
//            }
//        }
//
//        double finalPrice = basePrice * adjustment;
//        System.out.println("Base price: " + basePrice + ", Adjustment factor: " + adjustment +
//                ", Final price: " + finalPrice);
//
//        return finalPrice;
//    }
//
//    // Keep existing methods for CSV loading and data processing
//    private void calculateCommodityAverages() {
//        commodityAverages = mergedData.stream()
//                .collect(Collectors.groupingBy(
//                        data -> (String) data.get("Commodity"),
//                        Collectors.averagingDouble(data -> ((Number) data.get("Price")).doubleValue())
//                ));
//
//        commodityMonthlyAverages = new HashMap<>();
//        for (Map<String, Object> data : mergedData) {
//            String commodity = (String) data.get("Commodity");
//            Integer month = (Integer) data.get("Month");
//            Double price = ((Number) data.get("Price")).doubleValue();
//
//            commodityMonthlyAverages
//                    .computeIfAbsent(commodity, k -> new HashMap<>())
//                    .merge(month, price, (existing, newPrice) -> (existing + newPrice) / 2);
//        }
//
//        System.out.println("Calculated averages for " + commodityAverages.size() + " commodities");
//    }
//
//    private void analyzeTrainingData() {
//        System.out.println("\n=== TRAINING DATA ANALYSIS ===");
//
//        Map<String, Long> commodityCounts = mergedData.stream()
//                .collect(Collectors.groupingBy(
//                        data -> (String) data.get("Commodity"),
//                        Collectors.counting()
//                ));
//
//        System.out.println("Commodity distribution:");
//        commodityCounts.forEach((commodity, count) ->
//                System.out.printf("  %s: %d records (avg price: %.2f)%n",
//                        commodity, count, commodityAverages.get(commodity)));
//
//        System.out.println("===============================\n");
//    }
//
//    // Keep existing CSV loading methods...
//    private List<Map<String, Object>> loadCommodityDataFromCSV() throws IOException {
//        List<Map<String, Object>> data = new ArrayList<>();
//        ClassPathResource resource = new ClassPathResource(COMMODITY_CSV_PATH);
//
//        try (InputStream inputStream = resource.getInputStream();
//             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
//
//            String headerLine = reader.readLine();
//            if (headerLine == null) {
//                throw new IOException("Commodity CSV file is empty");
//            }
//
//            String[] headers = headerLine.trim().split("\\s*,\\s*");
//            System.out.println("Commodity CSV Headers: " + Arrays.toString(headers));
//
//            String line;
//            int lineNum = 1;
//            while ((line = reader.readLine()) != null) {
//                lineNum++;
//                line = line.trim();
//                if (line.isEmpty()) continue;
//
//                String[] values = line.split("\\s*,\\s*");
//                if (values.length != headers.length) {
//                    System.err.println("Skipping malformed commodity line #" + lineNum + ": " + line);
//                    continue;
//                }
//
//                Map<String, Object> dataPoint = new HashMap<>();
//                try {
//                    for (int i = 0; i < headers.length; i++) {
//                        String header = headers[i].trim();
//                        String value = values[i].trim();
//
//                        switch (header) {
//                            case "Minimum":
//                            case "Maximum":
//                            case "Average":
//                                dataPoint.put(header, value.isEmpty() ? 0.0 : Double.parseDouble(value));
//                                break;
//                            case "Year":
//                            case "Month":
//                                dataPoint.put(header, value.isEmpty() ? 0 : Integer.parseInt(value));
//                                break;
//                            default:
//                                dataPoint.put(header, value);
//                                break;
//                        }
//                    }
//
//                    if (dataPoint.containsKey("Average")) {
//                        dataPoint.put("Price", dataPoint.get("Average"));
//                    }
//
//                    data.add(dataPoint);
//                } catch (Exception e) {
//                    System.err.println("Error processing commodity line #" + lineNum + ": " + e.getMessage());
//                }
//            }
//        }
//
//        System.out.println("Loaded " + data.size() + " commodity data points");
//        return data;
//    }
//
//    private List<Map<String, Object>> loadWeatherDataFromCSV() throws IOException {
//        List<Map<String, Object>> data = new ArrayList<>();
//        ClassPathResource resource = new ClassPathResource(WEATHER_CSV_PATH);
//
//        try (InputStream inputStream = resource.getInputStream();
//             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
//
//            String headerLine = reader.readLine();
//            if (headerLine == null) {
//                throw new IOException("Weather CSV file is empty");
//            }
//
//            String[] headers = headerLine.trim().split("\\s*,\\s*");
//            System.out.println("Weather CSV Headers: " + Arrays.toString(headers));
//
//            String line;
//            int lineNum = 1;
//            while ((line = reader.readLine()) != null) {
//                lineNum++;
//                line = line.trim();
//                if (line.isEmpty()) continue;
//
//                String[] values = line.split("\\s*,\\s*");
//                if (values.length != headers.length) {
//                    System.err.println("Skipping malformed weather line #" + lineNum + ": " + line);
//                    continue;
//                }
//
//                Map<String, Object> dataPoint = new HashMap<>();
//                try {
//                    for (int i = 0; i < headers.length; i++) {
//                        String header = headers[i].trim();
//                        String value = values[i].trim();
//
//                        switch (header) {
//                            case "temp":
//                            case "humidity":
//                            case "precipitation":
//                                dataPoint.put(header, value.isEmpty() ? 0.0 : Double.parseDouble(value));
//                                break;
//                            case "year":
//                            case "month":
//                                dataPoint.put(header, value.isEmpty() ? 0 : Integer.parseInt(value));
//                                break;
//                            default:
//                                dataPoint.put(header, value);
//                                break;
//                        }
//                    }
//                    data.add(dataPoint);
//                } catch (Exception e) {
//                    System.err.println("Error processing weather line #" + lineNum + ": " + e.getMessage());
//                }
//            }
//        }
//
//        System.out.println("Loaded " + data.size() + " weather data points");
//        return data;
//    }
//
//    private List<Map<String, Object>> mergeDatasets(List<Map<String, Object>> commodityData,
//                                                    List<Map<String, Object>> weatherData) {
//        List<Map<String, Object>> merged = new ArrayList<>();
//
//        Map<String, Map<String, Object>> weatherMap = new HashMap<>();
//        for (Map<String, Object> weather : weatherData) {
//            String key = weather.get("year") + "-" + weather.get("month");
//            weatherMap.put(key, weather);
//        }
//
//        for (Map<String, Object> commodity : commodityData) {
//            String key = commodity.get("Year") + "-" + commodity.get("Month");
//            Map<String, Object> weather = weatherMap.get(key);
//
//            if (weather != null) {
//                Map<String, Object> mergedPoint = new HashMap<>(commodity);
//                mergedPoint.put("Temperature", weather.get("temp"));
//                mergedPoint.put("Humidity", weather.get("humidity"));
//                mergedPoint.put("Precipitation", weather.get("precipitation"));
//
//                merged.add(mergedPoint);
//            }
//        }
//
//        System.out.println("Successfully merged " + merged.size() + " data points");
//        return merged;
//    }
//
//    public List<Map<String, Object>> getMergedData() {
//        return new ArrayList<>(mergedData);
//    }
//}
