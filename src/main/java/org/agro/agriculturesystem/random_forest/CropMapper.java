package org.agro.agriculturesystem.random_forest;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class CropMapper {

    private final Map<Integer, String> codeToCrop = new HashMap<>();
    private final Map<String, Integer> cropToCode = new HashMap<>();

    public CropMapper() {

        // Recommended_Crop Mapping

        codeToCrop.put(0, "Barley");
        codeToCrop.put(1, "Cotton");
        codeToCrop.put(2, "Maize");
        codeToCrop.put(3, "Millet");
        codeToCrop.put(4, "Potato");
        codeToCrop.put(5, "Pulses");
        codeToCrop.put(6, "Rice");
        codeToCrop.put(7, "Sugarcane");
        codeToCrop.put(8, "Tomato");
        codeToCrop.put(9, "Wheat");

        // Reverse Mapping

        cropToCode.put("Barley", 0);
        cropToCode.put("Cotton", 1);
        cropToCode.put("Maize", 2);
        cropToCode.put("Millet", 3);
        cropToCode.put("Potato", 4);
        cropToCode.put("Pulses", 5);
        cropToCode.put("Rice", 6);
        cropToCode.put("Sugarcane", 7);
        cropToCode.put("Tomato", 8);
        cropToCode.put("Wheat", 9);
    }

    public String getCropName(int code) {
        return codeToCrop.getOrDefault(code, "Unknown Crop");
    }

    public int getCropCode(String cropName) {
        return cropToCode.getOrDefault(cropName, -1);
    }

    public Map<Integer, String> getAllCropMappings() {
        return codeToCrop;
    }
}
