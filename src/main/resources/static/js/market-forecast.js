document.addEventListener("DOMContentLoaded", () => {
    const predictionForm = document.getElementById("predictionForm")
    const predictionResult = document.getElementById("predictionResult")
    const loadingSpinner = document.getElementById("loadingSpinner")
    const predictBtn = document.getElementById("predictBtn")
    const Swal = window.Swal

    const isLoggedIn = document.getElementById("isLoggedIn").value === "true"

    if (!isLoggedIn) {
        Swal.fire({
            icon: "warning",
            title: "Hold on!",
            text: "Please login to predict prices.",
            confirmButtonText: "Login Now",
            confirmButtonColor: "#3085d6",
            footer: '<a href="/login">Click here to login</a>',
        })

        // Disable the form so a logged-out visitor can't interact with it
        // at all -- no point wiring up submit handling for someone who
        // will just get bounced back to this same check.
        if (predictBtn) predictBtn.disabled = true
        Array.from(predictionForm.elements).forEach((el) => {
            el.disabled = true
        })

        return
    }

    predictionForm.addEventListener("submit", (e) => {
        e.preventDefault()

        loadingSpinner.style.display = "flex"

        // NOTE: the dropdown values already match the backend's trained
        // commodity strings exactly (e.g. "Cauli Local", "Onion Dry (Indian)")
        // -- send them RAW. Do not reformat/re-case this string. The old
        // version ran it through formatName() before sending, which
        // lowercased everything after the first letter and would silently
        // break multi-word commodity names (e.g. "Cauli Local" -> "Cauli
        // local"), causing the backend to reject it as an unknown commodity.
        const predictionData = {
            Commodity: document.getElementById("cropType").value,
            Year: Number.parseInt(document.getElementById("predictionYear").value),
            Month: Number.parseInt(document.getElementById("month").value),
        }

        console.log("Sending prediction request:", predictionData)

        const controller = new AbortController()
        const timeoutId = setTimeout(() => controller.abort(), 15000)

        fetch("/api/predict", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(predictionData),
            signal: controller.signal,
        })
            .then(handleResponse)
            .then((data) => displayPredictionResult(data, predictionData.Commodity))
            .catch(handleError)
            .finally(() => {
                clearTimeout(timeoutId)
                loadingSpinner.style.display = "none"
            })
    })

    // Only used for display -- title-cases each word without touching
    // parenthesized content, so "onion dry (indian)" -> "Onion Dry (Indian)"
    // but a value that's already correctly cased passes through unchanged.
    function formatDisplayName(str) {
        if (!str) return ""
        return str.replace(/\b\w/g, (ch) => ch.toUpperCase())
    }

    function handleResponse(response) {
        if (!response.ok) {
            return response.text().then((text) => {
                throw new Error(text || `Request failed with status ${response.status}`)
            })
        }
        return response.json()
    }

    function handleError(error) {
        const message =
            error.name === "AbortError"
                ? "Request timed out. Please try again."
                : error.message || "Failed to get prediction. Please try again."

        showError(message)
        console.error("Prediction error:", error)
    }

    function showError(message) {
        predictionResult.querySelector(".result-container").innerHTML = `
            <div class="error-message">
                <p>${message}</p>
                <p>Please check your inputs and try again.</p>
            </div>
        `
    }

    function confidenceColor(label) {
        switch ((label || "").toLowerCase()) {
            case "high": return "#2e7d32"   // green
            case "medium": return "#e6a700" // amber
            case "low": return "#c62828"    // red
            default: return "#666"
        }
    }

    function displayPredictionResult(data, crop) {
        const resultContainer = predictionResult.querySelector(".result-container")

        const min = Number.parseFloat(data.minPrice)
        const avg = Number.parseFloat(data.avgPrice)
        const max = Number.parseFloat(data.maxPrice)

        if ([min, avg, max].some((n) => isNaN(n))) {
            resultContainer.innerHTML = `
                <div class="error-message">
                    <h3>Prediction Unavailable</h3>
                    <p>We couldn't generate a prediction for these inputs.</p>
                    <p>Please try different parameters.</p>
                </div>
            `
            return
        }

        const badgeColor = confidenceColor(data.confidenceLabel)

        resultContainer.innerHTML = `
    <h3>${formatDisplayName(crop)} Price Prediction</h3>

    <div class="predicted-price">
        Rs ${avg.toFixed(2)}/kg
    </div>

    <div class="price-range">
        Likely price range:
        Rs ${min.toFixed(2)} - Rs ${max.toFixed(2)}/kg
    </div>

    <div class="prediction-note" style="
        margin-top: 18px;
        padding: 14px;
        border-radius: 8px;
        background: #f5f9f5;
        text-align: left;
    ">

        <strong> What does this mean?</strong>

        <p style="margin: 8px 0;">
            The system expects the price to be around
            <strong>Rs ${avg.toFixed(2)} per kg</strong>.
            Based on past price patterns, the actual price
            may fall within the range shown above.
        </p>

        <p style="margin: 8px 0 0; text-align: justify;">
            <strong> Note:</strong>
            Actual market prices may change due to supply,
            demand, season and other market conditions.
            Predictions for a more distant future may be
            less reliable.
        </p>

    </div>

    <div class="prediction-meta">
        <small>
            Prediction generated on ${new Date().toLocaleDateString()}
        </small>
    </div>
`
    }
})