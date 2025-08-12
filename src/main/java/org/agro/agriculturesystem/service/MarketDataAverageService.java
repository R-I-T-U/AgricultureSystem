package org.agro.agriculturesystem.service;

import org.agro.agriculturesystem.model.GuideCategory;
import org.agro.agriculturesystem.model.MarketData;
import org.agro.agriculturesystem.model.MarketDataAverage;
import org.agro.agriculturesystem.repository.MarketDataRepository;
import org.agro.agriculturesystem.repository.MarketDataAverageRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MarketDataAverageService {

    @Autowired
    private MarketDataRepository marketDataRepository;

    @Autowired
    private MarketDataAverageRepo marketDataAverageRepository;

    @Transactional
    public void calculateAndStoreAverages() {
        // 1. Get all market data grouped by commodity and month/year of lastUpdated
        Map<String, Map<YearMonth, List<MarketData>>> groupedData = marketDataRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        MarketData::getCommodity,
                        Collectors.groupingBy(md -> YearMonth.from(md.getLastUpdated()))
                ));

        List<MarketDataAverage> averages = new ArrayList<>();

        // 2. Calculate average for each group
        groupedData.forEach((commodity, monthlyData) -> {
            monthlyData.forEach((yearMonth, dataList) -> {
                double average = dataList.stream()
                        .mapToDouble(MarketData::getCurrentPrice)
                        .average()
                        .orElse(0.0);

                MarketDataAverage avg = new MarketDataAverage();
                avg.setCommodity(commodity);
                avg.setAveragePrice(average);
                avg.setMonth(yearMonth.getMonthValue());
                avg.setYear(yearMonth.getYear());
                avg.setCalculationDate(LocalDate.now());

                averages.add(avg);
            });
        });

        // 3. Save all averages
        marketDataAverageRepository.saveAll(averages);

        // 4. Delete the original data (truncate)
        marketDataRepository.deleteAll();
    }

    public List<MarketDataAverage> getAllData() {
        return marketDataAverageRepository.findAll();
    }


}