package org.agro.agriculturesystem.decision;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PredictionService {

    private DecisionTree decisionTree;
    private List<Map<String, Object>> historicalData;

    @PostConstruct
    public void init() {
        // Initialize with mock historical data
        historicalData = generateMockHistoricalData();

        // Build the decision tree
        decisionTree = new DecisionTree();
        decisionTree.buildTree(historicalData);
    }

    public double predictCropPrice(PredictionRequest request) {
        // Convert request to a format that can be used by the decision tree
        Map<String, Object> inputData = new HashMap<>();
        inputData.put("cropType", request.getCropType());
        inputData.put("season", request.getSeason());
        inputData.put("region", request.getRegion());
        inputData.put("rainfall", request.getRainfall());
        inputData.put("temperature", request.getTemperature());
        inputData.put("soilType", request.getSoilType());

        // Use the decision tree to predict the price
        return decisionTree.predict(inputData);
    }

    private List<Map<String, Object>> generateMockHistoricalData() {
        List<Map<String, Object>> data = new ArrayList<>();

        // Rice data
        addDataPoint(data, "rice", "summer", "north", 800, 30, "loamy", 35.50);
        addDataPoint(data, "rice", "rainy", "north", 1200, 28, "loamy", 32.75);
        addDataPoint(data, "rice", "winter", "north", 400, 18, "loamy", 38.20);
        addDataPoint(data, "rice", "summer", "south", 750, 32, "clay", 34.80);
        addDataPoint(data, "rice", "rainy", "south", 1300, 29, "clay", 31.90);
        addDataPoint(data, "rice", "winter", "south", 350, 22, "clay", 37.50);
        addDataPoint(data, "rice", "summer", "east", 820, 31, "silt", 36.10);
        addDataPoint(data, "rice", "rainy", "east", 1250, 27, "silt", 33.40);
        addDataPoint(data, "rice", "winter", "east", 380, 19, "silt", 39.00);

        // Wheat data
        addDataPoint(data, "wheat", "winter", "north", 300, 15, "loamy", 24.50);
        addDataPoint(data, "wheat", "winter", "central", 250, 16, "clay", 23.75);
        addDataPoint(data, "wheat", "winter", "south", 200, 18, "sandy", 25.20);
        addDataPoint(data, "wheat", "winter", "east", 320, 14, "loamy", 24.80);
        addDataPoint(data, "wheat", "winter", "west", 280, 15, "silt", 23.90);

        // Maize data
        addDataPoint(data, "maize", "summer", "north", 600, 28, "loamy", 18.50);
        addDataPoint(data, "maize", "rainy", "north", 900, 26, "loamy", 17.75);
        addDataPoint(data, "maize", "summer", "south", 550, 30, "sandy", 19.20);
        addDataPoint(data, "maize", "rainy", "south", 950, 27, "sandy", 18.80);
        addDataPoint(data, "maize", "summer", "west", 580, 29, "clay", 18.90);

        // Potato data
        addDataPoint(data, "potato", "winter", "north", 350, 12, "loamy", 15.50);
        addDataPoint(data, "potato", "winter", "central", 300, 14, "sandy", 14.75);
        addDataPoint(data, "potato", "winter", "south", 250, 16, "loamy", 16.20);
        addDataPoint(data, "potato", "winter", "east", 370, 11, "clay", 15.80);
        addDataPoint(data, "potato", "winter", "west", 320, 13, "loamy", 14.90);

        // Tomato data
        addDataPoint(data, "tomato", "summer", "north", 500, 26, "loamy", 28.50);
        addDataPoint(data, "tomato", "rainy", "north", 700, 24, "clay", 26.75);
        addDataPoint(data, "tomato", "summer", "south", 480, 28, "sandy", 29.20);
        addDataPoint(data, "tomato", "rainy", "south", 720, 25, "loamy", 27.80);
        addDataPoint(data, "tomato", "summer", "west", 520, 27, "silt", 28.90);

        // Add more variations
        addDataPoint(data, "rice", "summer", "west", 780, 30, "sandy", 34.20);
        addDataPoint(data, "wheat", "winter", "central", 270, 17, "silt", 24.10);
        addDataPoint(data, "maize", "rainy", "east", 920, 25, "clay", 18.30);
        addDataPoint(data, "potato", "winter", "central", 330, 13, "silt", 15.10);
        addDataPoint(data, "tomato", "summer", "central", 510, 27, "clay", 28.70);

        return data;
    }

    private void addDataPoint(List<Map<String, Object>> data, String cropType, String season,
                              String region, double rainfall, double temperature,
                              String soilType, double price) {
        Map<String, Object> dataPoint = new HashMap<>();
        dataPoint.put("cropType", cropType);
        dataPoint.put("season", season);
        dataPoint.put("region", region);
        dataPoint.put("rainfall", rainfall);
        dataPoint.put("temperature", temperature);
        dataPoint.put("soilType", soilType);
        dataPoint.put("price", price);
        data.add(dataPoint);
    }
}