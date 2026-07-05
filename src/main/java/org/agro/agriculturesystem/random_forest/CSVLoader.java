package org.agro.agriculturesystem.random_forest;

import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CSVLoader {

    // Expects columns in exactly this order (14 features + 1 label):
    // N,P,K,Soil_pH,Soil_Type,Organic_Carbon,Temperature,Humidity,Rainfall,
    // Wind_Speed,Altitude,Season,Irrigation_Type,Previous_Crop,Recommended_Crop
    //
    // Categorical columns (Soil_Type, Season, Irrigation_Type, Previous_Crop,
    // Recommended_Crop) must already be integer-coded per your mapping tables —
    // this loader does no string mapping, it just parses numbers.
    public static List<DataRecord> load(String resourcePath) throws IOException {
        List<DataRecord> records = new ArrayList<>();

        try (InputStream is = new ClassPathResource(resourcePath).getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

            String line = reader.readLine(); // header row, discard
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;

                String[] parts = line.split(",");
                if (parts.length != 15) {
                    System.err.println("[CSVLoader] Skipping malformed line " + lineNumber
                            + ": expected 15 columns, got " + parts.length);
                    continue;
                }

                try {
                    double[] features = new double[14];
                    for (int i = 0; i < 14; i++) {
                        features[i] = Double.parseDouble(parts[i].trim());
                    }
                    int label = Integer.parseInt(parts[14].trim());
                    records.add(new DataRecord(features, label));
                } catch (NumberFormatException e) {
                    System.err.println("[CSVLoader] Skipping unparseable line " + lineNumber + ": " + e.getMessage());
                }
            }
        }

        System.out.println("[CSVLoader] Loaded " + records.size() + " training records from " + resourcePath);
        return records;
    }
}