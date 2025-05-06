document.addEventListener('DOMContentLoaded', function() {
    // Set default date
    document.getElementById('predictionDate').valueAsDate = new Date();

    const predictionForm = document.getElementById('predictionForm');
    const predictionResult = document.getElementById('predictionResult');
    const loadingSpinner = document.getElementById('loadingSpinner');

    predictionForm.addEventListener('submit', function(e) {
        e.preventDefault();
        loadingSpinner.style.display = 'flex';

        // Get form values
        const crop = document.getElementById('cropType').value;
        const season = document.getElementById('season').value;
        const region = document.getElementById('region').value;
        const rainfall = document.getElementById('rainfall').value;
        const temperature = document.getElementById('temperature').value;
        const soilType = document.getElementById('soilType').value;
        const predictionDate = document.getElementById('predictionDate').value;

        // Validate inputs
        if (!predictionDate) {
            showError("Please select a valid date");
            return;
        }

        // Prepare data
        const predictionData = {
            Crop: formatName(crop),
            Season: formatName(season),
            Region: formatName(region),
            "Rainfall (mm)": parseFloat(rainfall) || 0,
            "Temperature (°C)": parseFloat(temperature) || 0,
            "Soil Type": formatName(soilType),
            "Date": new Date(predictionDate).toISOString().split('T')[0],
            "Holiday": 0,
            "Transport Cost": 0.0,
            "Demand Indicator": 1
        };

        console.log("Sending:", predictionData);

        // API call
        fetch('/api/predict', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(predictionData)
        })
            .then(handleResponse)
            .catch(handleError);
    });

    function formatName(str) {
        return str.charAt(0).toUpperCase() + str.slice(1).toLowerCase();
    }

    function handleResponse(response) {
        if (!response.ok) {
            return response.text().then(text => { throw new Error(text) });
        }
        return response.json().then(price => {
            loadingSpinner.style.display = 'none';
            displayPredictionResult(price, crop);
        });
    }

    function handleError(error) {
        loadingSpinner.style.display = 'none';
        showError(error.message || "Request failed");
        console.error('Error:', error);
    }

    function showError(message) {
        predictionResult.querySelector('.result-container').innerHTML = `
            <div class="error-message">
                <p>Error: ${message}</p>
                <p>Please check your inputs and try again.</p>
            </div>
        `;
    }

    function displayPredictionResult(price, crop) {
        const resultContainer = predictionResult.querySelector('.result-container');
        const predictedPrice = parseFloat(price).toFixed(2);
        const range = (price * 0.05).toFixed(2);

        resultContainer.innerHTML = `
            <h3>${formatName(crop)} Price Prediction</h3>
            <div class="predicted-price">Rs ${predictedPrice}/kg</div>
            <div class="price-range">
                (± Rs ${range})
            </div>
            <p class="prediction-note">
                Based on current market trends and historical data.<br>
                <small>Actual prices may vary.</small>
            </p>
        `;
    }
});