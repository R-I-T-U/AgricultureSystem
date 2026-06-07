package org.agro.agriculturesystem.random_forest;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class FeatureMapper {

    private final Map<String, Integer> soilTypeMap = new HashMap<>();
    private final Map<String, Integer> seasonMap = new HashMap<>();
    private final Map<String, Integer> irrigationMap = new HashMap<>();
    private final Map<String, Integer> previousCropMap = new HashMap<>();

    public FeatureMapper() {

        // Soil_Type
        soilTypeMap.put("Clay", 0);
        soilTypeMap.put("Loamy", 1);
        soilTypeMap.put("Sandy", 2);
        soilTypeMap.put("Silt", 3);

        // Season
        seasonMap.put("Monsoon", 0);
        seasonMap.put("Summer", 1);
        seasonMap.put("Winter", 2);

        // Irrigation_Type
        irrigationMap.put("Canal", 0);
        irrigationMap.put("Drip", 1);
        irrigationMap.put("Rainfed", 2);
        irrigationMap.put("Sprinkler", 3);

        // Previous_Crop
        previousCropMap.put("Cotton", 0);
        previousCropMap.put("Maize", 1);
        previousCropMap.put("Pulses", 2);
        previousCropMap.put("Rice", 3);
        previousCropMap.put("Vegetables", 4);
        previousCropMap.put("Wheat", 5);
    }

    public int getSoilTypeCode(String soilType) {
        return soilTypeMap.getOrDefault(soilType, -1);
    }

    public int getSeasonCode(String season) {
        return seasonMap.getOrDefault(season, -1);
    }

    public int getIrrigationCode(String irrigationType) {
        return irrigationMap.getOrDefault(irrigationType, -1);
    }

    public int getPreviousCropCode(String previousCrop) {
        return previousCropMap.getOrDefault(previousCrop, -1);
    }
}
