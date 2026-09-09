const apiKey = "42d49544fbe2fa1bc19ff66e8dc15812";
const apiUrl = "https://api.openweathermap.org/data/2.5/weather?units=metric&q=";
const forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?units=metric&q=";

document.addEventListener("DOMContentLoaded", () => {
    // Mobile menu toggle
    const mobileMenu = document.getElementById("mobile-menu");
    const navMenu = document.querySelector(".nav-menu");

    if (mobileMenu) {
        mobileMenu.addEventListener("click", () => {
            mobileMenu.classList.toggle("active");
            navMenu.classList.toggle("active");
        });
    }

    // Location search functionality
    const locationSearch = document.getElementById("locationSearch");
    const searchButton = document.getElementById("searchButton");
    const useCurrentLocationButton = document.getElementById("useCurrentLocation");

    if (searchButton && locationSearch) {
        searchButton.addEventListener("click", () => {
            const location = locationSearch.value.trim();
            if (location) {
                loadWeatherData(location);
            } else {
                alert("Please enter a location");
            }
        });

        locationSearch.addEventListener("keypress", (e) => {
            if (e.key === "Enter") {
                const location = locationSearch.value.trim();
                if (location) {
                    loadWeatherData(location);
                } else {
                    alert("Please enter a location");
                }
            }
        });
    }

    if (useCurrentLocationButton) {
        useCurrentLocationButton.addEventListener("click", () => {
            getCurrentLocationWeather();
        });
    }

    // Optional crop dropdown — advisory works with or without it
    const cropAlertSelect = document.getElementById("cropAlertSelect");
    if (cropAlertSelect) {
        cropAlertSelect.addEventListener("change", () => {
            renderAdvisory();
        });
    }

    // Load current location weather by default
    getCurrentLocationWeather();
});

// Holds the most recently parsed 5-day forecast so the advisory panel
// can react to crop selection without re-fetching data.
let latestForecastDays = [];

// Function to get weather for current location
function getCurrentLocationWeather() {
    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
            (position) => {
                const lat = position.coords.latitude;
                const lon = position.coords.longitude;
                loadWeatherByCoords(lat, lon);
            },
            (error) => {
                console.error("Error getting location:", error);
                loadWeatherData("Kathmandu, NP");
            }
        );
    } else {
        loadWeatherData("Kathmandu, NP");
    }
}

// Load weather data by city name
async function loadWeatherData(location) {
    try {
        showLoadingState(location);

        const currentResponse = await fetch(`${apiUrl}${location}&appid=${apiKey}`);
        const currentData = await currentResponse.json();

        if (currentData.cod !== 200) {
            throw new Error(currentData.message || "Location not found");
        }

        const forecastResponse = await fetch(`${forecastUrl}${location}&appid=${apiKey}`);
        const forecastData = await forecastResponse.json();

        updateCurrentWeatherUI(location, currentData);
        updateForecastUI(forecastData);
        renderAdvisory();

    } catch (error) {
        showErrorState(error.message);
        console.error("Error fetching weather data:", error);
    }
}

// Load weather data by coordinates
async function loadWeatherByCoords(lat, lon) {
    try {
        showLoadingState("your location");

        const currentResponse = await fetch(`https://api.openweathermap.org/data/2.5/weather?units=metric&lat=${lat}&lon=${lon}&appid=${apiKey}`);
        const currentData = await currentResponse.json();

        const locationName = await reverseGeocode(lat, lon);

        const forecastResponse = await fetch(`https://api.openweathermap.org/data/2.5/forecast?units=metric&lat=${lat}&lon=${lon}&appid=${apiKey}`);
        const forecastData = await forecastResponse.json();

        updateCurrentWeatherUI(locationName || "Your Location", currentData);
        updateForecastUI(forecastData);
        renderAdvisory();

    } catch (error) {
        showErrorState(error.message);
        console.error("Error fetching weather data:", error);
    }
}

// Reverse geocode coordinates to get location name
async function reverseGeocode(lat, lon) {
    try {
        const response = await fetch(`https://api.openweathermap.org/geo/1.0/reverse?lat=${lat}&lon=${lon}&limit=1&appid=${apiKey}`);
        const data = await response.json();
        if (data && data.length > 0) {
            return data[0].name + ", " + data[0].country;
        }
        return null;
    } catch (error) {
        console.error("Error in reverse geocoding:", error);
        return null;
    }
}

