package org.agro.agriculturesystem.controller;

import org.agro.agriculturesystem.model.ForumTopics;
import org.agro.agriculturesystem.model.MarketDataAverage;
import org.agro.agriculturesystem.service.MarketDataAverageService;
import org.agro.agriculturesystem.service.MarketDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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