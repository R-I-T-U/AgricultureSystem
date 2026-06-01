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
    document.getElementById("humidity").value    = weather.main.humidity;
    document.getElementById("windSpeed").value   = weather.wind?.speed?.toFixed(1) ?? 0; // ✅ new

    let rainfall = weather.rain?.["1h"] || weather.rain?.["3h"] || 0;
    if (!rainfall && forecast?.list?.length) {
        rainfall = forecast.list[0].rain?.["3h"] || 0;
    }
    document.getElementById("rainfall").value = rainfall;
}

// ================= FORM SUBMIT — collect all fields =================
document.getElementById("recommendForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const payload = {
        N:               parseFloat(document.getElementById("nitrogen").value),
        P:               parseFloat(document.getElementById("phosphorus").value),
        K:               parseFloat(document.getElementById("potassium").value),
        Soil_pH:         parseFloat(document.getElementById("ph").value),
        Organic_Carbon:  parseFloat(document.getElementById("organicCarbonDisplay").value) || null,
        Elevation:       parseFloat(document.getElementById("altitudeDisplay").value) || null,
        Soil_Type:       document.getElementById("soilTypeSelect").value,
        Temperature:     parseFloat(document.getElementById("temperature").value),
        Humidity:        parseFloat(document.getElementById("humidity").value),
        Rainfall:        parseFloat(document.getElementById("rainfall").value),
        Wind_Speed:      parseFloat(document.getElementById("windSpeed").value),
        Season:          document.getElementById("season").value,
        Irrigation_Type: document.getElementById("irrigationType").value,
        Previous_Crop:   document.getElementById("previousCrop").value,
    };

    console.log("Sending to model:", payload);

    // Send to your Spring prediction endpoint
    const res = await fetch("/api/predict", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    });

    const result = await res.json();
    console.log("Prediction:", result);
    // → handle displaying result
});

async function loadSoilData(lat, lon) {
    try {
        const res = await fetch(`/api/soil?lat=${lat}&lon=${lon}`);
        if (!res.ok) {
            showSoilNotice("⚠️ Could not reach soil service. Please fill values manually.", "warning");
            return;
        }

        const soil = await res.json();
        console.log("Soil response:", soil);

        // ── Nutrients ──
        document.getElementById("nitrogen").value   = soil.N        ?? "";
        document.getElementById("phosphorus").value = soil.P        ?? "";
        document.getElementById("potassium").value  = soil.K        ?? "";
        document.getElementById("ph").value         = soil.Soil_pH  ?? "";

        const ocDisplay = document.getElementById("organicCarbonDisplay");
        if (ocDisplay) ocDisplay.value = soil.Organic_Carbon ?? "";

        const altDisplay = document.getElementById("altitudeDisplay");
        if (altDisplay) altDisplay.value = soil.elevation ?? "";

        // ── Extra NARC fields (hidden inputs — sent to model) ──
        setHiddenField("organicCarbon", soil.Organic_Carbon ?? "");
        setHiddenField("soilType",      soil.Soil_Type      ?? "");
        setHiddenField("elevation",     soil.elevation      ?? "");
        setHiddenField("district",      soil.district       ?? "");
        setHiddenField("province",      soil.province       ?? "");

        if (soil.source === "narc") {
            const loc = soil.district ? ` (${soil.district}, ${soil.province})` : "";
            showSoilNotice(`✅ Soil data loaded from NARC${loc}`, "success");
        } else {
            showSoilNotice("⚠️ Exact location has no cropland data. Regional estimates filled in — please verify.", "warning");
        }

    } catch (err) {
        console.error("Soil API error:", err);
        showSoilNotice("⚠️ Soil data unavailable. Please enter values manually.", "warning");
    }
}

// Creates a hidden input if it doesn't exist, then sets its value
function setHiddenField(id, value) {
    let el = document.getElementById(id);
    if (!el) {
        el = document.createElement("input");
        el.type = "hidden";
        el.id   = id;
        el.name = id;
        document.getElementById("recommendForm").appendChild(el);
    }
    el.value = value;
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