// Show loading state
function showLoadingState(location) {
    const currentWeatherCard = document.getElementById("currentWeatherCard");
    if (currentWeatherCard) {
        currentWeatherCard.innerHTML = `
      <div class="weather-loading">
        <i class="fas fa-spinner fa-pulse"></i>
        <p>Loading weather data for ${location}...</p>
      </div>
    `;
    }
}

// Show error state
function showErrorState(message) {
    const currentWeatherCard = document.getElementById("currentWeatherCard");
    if (currentWeatherCard) {
        currentWeatherCard.innerHTML = `
      <div class="weather-error">
        <i class="fas fa-exclamation-triangle"></i>
        <p>Error loading weather data: ${message}</p>
      </div>
    `;
    }
}

// Update current weather UI
function updateCurrentWeatherUI(location, data) {
    const currentWeatherCard = document.getElementById("currentWeatherCard");
    if (!currentWeatherCard) return;

    const weather = {
        temperature: Math.round(data.main.temp),
        feelsLike: Math.round(data.main.feels_like),
        description: data.weather[0].description,
        icon: getWeatherIcon(data.weather[0].main),
        humidity: data.main.humidity,
        windSpeed: Math.round(data.wind.speed * 3.6),
        windDirection: getWindDirection(data.wind.deg),
        pressure: data.main.pressure,
        visibility: (data.visibility / 1000).toFixed(1),
        lastUpdate: new Date()
    };

    const formattedTime = weather.lastUpdate.toLocaleTimeString("en-US", {
        hour: "numeric",
        minute: "numeric",
        hour12: true
    });

    currentWeatherCard.innerHTML = `
    <div class="current-weather-main">
      <div class="current-weather-icon">
        <i class="fas fa-${weather.icon}"></i>
      </div>
      <div class="current-weather-info">
        <h2>${weather.temperature}°C <span>Feels like ${weather.feelsLike}°C</span></h2>
        <div class="current-weather-location">
          <i class="fas fa-map-marker-alt"></i>
          <span>${location}</span>
        </div>
        <div class="current-weather-description">${weather.description}</div>
        <div class="current-weather-update">Last updated: ${formattedTime}</div>
      </div>
    </div>
    <div class="current-weather-details">
      <div class="weather-detail-item">
        <div class="weather-detail-icon">
          <i class="fas fa-tint"></i>
        </div>
        <div class="weather-detail-value">${weather.humidity}%</div>
        <div class="weather-detail-label">Humidity</div>
      </div>
      <div class="weather-detail-item">
        <div class="weather-detail-icon">
          <i class="fas fa-wind"></i>
        </div>
        <div class="weather-detail-value">${weather.windSpeed} km/h</div>
        <div class="weather-detail-label">Wind (${weather.windDirection})</div>
      </div>
      <div class="weather-detail-item">
        <div class="weather-detail-icon">
          <i class="fas fa-compress-alt"></i>
        </div>
        <div class="weather-detail-value">${weather.pressure} hPa</div>
        <div class="weather-detail-label">Pressure</div>
      </div>
      <div class="weather-detail-item">
        <div class="weather-detail-icon">
          <i class="fas fa-eye"></i>
        </div>
        <div class="weather-detail-value">${weather.visibility} km</div>
        <div class="weather-detail-label">Visibility</div>
      </div>
    </div>
  `;
}

