package org.agro.agriculturesystem.controller;

import org.agro.agriculturesystem.service.MarketDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/market-data")
public class MarketDataAverageController {

    @Autowired
    private MarketDataService marketDataService;

    @PostMapping("/calculate-averages")
    public ResponseEntity<?> calculateAverages() {
        try {
            marketDataService.calculateAndStoreAverages();
            return ResponseEntity.ok().body("{\"message\": \"Averages calculated successfully\"}");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("{\"error\": \"Failed to calculate averages: " + e.getMessage() + "\"}");
        }
    }
}