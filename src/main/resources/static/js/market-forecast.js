document.addEventListener('DOMContentLoaded', function() {
    // Set default date
    document.getElementById('predictionDate').valueAsDate = new Date();

    const predictionForm = document.getElementById('predictionForm');
    const predictionResult = document.getElementById('predictionResult');
    const loadingSpinner = document.getElementById('loadingSpinner');
    const predictBtn = document.getElementById('predictBtn');

    predictionForm.addEventListener('submit', function(e) {
        e.preventDefault();

        const isLoggedIn = document.getElementById('isLoggedIn').value === "true";
        if (!isLoggedIn) {
            Swal.fire({
                icon: 'warning',
                title: 'Hold on!',
                text: 'Please login to predict prices.',
                confirmButtonText: 'Login Now',
                confirmButtonColor: '#3085d6',
                footer: '<a href="/login">Click here to login</a>'
            });
            return;
        }


        loadingSpinner.style.display = 'flex';

        // Get all form values
        const formValues = {
            crop: document.getElementById('cropType').value,
            season: document.getElementById('season').value,
            region: document.getElementById('region').value,
            rainfall: document.getElementById('rainfall').value,
            temperature: document.getElementById('temperature').value,
            soilType: document.getElementById('soilType').value,
            date: document.getElementById('predictionDate').value,
            transportCost: document.getElementById('transportCost').value,
            demandIndicator: document.getElementById('demandIndicator').value
        };

        // Validate required fields
        const missingFields = Object.entries(formValues)
            .filter(([key, value]) => !value && key !== 'holiday')
            .map(([key]) => key);

        if (missingFields.length > 0) {
            showError(`Missing required fields: ${missingFields.join(', ')}`);
            loadingSpinner.style.display = 'none';
            return;
        }

        // Prepare data with type conversion
        const predictionData = {
            crop: formatName(formValues.crop),
            season: formatName(formValues.season),
            region: formatName(formValues.region),
            rainfall: safeParseFloat(formValues.rainfall, 0),
            temperature: safeParseFloat(formValues.temperature, 0),
            soilType: formatName(formValues.soilType),
            date: new Date(formValues.date).toISOString().split('T')[0],
            holiday: 0,
            transportCost: safeParseFloat(formValues.transportCost, 5.0),
            demandIndicator: safeParseFloat(formValues.demandIndicator, 5)
        };

        console.log("Sending prediction request:", predictionData);

        // API call with timeout
        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), 10000);

        fetch('/api/predict', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                Crop: predictionData.crop,
                Season: predictionData.season,
                Region: predictionData.region,
                Rainfall: predictionData.rainfall,
                Temperature: predictionData.temperature,
                "Soil Type": predictionData.soilType,
                Date: predictionData.date,
                Holiday: predictionData.holiday,
                "Transport Cost": predictionData.transportCost,
                "Demand Indicator": predictionData.demandIndicator
            }),
            signal: controller.signal
        })
            .then(handleResponse)
            .then(data => displayPredictionResult(data.predictedPrice, predictionData.crop))
            .catch(handleError)
            .finally(() => {
                clearTimeout(timeoutId);
                loadingSpinner.style.display = 'none';
            });
    });

    // Helper functions
    function formatName(str) {
        return str ? str.charAt(0).toUpperCase() + str.slice(1).toLowerCase() : '';
    }

    function safeParseFloat(value, defaultValue) {
        const parsed = parseFloat(value);
        return !isNaN(parsed) ? parsed : defaultValue;
    }

    function safeParseInt(value, defaultValue) {
        const parsed = parseInt(value);
        return !isNaN(parsed) ? parsed : defaultValue;
    }

    function handleResponse(response) {
        if (!response.ok) {
            return response.text().then(text => {
                throw new Error(text || `Request failed with status ${response.status}`);
            });
        }
        return response.json();
    }

    function handleError(error) {
        const message = error.name === 'AbortError'
            ? "Request timed out. Please try again."
            : error.message || "Failed to get prediction. Please try again.";

        showError(message);
        console.error('Prediction error:', error);
    }

    function showError(message) {
        predictionResult.querySelector('.result-container').innerHTML = `
            <div class="error-message">
                <p>${message}</p>
                <p>Please check your inputs and try again.</p>
            </div>
        `;
    }

    function displayPredictionResult(price, crop) {
        const resultContainer = predictionResult.querySelector('.result-container');
        const numericPrice = typeof price === 'string' ? parseFloat(price) : price;

        if (isNaN(numericPrice)) {
            resultContainer.innerHTML = `
                <div class="error-message">
                    <h3>Prediction Unavailable</h3>
                    <p>We couldn't generate a prediction for these inputs.</p>
                    <p>Please try different parameters.</p>
                </div>
            `;
            return;
        }

        resultContainer.innerHTML = `
            <h3>${formatName(crop)} Price Prediction</h3>
            <div class="predicted-price">Rs ${numericPrice.toFixed(2)}/kg</div>
            <div class="price-range">(± Rs ${(numericPrice * 0.05).toFixed(2)})</div>
            <p class="prediction-note">
                Based on current market trends and historical data.<br>
                <small>Actual prices may vary.</small>
            </p>
            <div class="prediction-meta">
                <small>Prediction generated on ${new Date().toLocaleDateString()}</small>
            </div>
        `;
    }
});

//for date
const today = new Date();
const yyyy = today.getFullYear();
const mm = String(today.getMonth() + 1).padStart(2, '0');
const dd = String(today.getDate()).padStart(2, '0');

// Format today's date as YYYY-MM-DD
const minDate = `${yyyy}-${mm}-${dd}`;

// Calculate the max date (1 year from today)
const maxDate = new Date(today);
maxDate.setFullYear(maxDate.getFullYear() + 1);
const maxFormatted = maxDate.toISOString().split('T')[0];

// Set min and max attributes on the date input
const input = document.getElementById('predictionDate');
input.setAttribute('min', minDate);
input.setAttribute('max', maxFormatted);