// Update forecast UI
function updateForecastUI(forecastData) {
    const forecastContainer = document.getElementById("forecastContainer");
    if (!forecastContainer) return;

    const dailyForecasts = {};
    forecastData.list.forEach(item => {
        const date = new Date(item.dt * 1000);
        const dateStr = date.toLocaleDateString();

        if (!dailyForecasts[dateStr]) {
            dailyForecasts[dateStr] = {
                date: date,
                temps: [],
                weather: item.weather[0],
                humidity: item.main.humidity,
                humiditySamples: [],
                windSpeed: item.wind.speed * 3.6,
                maxWindSpeed: item.wind.speed * 3.6,
                precipitation: item.pop ? Math.round(item.pop * 100) : 0,
                rainAmount: 0
            };
        }

        const bucket = dailyForecasts[dateStr];
        bucket.temps.push(item.main.temp);
        bucket.humiditySamples.push(item.main.humidity);

        const windKmh = item.wind.speed * 3.6;
        bucket.maxWindSpeed = Math.max(bucket.maxWindSpeed, windKmh);
        bucket.rainAmount += (item.rain?.["3h"] || 0) + (item.snow?.["3h"] || 0);
        const pop = item.pop ? Math.round(item.pop * 100) : 0;
        bucket.precipitation = Math.max(bucket.precipitation, pop);

        const priority = { Thunderstorm: 5, Snow: 4, Rain: 3, Drizzle: 2 };
        const currentPriority = priority[bucket.weather.main] || 0;
        const itemPriority = priority[item.weather[0].main] || 0;
        if (itemPriority > currentPriority) {
            bucket.weather = item.weather[0];
        }
    });

    const forecastDays = Object.values(dailyForecasts).slice(0, 5).map(day => {
        const avgHumidity = day.humiditySamples.length
            ? Math.round(day.humiditySamples.reduce((a, b) => a + b, 0) / day.humiditySamples.length)
            : day.humidity;
        return { ...day, avgHumidity };
    });
    latestForecastDays = forecastDays;

    forecastContainer.innerHTML = "";

    forecastDays.forEach((day, index) => {
        const highTemp = Math.round(Math.max(...day.temps));
        const lowTemp = Math.round(Math.min(...day.temps));
        const dayName = index === 0 ? "Today" : day.date.toLocaleDateString("en-US", { weekday: "long" });
        const dateStr = day.date.toLocaleDateString("en-US", { month: "short", day: "numeric" });

        const forecastCard = document.createElement("div");
        forecastCard.className = "forecast-card";
        forecastCard.innerHTML = `
      <div class="forecast-day">${dayName}</div>
      <div class="forecast-date">${dateStr}</div>
      <div class="forecast-icon">
        <i class="fas fa-${getWeatherIcon(day.weather.main)}"></i>
      </div>
      <div class="forecast-temp">
        <div class="forecast-high">${highTemp}°</div>
        <div class="forecast-low">${lowTemp}°</div>
      </div>
      <div class="forecast-description">${day.weather.description}</div>
      <div class="forecast-details">
        <div class="forecast-detail">
          <span>Precipitation:</span>
          <span>${day.precipitation}%</span>
        </div>
        <div class="forecast-detail">
          <span>Humidity:</span>
          <span>${day.avgHumidity}%</span>
        </div>
        <div class="forecast-detail">
          <span>Wind:</span>
          <span>${Math.round(day.windSpeed)} km/h</span>
        </div>
      </div>
    `;
        forecastContainer.appendChild(forecastCard);
    });

    renderAdvisory();
}

// Helper function to map OpenWeatherMap icons to Font Awesome icons
function getWeatherIcon(weatherMain) {
    const iconMap = {
        "Clear": "sun",
        "Clouds": "cloud",
        "Rain": "cloud-rain",
        "Drizzle": "cloud-rain",
        "Thunderstorm": "bolt",
        "Snow": "snowflake",
        "Mist": "smog",
        "Smoke": "smog",
        "Haze": "smog",
        "Dust": "smog",
        "Fog": "smog",
        "Sand": "smog",
        "Ash": "smog",
        "Squall": "wind",
        "Tornado": "wind"
    };
    return iconMap[weatherMain] || "cloud";
}

// Helper function to convert wind degrees to direction
function getWindDirection(degrees) {
    const directions = ['N', 'NE', 'E', 'SE', 'S', 'SW', 'W', 'NW'];
    const index = Math.round((degrees % 360) / 45);
    return directions[index % 8];
}

/* ============================================================
   SIMPLE WEATHER ADVISORY
   One short card. Not a day-by-day breakdown — it scans the
   whole 5-day window and prescribes what NOT to do this week,
   worst risk first. Works with or without a crop selected.
   ============================================================ */

const DEFAULT_THRESHOLDS = {
    frost: 2,
    heat: 40,
    heavyRain: 30,
    wind: 50
};

