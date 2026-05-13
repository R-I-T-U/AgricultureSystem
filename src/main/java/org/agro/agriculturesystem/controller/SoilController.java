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
    public Map<String, Object> getSoil(
            @RequestParam double lat,
            @RequestParam double lon) throws Exception {

        String url = "https://soil.narc.gov.np/soil/api/?lat=" + lat + "&lon=" + lon;

        RestTemplate rest = new RestTemplate();
        String raw = rest.getForObject(url, String.class);

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> soil = mapper.readValue(raw, Map.class);

        // 🔥 Remove units before parsing
        double nitrogenPercent = parseValue(soil.get("total_nitrogen"));
        double phosphorus = parseValue(soil.get("p2o5"));
        double potassium = parseValue(soil.get("potassium"));
        double ph = parseValue(soil.get("ph"));

        double nitrogenPPM = nitrogenPercent * 10000;

        Map<String, Object> result = new HashMap<>();
        result.put("N", Math.round(nitrogenPPM));
        result.put("P", phosphorus);
        result.put("K", potassium);
        result.put("pH", ph);

        return result;
    }

    private double parseValue(Object value) {
        return Double.parseDouble(
                value.toString()
                        .replaceAll("[^0-9.]", "")  // remove %, kg/ha, spaces
        );
    }
}