package org.agro.agriculturesystem.decision;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WeatherService {

    private final String apiKey = "42d49544fbe2fa1bc19ff66e8dc15812";
    private final String apiUrl = "https://api.openweathermap.org/data/2.5/weather?units=metric&q=";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> getCurrentWeather(String city) {
        try {
            String url = String.format("%s?q=%s&appid=%s&units=metric", apiUrl, city, apiKey);
            String response = restTemplate.getForObject(url, String.class);

            JsonNode jsonNode = objectMapper.readTree(response);

            Map<String, Object> weatherData = new HashMap<>();
            weatherData.put("Temperature", jsonNode.path("main").path("temp").asDouble());
            weatherData.put("Humidity", jsonNode.path("main").path("humidity").asDouble());

            // Calculate precipitation from rain and snow data
            double precipitation = 0.0;
            if (jsonNode.has("rain") && jsonNode.path("rain").has("1h")) {
                precipitation += jsonNode.path("rain").path("1h").asDouble();
            }
            if (jsonNode.has("snow") && jsonNode.path("snow").has("1h")) {
                precipitation += jsonNode.path("snow").path("1h").asDouble();
            }
            weatherData.put("Precipitation", precipitation);

            weatherData.put("Description", jsonNode.path("weather").get(0).path("description").asText());
            weatherData.put("City", jsonNode.path("name").asText());

            System.out.println("Current weather for " + city + ": " + weatherData);
            return weatherData;

        } catch (Exception e) {
            System.err.println("Error fetching weather data: " + e.getMessage());
            // Return default values if API fails
            Map<String, Object> defaultWeather = new HashMap<>();
            defaultWeather.put("Temperature", 25.0);
            defaultWeather.put("Humidity", 60.0);
            defaultWeather.put("Precipitation", 0.0);
            defaultWeather.put("Description", "Data unavailable");
            defaultWeather.put("City", city);
            return defaultWeather;
        }
    }

    public Map<String, Object> getCurrentWeatherByCoordinates(double lat, double lon) {
        try {
            String url = String.format("%s?lat=%f&lon=%f&appid=%s&units=metric", apiUrl, lat, lon, apiKey);
            String response = restTemplate.getForObject(url, String.class);

            JsonNode jsonNode = objectMapper.readTree(response);

            Map<String, Object> weatherData = new HashMap<>();
            weatherData.put("Temperature", jsonNode.path("main").path("temp").asDouble());
            weatherData.put("Humidity", jsonNode.path("main").path("humidity").asDouble());

            double precipitation = 0.0;
            if (jsonNode.has("rain") && jsonNode.path("rain").has("1h")) {
                precipitation += jsonNode.path("rain").path("1h").asDouble();
            }
            if (jsonNode.has("snow") && jsonNode.path("snow").has("1h")) {
                precipitation += jsonNode.path("snow").path("1h").asDouble();
            }
            weatherData.put("Precipitation", precipitation);

            weatherData.put("Description", jsonNode.path("weather").get(0).path("description").asText());
            weatherData.put("City", jsonNode.path("name").asText());

            return weatherData;

        } catch (Exception e) {
            System.err.println("Error fetching weather data by coordinates: " + e.getMessage());
            Map<String, Object> defaultWeather = new HashMap<>();
            defaultWeather.put("Temperature", 25.0);
            defaultWeather.put("Humidity", 60.0);
            defaultWeather.put("Precipitation", 0.0);
            return defaultWeather;
        }
    }
}