const cropProfiles = {

    rice: {
        label: "Rice",
        frost: 12,
        heat: 38,
        wind: 40,
        rainHarvest: 20,

        // Main rice harvest period in Nepal
        harvestMonths: [10, 11],

        diseaseNote: "rice blast and bacterial diseases"
    },

    wheat: {
        label: "Wheat",
        frost: 2,
        heat: 35,
        wind: 45,
        rainHarvest: 10,

        // Wheat is generally harvested around March–April
        harvestMonths: [3, 4],

        diseaseNote: "rust and fungal diseases"
    },

    maize: {
        label: "Maize",
        frost: 5,
        heat: 40,
        wind: 45,
        rainHarvest: 20,

        // Allows for different maize production seasons
        harvestMonths: [7, 8, 9, 10],

        diseaseNote: "leaf blight and stalk rot"
    },

    tomato: {
        label: "Tomato",
        frost: 5,
        heat: 35,
        wind: 35,
        rainHarvest: 15,

        // Approximate harvest period; can vary by planting season
        harvestMonths: [3, 4, 5, 6, 7, 8, 9, 10, 11, 12],

        diseaseNote: "late blight, early blight and fungal diseases"
    },

    potato: {
        label: "Potato",
        frost: 3,
        heat: 32,
        wind: 40,
        rainHarvest: 15,

        // Multiple potato production seasons
        harvestMonths: [2, 3, 4, 6, 7, 8],

        diseaseNote: "late blight and tuber rot"
    }
};

function renderAdvisory() {
    const container = document.getElementById("advisoryContainer");
    if (!container) return;

    if (!latestForecastDays || latestForecastDays.length === 0) {
        container.innerHTML = `
      <div class="advisory-card severity-ok">
        <i class="fas fa-spinner fa-pulse"></i>
        <p>Analyzing the forecast...</p>
      </div>
    `;
        return;
    }

    const cropSelect = document.getElementById("cropAlertSelect");
    const cropKey = cropSelect ? cropSelect.value.toLowerCase() : "";
    const cropProfile = cropProfiles[cropKey] || null;

    const bullets = buildAdvisory(latestForecastDays, cropProfile);
    renderAdvisoryCard(container, bullets, cropProfile);
}

