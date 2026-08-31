const apiKey = "42d49544fbe2fa1bc19ff66e8dc15812";
const apiUrl = "https://api.openweathermap.org/data/2.5/weather?units=metric&q=";
const forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?units=metric&q=";

document.addEventListener("DOMContentLoaded", () => {
    const isLoggedIn = document.getElementById("isLogged").value === "true";

    if (!isLoggedIn) {
        Swal.fire({
            icon: "warning",
            title: "Hold on!",
            text: "Please login to use crop recommendation.",
            confirmButtonText: "Login Now",
            confirmButtonColor: "#3085d6",
            footer: '<a href="/login">Click here to login</a>',
        });
        // Do NOT fetch weather/soil data for a logged-out visitor.
        return;
    }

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

    // IMPORTANT: get lat/lon from weather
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

    // SAME coords to soil API
    loadSoilData(lat, lon);
}

// ================= WEATHER → FORM =================
function autoFillWeatherForm(weather, forecast) {
    document.getElementById("temperature").value = weather.main.temp.toFixed(1);
    document.getElementById("humidity").value    = weather.main.humidity;
    document.getElementById("windSpeed").value   = weather.wind?.speed?.toFixed(1) ?? 0;

    let rainfall = weather.rain?.["1h"] || weather.rain?.["3h"] || 0;
    if (!rainfall && forecast?.list?.length) {
        rainfall = forecast.list[0].rain?.["3h"] || 0;
    }
    document.getElementById("rainfall").value = rainfall;
}

// ================= FORM SUBMIT — collect all fields =================
document.getElementById("recommendForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    // Safety net: in case a logged-out user somehow still has the form
    // (e.g. stale page state), keep this check here too.
    const isLoggedIn = document.getElementById("isLogged").value === "true";
    if (!isLoggedIn) {
        Swal.fire({
            icon: "warning",
            title: "Hold on!",
            text: "Please login to predict prices.",
            confirmButtonText: "Login Now",
            confirmButtonColor: "#3085d6",
            footer: '<a href="/login">Click here to login</a>',
        })
        return
    }

    const payload = {
        N:               parseFloat(document.getElementById("nitrogen").value),
        P:               parseFloat(document.getElementById("phosphorus").value),
        K:               parseFloat(document.getElementById("potassium").value),
        Soil_pH:         parseFloat(document.getElementById("ph").value),
        // NOTE: fixed — was "organicCarbonDisplay", which doesn't exist in the HTML
        // (the actual id is "organicCarbon"). That mismatch threw a TypeError here
        // and silently killed the whole handler before the fetch ever ran.
        Organic_Carbon:  parseFloat(document.getElementById("organicCarbon").value) || null,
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

    const spinner = document.getElementById("loadingSpinner");
    const resultBox = document.getElementById("recommendResult");
    if (spinner) spinner.style.display = "flex";

    try {
        const res = await fetch("/api/recommend", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            throw new Error(`Server returned ${res.status}`);
        }

        const result = await res.json();
        console.log("Prediction:", result);

        const alternativesHtml = (result.alternatives || [])
            .map(alt => `<li>${alt.crop} — ${alt.votePercentage.toFixed(1)}%</li>`)
            .join("");

        // resultBox.innerHTML = `
        //     <h2><i class="fas fa-chart-line"></i> Recommendation Result</h2>
        //     <div class="result-container">
        //         <i class="fas fa-leaf" style="font-size: 3rem; color: #4caf50; margin-bottom: 1rem;"></i>
        //         <p><strong>${result.recommendedCrop}</strong> is the recommended crop for these conditions.</p>
        //
        //         <p style="font-size: 0.9rem; color: #555;">
        //             Confidence: <strong>${result.confidence.toFixed(1)}%</strong>
        //             of trees agreed &nbsp;|&nbsp;
        //             Model test accuracy: <strong>${result.modelAccuracy.toFixed(1)}%</strong>
        //         </p>
        //         ${alternativesHtml ? `
        //             <div style="text-align:left; display:inline-block; margin-top:8px;">
        //                 <small>Top candidates by vote share:</small>
        //                 <ul style="margin:4px 0 0 18px; padding:0; font-size:0.85rem;">
        //                     ${alternativesHtml}
        //                 </ul>
        //             </div>
        //         ` : ""}
        //     </div>
        // `;


        resultBox.innerHTML = `
    <h2><i class="fas fa-chart-line"></i> Recommendation Result</h2>

    <div class="result-container">

        <i class="fas fa-seedling"
           style="font-size: 3rem; color: #4caf50; margin-bottom: 1rem;">
        </i>

        <h3>${result.recommendedCrop}</h3>

        <p>
            <strong>${result.recommendedCrop}</strong>
            is the recommended crop for your farm conditions.
        </p>

        ${alternativesHtml ? `
            <div style="text-align:left; display:inline-block; margin-top:10px;">
                <strong> Top 3 Suitable options:</strong>
                <ul style="margin:6px 0 0 20px;">
                    ${alternativesHtml}
                </ul>
            </div>
        ` : ""}

        <div class="prediction-note" style="
            margin-top: 18px;
            padding: 12px;
            border-radius: 8px;
            background: #f5f9f5;
            text-align: left;
        ">
            <strong> Note:</strong>
            <p style="margin: 6px 0 0; text-align: justify;">
                This recommendation is based on your soil, weather,
                season and farm details. It is a computer-based
                suggestion to help you choose a suitable crop.
                Please also consider local farming knowledge,
                water availability and market conditions before planting.
            </p>
        </div>

    </div>
`;

        showSuccessToast(`${result.recommendedCrop} recommended!`);
    } catch (err) {
        console.error("Prediction request failed:", err);
        resultBox.innerHTML = `
            <h2><i class="fas fa-chart-line"></i> Recommendation Result</h2>
            <div class="result-container">
                <p>Could not get a recommendation right now. Please try again.</p>
            </div>
        `;
    } finally {
        if (spinner) spinner.style.display = "none";
    }
});

async function loadSoilData(lat, lon) {
    try {
        const res = await fetch(`/api/soil?lat=${lat}&lon=${lon}`);
        if (!res.ok) {
            showSoilNotice("Could not reach soil service. Please fill values manually.", "warning");
            return;
        }

        const soil = await res.json();
        console.log("Soil response:", soil);

        // ── Nutrients ──
        document.getElementById("nitrogen").value   = soil.N        ?? "";
        document.getElementById("phosphorus").value = soil.P        ?? "";
        document.getElementById("potassium").value  = soil.K        ?? "";
        document.getElementById("ph").value         = soil.Soil_pH  ?? "";

        const ocDisplay = document.getElementById("organicCarbon");
        if (ocDisplay) ocDisplay.value = soil.Organic_Carbon ?? "";

        const altDisplay = document.getElementById("altitudeDisplay");
        if (altDisplay) altDisplay.value = soil.elevation ?? "";

        // ── Extra NARC fields (hidden inputs — sent to model) ──
        setHiddenField("soilType",  soil.Soil_Type ?? "");
        setHiddenField("elevation", soil.elevation ?? "");
        setHiddenField("district",  soil.district  ?? "");
        setHiddenField("province",  soil.province  ?? "");

        if (soil.needsManualLocation) {
            showSoilNotice(
                "No soil data found for this exact location (common in urban areas). " +
                "Please fill soil values manually.",
                "warning"
            );
        } else if (soil.source === "narc" || soil.source === "narc-cache") {
            const loc = soil.district ? ` (${soil.district}, ${soil.province})` : "";
            showSoilNotice(`Soil data loaded from NARC${loc}`, "success");
        }

    } catch (err) {
        console.error("Soil API error:", err);
        showSoilNotice("Soil data unavailable. Please enter values manually.", "warning");
    }
}

function showSuccessToast(message) {
    const toast = document.getElementById("successToast");
    const textEl = document.getElementById("successToastText");
    if (!toast) return;

    if (textEl) textEl.textContent = message;
    toast.classList.add("show");
    setTimeout(() => toast.classList.remove("show"), 3000);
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