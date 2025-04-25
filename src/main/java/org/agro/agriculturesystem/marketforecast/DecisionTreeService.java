package org.agro.agriculturesystem.marketforecast;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DecisionTreeService {

    private final CropPriceRepository cropPriceRepository;

    public List<Map<String, Object>> forecastCropPrice(String crop, String market, int months) {
        try {
            // Get historical data
            List<CropPriceData> historicalData = cropPriceRepository.findByCropAndMarketOrderByDateAsc(crop, market);

            if (historicalData.isEmpty()) {
                throw new RuntimeException("No historical data available for " + crop + " in " + market);
            }

            // Prepare training data
            // Features: month, rainfall, temperature, humidity, productionVolume, demandIndex, fuelPrice, previousMonthPrice, previousYearPrice
            double[][] X = new double[historicalData.size()][9];
            double[] y = new double[historicalData.size()];

            for (int i = 0; i < historicalData.size(); i++) {
                CropPriceData data = historicalData.get(i);
                X[i][0] = data.getMonth();
                X[i][1] = data.getRainfall();
                X[i][2] = data.getTemperature();
                X[i][3] = data.getHumidity();
                X[i][4] = data.getProductionVolume();
                X[i][5] = data.getDemandIndex();
                X[i][6] = data.getFuelPrice();
                X[i][7] = data.getPreviousMonthPrice();
                X[i][8] = data.getPreviousYearPrice();

                y[i] = data.getPrice();
            }

            // Train the model
            DecisionTreeRegressor model = new DecisionTreeRegressor(5, 5, 0.01);
            model.fit(X, y);

            // Generate forecast
            List<Map<String, Object>> forecast = new ArrayList<>();
            LocalDate currentDate = LocalDate.now();
            CropPriceData lastData = historicalData.get(historicalData.size() - 1);

            for (int i = 1; i <= months; i++) {
                LocalDate forecastDate = currentDate.plusMonths(i);

                // Create features for prediction
                double[] features = new double[9];
                features[0] = forecastDate.getMonthValue();

                // Use seasonal patterns for weather data
                features[1] = getSeasonalRainfall(forecastDate.getMonth());
                features[2] = getSeasonalTemperature(forecastDate.getMonth());
                features[3] = getSeasonalHumidity(forecastDate.getMonth());

                // Estimate production volume (could be improved with actual seasonal data)
                features[4] = lastData.getProductionVolume() * (1 + (Math.random() * 0.1 - 0.05));

                // Demand index varies by month
                features[5] = getSeasonalDemandIndex(crop, forecastDate.getMonth());

                // Assume slight increase in fuel price
                features[6] = lastData.getFuelPrice() * (1 + (i * 0.01));

                // Previous month price (for first month, use last known price)
                if (i == 1) {
                    features[7] = lastData.getPrice();
                } else {
                    features[7] = (double) forecast.get(i - 2).get("price");
                }

                // Previous year price (use historical data if available)
                LocalDate previousYearDate = forecastDate.minusYears(1);
                features[8] = historicalData.stream()
                        .filter(d -> d.getDate().getMonth() == previousYearDate.getMonth())
                        .map(CropPriceData::getPrice)
                        .findFirst()
                        .orElse(lastData.getPrice());

                // Make prediction
                double[][] input = new double[1][9];
                input[0] = features;
                double predictedPrice = model.predict(input)[0];

                // Create forecast entry
                Map<String, Object> entry = new HashMap<>();
                entry.put("date", forecastDate);
                entry.put("month", forecastDate.getMonth().toString());
                entry.put("price", predictedPrice);
                entry.put("rainfall", features[1]);
                entry.put("temperature", features[2]);
                entry.put("humidity", features[3]);

                forecast.add(entry);
            }

            return forecast;

        } catch (Exception e) {
            throw new RuntimeException("Error forecasting crop price: " + e.getMessage(), e);
        }
    }

    private double getSeasonalRainfall(Month month) {
        // Nepal rainfall patterns (mm) - approximate monthly averages
        Map<Month, Double> rainfallPattern = Map.ofEntries(
                Map.entry(Month.JANUARY, 15.0),
                Map.entry(Month.FEBRUARY, 25.0),
                Map.entry(Month.MARCH, 35.0),
                Map.entry(Month.APRIL, 60.0),
                Map.entry(Month.MAY, 120.0),
                Map.entry(Month.JUNE, 250.0),
                Map.entry(Month.JULY, 375.0),
                Map.entry(Month.AUGUST, 325.0),
                Map.entry(Month.SEPTEMBER, 200.0),
                Map.entry(Month.OCTOBER, 75.0),
                Map.entry(Month.NOVEMBER, 15.0),
                Map.entry(Month.DECEMBER, 10.0)
        );

        return rainfallPattern.getOrDefault(month, 100.0) * (1 + (Math.random() * 0.2 - 0.1));
    }

    private double getSeasonalTemperature(Month month) {
        // Nepal temperature patterns (°C) - approximate monthly averages for Kathmandu
        Map<Month, Double> temperaturePattern = Map.ofEntries(
                Map.entry(Month.JANUARY, 10.0),
                Map.entry(Month.FEBRUARY, 12.0),
                Map.entry(Month.MARCH, 16.0),
                Map.entry(Month.APRIL, 19.0),
                Map.entry(Month.MAY, 21.0),
                Map.entry(Month.JUNE, 23.0),
                Map.entry(Month.JULY, 24.0),
                Map.entry(Month.AUGUST, 24.0),
                Map.entry(Month.SEPTEMBER, 23.0),
                Map.entry(Month.OCTOBER, 20.0),
                Map.entry(Month.NOVEMBER, 16.0),
                Map.entry(Month.DECEMBER, 12.0)
        );

        return temperaturePattern.getOrDefault(month, 18.0) * (1 + (Math.random() * 0.1 - 0.05));
    }

    private double getSeasonalHumidity(Month month) {
        // Nepal humidity patterns (%) - approximate monthly averages
        Map<Month, Double> humidityPattern = Map.ofEntries(
                Map.entry(Month.JANUARY, 75.0),
                Map.entry(Month.FEBRUARY, 70.0),
                Map.entry(Month.MARCH, 60.0),
                Map.entry(Month.APRIL, 55.0),
                Map.entry(Month.MAY, 65.0),
                Map.entry(Month.JUNE, 75.0),
                Map.entry(Month.JULY, 85.0),
                Map.entry(Month.AUGUST, 85.0),
                Map.entry(Month.SEPTEMBER, 80.0),
                Map.entry(Month.OCTOBER, 75.0),
                Map.entry(Month.NOVEMBER, 75.0),
                Map.entry(Month.DECEMBER, 75.0)
        );

        return humidityPattern.getOrDefault(month, 70.0) * (1 + (Math.random() * 0.1 - 0.05));
    }

    private double getSeasonalDemandIndex(String crop, Month month) {
        // Potato demand index in Nepal (0-1 scale)
        if ("potato".equalsIgnoreCase(crop)) {
            Map<Month, Double> potatoDemandPattern = Map.ofEntries(
                    Map.entry(Month.JANUARY, 0.85),
                    Map.entry(Month.FEBRUARY, 0.80),
                    Map.entry(Month.MARCH, 0.75),
                    Map.entry(Month.APRIL, 0.70),
                    Map.entry(Month.MAY, 0.65),
                    Map.entry(Month.JUNE, 0.60),
                    Map.entry(Month.JULY, 0.65),
                    Map.entry(Month.AUGUST, 0.70),
                    Map.entry(Month.SEPTEMBER, 0.75),
                    Map.entry(Month.OCTOBER, 0.80),
                    Map.entry(Month.NOVEMBER, 0.85),
                    Map.entry(Month.DECEMBER, 0.90)
            );

            return potatoDemandPattern.getOrDefault(month, 0.75) * (1 + (Math.random() * 0.1 - 0.05));
        }

        // Default demand pattern for other crops
        return 0.75 * (1 + (Math.random() * 0.1 - 0.05));
    }
}