// Scans the whole 5-day window (not day-by-day) and returns a short,
// prioritized list of "don't" statements — worst risk first, capped at 4.
function buildAdvisory(days, cropProfile) {
    const t = {
        frost: cropProfile ? cropProfile.frost : DEFAULT_THRESHOLDS.frost,
        heat: cropProfile ? cropProfile.heat : DEFAULT_THRESHOLDS.heat,
        wind: cropProfile ? cropProfile.wind : DEFAULT_THRESHOLDS.wind,
        rain: cropProfile ? cropProfile.rainHarvest : DEFAULT_THRESHOLDS.heavyRain
    };

    const lows = days.map(d => Math.min(...d.temps));
    const highs = days.map(d => Math.max(...d.temps));
    const rain = days.map(d => Math.round(d.rainAmount || 0));
    const wind = days.map(d => Math.round(d.maxWindSpeed || d.windSpeed || 0));
    const humidity = days.map(d => d.avgHumidity || d.humidity || 0);
    const pop = days.map(d => d.precipitation || 0);
    const labelFor = (i) => i === 0 ? "tonight" : days[i].date.toLocaleDateString("en-US", { weekday: "long" });

    const bullets = [];
    const cropWord = cropProfile ? `your ${cropProfile.label.toLowerCase()}` : "your crops";

    // 1. Frost
    const frostIdx = lows.findIndex(v => v <= t.frost);
    if (frostIdx !== -1) {
        bullets.push({ severity: "high", icon: "fa-snowflake",
            text: `Protect young plants from the cold. Temperatures may fall to around ${Math.round(lows[frostIdx])}°C ${labelFor(frostIdx)}.` });
    }

    // 2. Thunderstorm
    const stormIdx = days.findIndex(d => d.weather?.main === "Thunderstorm");
    if (stormIdx !== -1) {
        bullets.push({ severity: "high", icon: "fa-bolt",
            text: `Avoid working in open fields around ${labelFor(stormIdx)}. Thunderstorms may bring lightning and strong winds.` });
    }

// 3. Heavy rain near harvest season
const currentMonth = new Date().getMonth() + 1;

// A crop with an empty harvestMonths array has no fixed harvest season.
// This is useful for vegetables because different vegetables have
// different planting and harvesting periods.
const isHarvestSeason =
    !cropProfile ||
    !cropProfile.harvestMonths ||
    cropProfile.harvestMonths.length === 0 ||
    cropProfile.harvestMonths.includes(currentMonth);

const heavyIdx = rain.findIndex(v => v >= t.rain);

if (heavyIdx !== -1 && stormIdx === -1 && isHarvestSeason) {

    if (cropProfile) {
        bullets.push({
            severity: "high",
            icon: "fa-cloud-showers-heavy",
            text: `Heavy rain is expected during the ${cropProfile.label.toLowerCase()} harvest period. Consider completing harvest before the rain. Around ${rain[heavyIdx]}mm of rain may cause waterlogging and crop damage.`
        });
    } else {
        bullets.push({
            severity: "high",
            icon: "fa-cloud-showers-heavy",
            text: `If your crops are ready to harvest, consider harvesting before the heavy rain. Around ${rain[heavyIdx]}mm of rain may cause waterlogging.`
        });
    }
}


    // 4. Heat stress
    const heatIdx = highs.findIndex(v => v >= t.heat);
    if (heatIdx !== -1) {
        bullets.push({ severity: "medium", icon: "fa-temperature-high",
            text: `Check your crops for heat stress and provide enough water. Temperatures may reach around ${Math.round(highs[heatIdx])}°C ${labelFor(heatIdx)}.`});
    }

    // 5. Damaging wind — don't spray
    const windIdx = wind.findIndex(v => v >= t.wind);
    if (windIdx !== -1) {
        bullets.push({ severity: "medium", icon: "fa-wind",
            text: `Avoid spraying pesticides or fertilizer around ${labelFor(windIdx)}. Strong winds near ${wind[windIdx]} km/h can carry the spray away.` });
    }

    // 6. Disease-favorable stretch — 2+ consecutive humid + wet days
    let streak = 0, diseaseStart = -1;
    days.forEach((d, i) => {
        const wet = humidity[i] >= 80 && (rain[i] > 0 || pop[i] >= 60);
        if (wet) {
            streak++;
            if (streak === 2 && diseaseStart === -1) diseaseStart = i - 1;
        } else {
            streak = 0;
        }
    });

    if (diseaseStart !== -1) {
        const diseaseNote = cropProfile
            ? cropProfile.diseaseNote
            : "fungal disease";

        bullets.push({
            severity: "medium",
            icon: "fa-disease",
            text: `Keep the field well-drained and allow good airflow. Wet and humid weather can increase the chance of ${diseaseNote}.`
        });
    }

    // 7. Dry stretch — don't delay irrigation
    const dryDays = rain.filter((v, i) => v < 1 && pop[i] < 20).length;
    if (dryDays >= 4) {
        bullets.push({ severity: "low", icon: "fa-faucet",
            text: `Plan irrigation carefully. Little or no rain is expected for the next ${dryDays} days.` });
    }

    const order = { high: 0, medium: 1, low: 2 };
    bullets.sort((a, b) => order[a.severity] - order[b.severity]);
    return bullets.slice(0, 4);
}

function renderAdvisoryCard(container, bullets, cropProfile) {
    const heading = cropProfile ? `This Week's Advisory — ${cropProfile.label}` : "This Week's Advisory";

    if (!bullets || bullets.length === 0) {
        container.innerHTML = `
      <div class="advisory-card severity-ok">
        <i class="fas fa-check-circle"></i>
        <div>
          <p class="advisory-title">${heading}</p>
          <p class="advisory-line">No major weather risks this week, normal field work is fine.</p>
        </div>
      </div>
    `;
        return;
    }

    const items = bullets.map(b => `
    <li class="severity-${b.severity}">
      <i class="fas ${b.icon}"></i>
      <span>${b.text}</span>
    </li>
  `).join("");

    container.innerHTML = `
    <div class="advisory-card">
      <p class="advisory-title">${heading}</p>
      <ul class="advisory-list">${items}</ul>
    </div>
  `;
}