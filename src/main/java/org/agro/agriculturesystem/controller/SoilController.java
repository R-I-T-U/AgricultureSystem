package org.agro.agriculturesystem.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
@RestController
@RequestMapping("/api/soil")
public class SoilController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> getSoil(
            @RequestParam double lat,
            @RequestParam double lon) {

        // Try the exact point first, then spiral outward to find nearest cropland pixel
        double[] offsets = {0.0, 0.005, -0.005, 0.01, -0.01, 0.02, -0.02};

        for (double dLat : offsets) {
            for (double dLon : offsets) {
                if (dLat == 0 && dLon != 0) continue; // avoid too many diagonal tries
                try {
                    Map<String, Object> result = fetchSoilFromNARC(lat + dLat, lon + dLon);
                    if (result != null) {
                        result.put("source", "narc");
                        result.put("offsetUsed", dLat + "," + dLon); // for debugging
                        return ResponseEntity.ok(result);
                    }
                } catch (Exception ignored) {}
            }
        }

        // All offsets failed — return regional fallback for Nepal
        System.out.println("All NARC offsets failed, using fallback for: " + lat + "," + lon);
        return ResponseEntity.ok(fallbackSoil("No cropland found near coordinates"));
    }

    private Map<String, Object> fetchSoilFromNARC(double lat, double lon) throws Exception {
        String url = "https://soil.narc.gov.np/soil/api/?lat=" + lat + "&lon=" + lon;
        RestTemplate rest = new RestTemplate();
        String raw = rest.getForObject(url, String.class);
        System.out.println("NARC [" + lat + "," + lon + "]: " + raw);

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> soil = mapper.readValue(raw, Map.class);

        // NARC returns {"result": "Please select the crop land"} for non-cropland pixels
        if (soil.containsKey("result") || !soil.containsKey("ph")) {
            return null; // signal to try next offset
        }

        double nitrogenPercent = parseValue(soil.get("total_nitrogen")); // "0.08 %"
        double phosphorus      = parseValue(soil.get("p2o5"));           // "38.9 kg/ha"
        double potassium       = parseValue(soil.get("potassium"));      // "198.02 kg/ha"
        double ph              = parseValue(soil.get("ph"));             // "7.69 "

        Map<String, Object> result = new HashMap<>();
        result.put("N",   Math.round(nitrogenPercent * 10000)); // % → ppm
        result.put("P",   phosphorus);
        result.put("K",   potassium);
        result.put("pH",  ph);
        result.put("district", soil.getOrDefault("district", "Unknown"));
        result.put("province", soil.getOrDefault("province", "Unknown"));
        return result;
    }

    private double parseValue(Object value) {
        if (value == null) return 0.0;
        return Double.parseDouble(
                value.toString().replaceAll("[^0-9.]", "")
        );
    }

    private Map<String, Object> fallbackSoil(String reason) {
        Map<String, Object> fb = new HashMap<>();
        fb.put("N",      80);
        fb.put("P",      40.0);
        fb.put("K",      200.0);
        fb.put("pH",     6.5);
        fb.put("source", "fallback");
        fb.put("note",   reason);
        return fb;
    }
}