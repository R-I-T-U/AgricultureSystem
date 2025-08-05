package org.agro.agriculturesystem.controller;

import org.agro.agriculturesystem.dto.MarketDataDTO;
import org.agro.agriculturesystem.service.MarketDataService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/market-data")
public class MarketDataController {
    private final MarketDataService marketDataService;

    public MarketDataController(MarketDataService marketDataService) {
        this.marketDataService = marketDataService;
    }

    @PostMapping
    public ResponseEntity<MarketDataDTO> createMarketData(@RequestBody MarketDataDTO marketDataDto) {
        MarketDataDTO createdMarketData = marketDataService.createMarketData(marketDataDto);
        return new ResponseEntity<>(createdMarketData, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MarketDataDTO> getMarketDataById(@PathVariable Long id) {
        MarketDataDTO marketDataDto = marketDataService.getMarketDataById(id);
        return ResponseEntity.ok(marketDataDto);
    }

    @GetMapping
    public ResponseEntity<List<MarketDataDTO>> getAllMarketData() {
        List<MarketDataDTO> marketDataList = marketDataService.getAllMarketData();
        return ResponseEntity.ok(marketDataList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MarketDataDTO> updateMarketData(
            @PathVariable Long id,
            @RequestBody MarketDataDTO marketDataDto) {
        MarketDataDTO updatedMarketData = marketDataService.updateMarketData(id, marketDataDto);
        return ResponseEntity.ok(updatedMarketData);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMarketData(@PathVariable Long id) {
        marketDataService.deleteMarketData(id);
        return ResponseEntity.noContent().build();
    }
}