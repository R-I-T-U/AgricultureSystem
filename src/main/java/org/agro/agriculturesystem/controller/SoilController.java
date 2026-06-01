package org.agro.agriculturesystem.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/soil")
public class SoilController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> getSoil(
            @RequestParam double lat,
            @RequestParam double lon) {

        double[] offsets = {0.0, 0.005, -0.005, 0.01, -0.01, 0.02, -0.02};

        for (double dLat : offsets) {
            for (double dLon : offsets) {
                if (dLat == 0 && dLon != 0) continue;
                try {
                    Map<String, Object> result = fetchSoilFromNARC(lat + dLat, lon + dLon);
                    if (result != null) {
                        result.put("source",     "narc");
                        result.put("offsetUsed", dLat + "," + dLon);
                        return ResponseEntity.ok(result);
                    }
                } catch (Exception ignored) {}
            }
        }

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

        if (soil.containsKey("result") || !soil.containsKey("ph")) {
            return null;
        }

        // ── N: total nitrogen % → available nitrogen ppm (mg/kg) ──────────
        // ~2% of total N is plant-available
        double totalNPercent = parseValue(soil.get("total_nitrogen")); // e.g. 0.08
        double availableN    = totalNPercent * 10000 * 0.02;           // e.g. ~16 ppm

        // ── P: P₂O₅ kg/ha → elemental P ppm ───────────────────────────────
        // P₂O₅ → P: × 0.4364 | kg/ha → ppm: ÷ 2
        double p2o5       = parseValue(soil.get("p2o5"));              // e.g. 38.9
        double availableP = (p2o5 * 0.4364) / 2.0;                    // e.g. ~8.5 ppm

        // ── K: kg/ha → ppm ─────────────────────────────────────────────────
        double kgHa       = parseValue(soil.get("potassium"));         // e.g. 198.02
        double availableK = kgHa / 2.0;                                // e.g. ~99 ppm

        // ── pH: unitless ────────────────────────────────────────────────────
        double ph = parseValue(soil.get("ph"));                        // e.g. 7.69

        // ── Organic Carbon: organic_matter % → organic carbon % ────────────
        // Organic matter → organic carbon: ÷ 1.724 (Van Bemmelen factor)
        double organicMatter = parseValue(soil.get("organic_matter")); // e.g. 1.67 %
        double organicCarbon = organicMatter / 1.724;                  // e.g. ~0.97 %

        // ── Soil Type: map NARC parentsoil → dataset Soil_Type ─────────────
        String parentSoil = soil.getOrDefault("parentsoil", "").toString();
        String soilType   = mapSoilType(parentSoil);                   // e.g. "Loamy"

        Map<String, Object> result = new HashMap<>();

        // Soil nutrients
        result.put("N",              (long) Math.round(availableN));   // ppm
        result.put("P",              (long) Math.round(availableP));   // ppm
        result.put("K",              (long) Math.round(availableK));   // ppm
        result.put("Soil_pH",        ph);                              // 0–14
        result.put("Organic_Carbon", Math.round(organicCarbon * 100.0) / 100.0); // 2 decimals

        // Soil characteristics
        result.put("Soil_Type",      soilType);                        // Sandy/Clay/Loamy/Silt
        result.put("Soil_Moisture",  null);                            // not available from NARC

        // Location info
        result.put("district",       soil.getOrDefault("district", "Unknown"));
        result.put("province",       soil.getOrDefault("province", "Unknown"));
        result.put("elevation",      extractElevation(soil));          // metres

        return result;
    }

    // ── Map NARC parentsoil description → dataset Soil_Type ────────────────
    private String mapSoilType(String parentSoil) {
        if (parentSoil == null || parentSoil.isBlank()) return "Loamy";

        String s = parentSoil.toLowerCase();

        if (s.contains("sand"))                          return "Sandy";
        if (s.contains("clay"))                          return "Clay";
        if (s.contains("silt") || s.contains("silty"))  return "Silt";
        if (s.contains("loam"))                          return "Loamy";
        if (s.contains("fluvial") || s.contains("alluvial")) return "Loamy"; // most Nepal fluvial soils are loamy
        if (s.contains("gravell"))                       return "Sandy";
        if (s.contains("peat") || s.contains("organic")) return "Loamy";

        return "Loamy"; // safe default for Nepal
    }

    // ── Extract elevation from nested coord object ──────────────────────────
    private Object extractElevation(Map<String, Object> soil) {
        try {
            Object coord = soil.get("coord");
            if (coord instanceof Map) {
                Object elev = ((Map<?, ?>) coord).get("elevation");
                if (elev != null) return elev;
            }
        } catch (Exception ignored) {}
        return null;
    }

    private double parseValue(Object value) {
        if (value == null) return 0.0;
        try {
            return Double.parseDouble(value.toString().replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            System.err.println("parseValue failed for: " + value);
            return 0.0;
        }
    }

    private Map<String, Object> fallbackSoil(String reason) {
        Map<String, Object> fb = new HashMap<>();
        fb.put("N",              20L);      // ppm
        fb.put("P",              10L);      // ppm
        fb.put("K",              100L);     // ppm
        fb.put("Soil_pH",        6.5);
        fb.put("Organic_Carbon", 1.0);      // % typical Nepal
        fb.put("Soil_Type",      "Loamy");  // most common in Nepal Terai
        fb.put("Soil_Moisture",  null);
        fb.put("district",       "Unknown");
        fb.put("province",       "Unknown");
        fb.put("elevation",      null);
        fb.put("source",         "fallback");
        fb.put("note",           reason);
        return fb;
    }
}