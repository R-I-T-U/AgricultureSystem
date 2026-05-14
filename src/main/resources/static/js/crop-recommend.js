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
async function loadSoilData(lat, lon) {
    try {
        const res = await fetch(`/api/soil?lat=${lat}&lon=${lon}`);
        if (!res.ok) {
            console.warn(`Soil API ${res.status}`);
            showSoilNotice("⚠️ Could not reach soil service. Please fill values manually.", "warning");
            return;
        }

        const soil = await res.json();
        console.log("Soil response:", soil);

        document.getElementById("nitrogen").value   = soil.N   ?? "";
        document.getElementById("phosphorus").value = soil.P   ?? "";
        document.getElementById("potassium").value  = soil.K   ?? "";
        document.getElementById("ph").value         = soil.pH  ?? "";

        if (soil.source === "narc") {
            const loc = soil.district ? ` (${soil.district}, ${soil.province})` : "";
            showSoilNotice(`✅ Soil data loaded from NARC${loc}`, "success");
        } else {
            showSoilNotice(
                "⚠️ Exact location has no cropland data. Regional estimates filled in — please verify.",
                "warning"
            );
        }
    } catch (err) {
        console.error("Soil API error:", err);
        showSoilNotice("⚠️ Soil data unavailable. Please enter values manually.", "warning");
    }
}

function showSoilNotice(message, type = "warning") {
    let notice = document.getElementById("soilNotice");
    if (!notice) {
        notice = document.createElement("div");
        notice.id = "soilNotice";
        document.getElementById("recommendForm").prepend(notice);
    }
    notice.textContent = message;
    notice.style.cssText = `
        padding: 10px 14px; margin-bottom: 16px; border-radius: 6px;
        font-size: 0.875rem; transition: all 0.3s ease;
        background: ${type === "success" ? "#d4edda" : "#fff3cd"};
        color:      ${type === "success" ? "#155724" : "#856404"};
        border: 1px solid ${type === "success" ? "#c3e6cb" : "#ffeeba"};
    `;
}