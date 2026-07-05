package org.agro.agriculturesystem.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.agro.agriculturesystem.model.SoilData;
import org.agro.agriculturesystem.repository.SoilDataRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/soil")
public class SoilController {

    // ── Search grid: exact point + rings at ±0.01° and ±0.02° (~1.1km / ~2.2km). ──
    private static final double[] OFFSETS = {0.0, 0.01, -0.01, 0.02, -0.02};

    // ── DB cache TTL — survives app restarts and is shared across all users. ──
    private static final long CACHE_TTL_MS = 24L * 60 * 60 * 1000; // 24h

    // ── Global cooldown if NARC starts throwing 429s. This one stays in
    //    memory on purpose — it's just short-term rate-limit protection,
    //    not data worth persisting, and resetting it on restart is fine. ──
    private static final long BACKOFF_MS = 5 * 60 * 1000; // 5 min
    private final AtomicLong blockedUntil = new AtomicLong(0);

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    private final SoilDataRepo cacheRepository;

    @Autowired
    public SoilController(SoilDataRepo cacheRepository) {
        this.cacheRepository = cacheRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getSoil(
            @RequestParam double lat,
            @RequestParam double lon) {

        String gridKey = gridKey(lat, lon);
        System.out.println("[SOIL] Request received: lat=" + lat + " lon=" + lon + " (gridKey=" + gridKey + ")");

        Optional<SoilData> cached = cacheRepository.findByGridKey(gridKey);
        if (cached.isPresent() && !cached.get().isExpired()) {
            SoilData entry = cached.get();
            if (entry.getDataJson() != null) {
                System.out.println("[SOIL] DB cache HIT (data) for " + gridKey);
                try {
                    Map<String, Object> result = mapper.readValue(entry.getDataJson(), Map.class);
                    result.put("source", "narc-cache");
                    return ResponseEntity.ok(result);
                } catch (Exception e) {
                    System.out.println("[SOIL] Failed to parse cached JSON for " + gridKey + ", refetching: " + e.getMessage());
                    // fall through and re-fetch as if there was no cache
                }
            } else {
                System.out.println("[SOIL] DB cache HIT (confirmed no-data) for " + gridKey);
                return noDataResponse();
            }
        }

        if (System.currentTimeMillis() < blockedUntil.get()) {
            long secondsLeft = (blockedUntil.get() - System.currentTimeMillis()) / 1000;
            System.out.println("[SOIL] In backoff cooldown (" + secondsLeft + "s left) — skipping NARC call for " + gridKey);
            return noDataResponse();
        }

        // ── 5x5 grid (±0.01° and ±0.02° rings, ~2.8km diagonal reach). ──
        // Max 21 requests (25 combos minus 4 skipped dLat=0/dLon!=0 dupes),
        // instead of the old 43 — still catches cropland further outside
        // the exact pin, which a tighter grid could miss.
        int attempt = 0;
        for (double dLat : OFFSETS) {
            for (double dLon : OFFSETS) {
                if (dLat == 0 && dLon != 0) continue;
                attempt++;
                double tryLat = lat + dLat;
                double tryLon = lon + dLon;
                System.out.println("[SOIL] Attempt " + attempt + "/21 → NARC lookup at [" + tryLat + "," + tryLon + "] (offset " + dLat + "," + dLon + ")");
                try {
                    Map<String, Object> result = fetchSoilFromNARC(tryLat, tryLon);
                    if (result != null) {
                        System.out.println("[SOIL] SUCCESS on attempt " + attempt + " — data found at [" + tryLat + "," + tryLon + "]");
                        result.put("offsetUsed", dLat + "," + dLon);
                        saveCache(gridKey, result);
                        result.put("source", "narc");
                        return ResponseEntity.ok(result);
                    } else {
                        System.out.println("[SOIL] No cropland data at [" + tryLat + "," + tryLon + "] — trying next offset");
                    }
                } catch (HttpClientErrorException.TooManyRequests e) {
                    System.out.println("[SOIL] NARC returned 429 Too Many Requests on attempt " + attempt + " — entering " + (BACKOFF_MS / 1000) + "s cooldown, aborting grid walk");
                    blockedUntil.set(System.currentTimeMillis() + BACKOFF_MS);
                    return noDataResponse();
                } catch (Exception e) {
                    System.out.println("[SOIL] Request failed at [" + tryLat + "," + tryLon + "]: " + e.getMessage());
                }
            }
        }

        System.out.println("[SOIL] Exhausted grid (" + attempt + " attempts) — no data found for " + gridKey + ", caching as confirmed no-data");
        saveCache(gridKey, null);
        return noDataResponse();
    }

    // Insert-or-update the cache row for a grid cell.
    private void saveCache(String gridKey, Map<String, Object> data) {
        try {
            String json = data != null ? mapper.writeValueAsString(data) : null;
            long expiresAt = System.currentTimeMillis() + CACHE_TTL_MS;

            SoilData entry = cacheRepository.findByGridKey(gridKey)
                    .orElse(new SoilData(gridKey, null, 0));
            entry.setGridKey(gridKey);
            entry.setDataJson(json);
            entry.setExpiresAt(expiresAt);
            cacheRepository.save(entry);
            System.out.println("[SOIL] Cached " + (data != null ? "data" : "no-data") + " for " + gridKey + " (expires in 24h)");
        } catch (Exception e) {
            System.out.println("[SOIL] Failed to write cache for " + gridKey + ": " + e.getMessage());
        }
    }

    // Distinct from a real outage (503) — this tells the frontend
    // "we asked NARC, it has nothing here, let the user pick a point."
    private ResponseEntity<Map<String, Object>> noDataResponse() {
        Map<String, Object> body = new HashMap<>();
        body.put("source", "none");
        body.put("needsManualLocation", true);
        body.put("message", "No NARC soil data at this location. This is common in urban areas — " +
                "please enter coordinates for your actual plot, or fill soil values manually.");
        return ResponseEntity.ok(body); // 200, not 503 — this is a known/expected outcome
    }

    private String gridKey(double lat, double lon) {
        double rLat = Math.round(lat * 100.0) / 100.0;
        double rLon = Math.round(lon * 100.0) / 100.0;
        return rLat + "," + rLon;
    }

    private Map<String, Object> fetchSoilFromNARC(double lat, double lon) throws Exception {
        String url = "https://soil.narc.gov.np/soil/api/?lat=" + lat + "&lon=" + lon;
        String raw = rest.getForObject(url, String.class);
        System.out.println("[SOIL] NARC raw response [" + lat + "," + lon + "]: " + raw);

        Map<String, Object> soil = mapper.readValue(raw, Map.class);

        if (soil.containsKey("result") || !soil.containsKey("ph")) {
            return null;
        }

        double totalNPercent = parseValue(soil.get("total_nitrogen"));
        double availableN    = totalNPercent * 10000 * 0.02;

        double p2o5       = parseValue(soil.get("p2o5"));
        double availableP = (p2o5 * 0.4364) / 2.0;

        double kgHa       = parseValue(soil.get("potassium"));
        double availableK = kgHa / 2.0;

        double ph = parseValue(soil.get("ph"));

        double organicMatter = parseValue(soil.get("organic_matter"));
        double organicCarbon = organicMatter / 1.724;

        String parentSoil = soil.getOrDefault("parentsoil", "").toString();
        String soilType   = mapSoilType(parentSoil);

        Map<String, Object> result = new HashMap<>();
        result.put("N",              (long) Math.round(availableN));
        result.put("P",              (long) Math.round(availableP));
        result.put("K",              (long) Math.round(availableK));
        result.put("Soil_pH",        ph);
        result.put("Organic_Carbon", Math.round(organicCarbon * 100.0) / 100.0);
        result.put("Soil_Type",      soilType);
        result.put("Soil_Moisture",  null);
        result.put("district",       soil.getOrDefault("district", "Unknown"));
        result.put("province",       soil.getOrDefault("province", "Unknown"));
        result.put("elevation",      extractElevation(soil));

        return result;
    }

    private String mapSoilType(String parentSoil) {
        if (parentSoil == null || parentSoil.isBlank()) return "Loamy";
        String s = parentSoil.toLowerCase();
        if (s.contains("sand"))                          return "Sandy";
        if (s.contains("clay"))                          return "Clay";
        if (s.contains("silt") || s.contains("silty"))  return "Silt";
        if (s.contains("loam"))                          return "Loamy";
        if (s.contains("fluvial") || s.contains("alluvial")) return "Loamy";
        if (s.contains("gravell"))                       return "Sandy";
        if (s.contains("peat") || s.contains("organic")) return "Loamy";
        return "Loamy";
    }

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
}