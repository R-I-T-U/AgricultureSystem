package org.agro.agriculturesystem.marketforecast;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class MarketForecastController {

    private final CropPriceRepository cropPriceRepository;
    private final DecisionTreeService decisionTreeService;

    @GetMapping("/marketForecast")
    public String marketForecastPage(Model model) {
        List<String> crops = cropPriceRepository.findDistinctCrops();
        if (crops.isEmpty()) {
            model.addAttribute("error", "No crops available");
            return "market-forecast";
        }

        model.addAttribute("crops", crops);

        String defaultCrop = crops.contains("potato") ? "potato" : crops.get(0);
        List<String> markets = cropPriceRepository.findDistinctMarketsByCrop(defaultCrop);

        if (markets.isEmpty()) {
            model.addAttribute("error", "No markets available for " + defaultCrop);
            return "market-forecast";
        }

        model.addAttribute("markets", markets);

        List<CropPriceData> recentData = cropPriceRepository.findByCropAndMarketAndDateRange(
                defaultCrop,
                markets.get(0),
                LocalDate.now().minusMonths(3),
                LocalDate.now());

        model.addAttribute("recentData", recentData);
        model.addAttribute("selectedCrop", defaultCrop);
        model.addAttribute("selectedMarket", markets.get(0));

        return "market-forecast";
    }

    @GetMapping("/api/forecast")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getForecast(
            @RequestParam String crop,
            @RequestParam String market,
            @RequestParam(defaultValue = "6") int months) {

        List<Map<String, Object>> forecast = decisionTreeService.forecastCropPrice(crop, market, months);
        return ResponseEntity.ok(forecast);
    }

    @GetMapping("/api/crops")
    @ResponseBody
    public ResponseEntity<List<String>> getCrops() {
        List<String> crops = cropPriceRepository.findDistinctCrops();
        return ResponseEntity.ok(crops);
    }

    @GetMapping("/api/markets")
    @ResponseBody
    public ResponseEntity<List<String>> getMarkets(@RequestParam String crop) {
        List<String> markets = cropPriceRepository.findDistinctMarketsByCrop(crop);
        return ResponseEntity.ok(markets);
    }

    @GetMapping("/api/historical")
    @ResponseBody
    public ResponseEntity<List<CropPriceData>> getHistoricalData(
            @RequestParam String crop,
            @RequestParam String market,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {

        if (startDate == null) {
            startDate = LocalDate.now().minusYears(1);
        }

        if (endDate == null) {
            endDate = LocalDate.now();
        }

        List<CropPriceData> historicalData = cropPriceRepository.findByCropAndMarketAndDateRange(
                crop, market, startDate, endDate);

        return ResponseEntity.ok(historicalData);
    }
}