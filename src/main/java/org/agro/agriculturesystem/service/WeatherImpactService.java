package org.agro.agriculturesystem.service;

import org.agro.agriculturesystem.model.WeatherImpact;
import org.agro.agriculturesystem.repository.WeatherImpactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WeatherImpactService {
    @Autowired
    private WeatherImpactRepository repository;

    public List<WeatherImpact> getAllWeatherImpacts() {
        return repository.findByOrderByCropNameAsc();
    }

    public WeatherImpact getWeatherImpactById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public WeatherImpact createWeatherImpact(WeatherImpact weatherImpact) {
        if (repository.existsByCropName(weatherImpact.getCropName())) {
            throw new IllegalArgumentException("Crop with this name already exists");
        }
        weatherImpact.setLastUpdated(java.time.LocalDateTime.now());
        return repository.save(weatherImpact);
    }

    public WeatherImpact updateWeatherImpact(Long id, WeatherImpact weatherImpact) {
        WeatherImpact existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Weather impact not found"));

        if (repository.existsByCropNameAndIdNot(weatherImpact.getCropName(), id)) {
            throw new IllegalArgumentException("Crop with this name already exists");
        }

        // Update all fields
        existing.setCropName(weatherImpact.getCropName());
        existing.setMinTemp(weatherImpact.getMinTemp());
        existing.setMaxTemp(weatherImpact.getMaxTemp());
        existing.setOptimalMinTemp(weatherImpact.getOptimalMinTemp());
        existing.setOptimalMaxTemp(weatherImpact.getOptimalMaxTemp());
        existing.setMinHumidity(weatherImpact.getMinHumidity());
        existing.setMaxHumidity(weatherImpact.getMaxHumidity());
        existing.setOptimalMinHumidity(weatherImpact.getOptimalMinHumidity());
        existing.setOptimalMaxHumidity(weatherImpact.getOptimalMaxHumidity());
        existing.setMinRainfall(weatherImpact.getMinRainfall());
        existing.setMaxRainfall(weatherImpact.getMaxRainfall());
        existing.setOptimalRainfall(weatherImpact.getOptimalRainfall());
        existing.setColdStressMsg(weatherImpact.getColdStressMsg());
        existing.setHeatStressMsg(weatherImpact.getHeatStressMsg());
        existing.setLowHumidityMsg(weatherImpact.getLowHumidityMsg());
        existing.setHighHumidityMsg(weatherImpact.getHighHumidityMsg());
        existing.setDroughtMsg(weatherImpact.getDroughtMsg());
        existing.setFloodMsg(weatherImpact.getFloodMsg());
        existing.setLastUpdated(java.time.LocalDateTime.now());

        return repository.save(existing);
    }

    public void deleteWeatherImpact(Long id) {
        repository.deleteById(id);
    }
}