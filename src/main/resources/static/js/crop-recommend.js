const apiKey = "42d49544fbe2fa1bc19ff66e8dc15812";
const apiUrl = "https://api.openweathermap.org/data/2.5/weather?units=metric&q=";
const forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?units=metric&q=";
document.addEventListener("DOMContentLoaded", () => {
    getCurrentLocationWeather();
});

// ================= GEOLOCATION =================
function getCurrentLocationWeather() {
    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
            (pos) => {
                const { latitude, longitude } = pos.coords;
                loadWeatherByCoords(latitude, longitude);
            },
            () => loadWeatherData("Kathmandu, NP")
        );
    } else {
        loadWeatherData("Kathmandu, NP");
    }
}

// ================= WEATHER BY CITY =================
async function loadWeatherData(location) {
    const currentRes = await fetch(`${apiUrl}${location}&appid=${apiKey}`);
    const current = await currentRes.json();

    const forecastRes = await fetch(`${forecastUrl}${location}&appid=${apiKey}`);
    const forecast = await forecastRes.json();

    autoFillWeatherForm(current, forecast);

    // ⭐ IMPORTANT: get lat/lon from weather
    loadSoilData(current.coord.lat, current.coord.lon);
}

// ================= WEATHER BY COORDS =================
async function loadWeatherByCoords(lat, lon) {
    const currentRes = await fetch(
        `https://api.openweathermap.org/data/2.5/weather?units=metric&lat=${lat}&lon=${lon}&appid=${apiKey}`
    );
    const current = await currentRes.json();

    const forecastRes = await fetch(
        `https://api.openweathermap.org/data/2.5/forecast?units=metric&lat=${lat}&lon=${lon}&appid=${apiKey}`
    );
    const forecast = await forecastRes.json();

    autoFillWeatherForm(current, forecast);

    // ⭐ SAME coords to soil API
    loadSoilData(lat, lon);
}

// ================= WEATHER → FORM =================
function autoFillWeatherForm(weather, forecast) {
    document.getElementById("temperature").value = weather.main.temp.toFixed(1);
    document.getElementById("humidity").value = weather.main.humidity;

    let rainfall = weather.rain?.["1h"] || weather.rain?.["3h"] || 0;
    if (!rainfall && forecast?.list?.length) {
        rainfall = forecast.list[0].rain?.["3h"] || 0;
    }
    document.getElementById("rainfall").value = rainfall;
}

// ================= SOIL API → FORM =================
async function loadSoilData(lat, lon) {
    try {
        const res = await fetch(`/api/soil?lat=${lat}&lon=${lon}`);
        const soil = await res.json();

        document.getElementById("nitrogen").value = soil.N;
        document.getElementById("phosphorus").value = soil.P;
        document.getElementById("potassium").value = soil.K;
        document.getElementById("ph").value = soil.pH;

        console.log("Soil loaded:", soil);
    } catch (err) {
        console.error("Soil API error:", err);
    }
}