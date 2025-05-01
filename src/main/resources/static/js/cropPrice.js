document.addEventListener('DOMContentLoaded', function() {
    const predictionForm = document.getElementById('predictionForm');
    const predictionResult = document.getElementById('predictionResult');
    const loadingSpinner = document.getElementById('loadingSpinner');

    predictionForm.addEventListener('submit', function(e) {
        e.preventDefault();

        // Show loading spinner
        loadingSpinner.style.display = 'flex';

        // Get form values
        const cropType = document.getElementById('cropType').value;
        const season = document.getElementById('season').value;
        const region = document.getElementById('region').value;
        const rainfall = document.getElementById('rainfall').value;
        const temperature = document.getElementById('temperature').value;
        const soilType = document.getElementById('soilType').value;

        // Prepare data for API request
        const predictionData = {
            cropType: cropType,
            season: season,
            region: region,
            rainfall: parseFloat(rainfall),
            temperature: parseFloat(temperature),
            soilType: soilType
        };

        // Make API request to Spring Boot backend
        fetch('http://localhost:8080/api/predict', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(predictionData)
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error('Network response was not ok');
                }
                return response.json();
            })
            .then(data => {
                // Hide loading spinner
                loadingSpinner.style.display = 'none';

                // Display prediction result
                displayPredictionResult(data, cropType);
            })
            .catch(error => {
                // Hide loading spinner
                loadingSpinner.style.display = 'none';

                // Display error message
                predictionResult.querySelector('.result-container').innerHTML = `
                <div class="error-message">
                    <p>Sorry, there was an error processing your request. Please try again later.</p>
                    <p>Error: ${error.message}</p>
                </div>
            `;
            });
    });

    function displayPredictionResult(data, cropType) {
        const resultContainer = predictionResult.querySelector('.result-container');

        // Format the predicted price with 2 decimal places
        const predictedPrice = parseFloat(data.predictedPrice).toFixed(2);
        const lowerRange = (parseFloat(data.predictedPrice) * 0.95).toFixed(2);
        const upperRange = (parseFloat(data.predictedPrice) * 1.05).toFixed(2);

        resultContainer.innerHTML = `
            <h3>Predicted Price for ${cropType.charAt(0).toUpperCase() + cropType.slice(1)}</h3>
            <div class="predicted-price">₹${predictedPrice}/kg</div>
            <p>Based on the provided information, our prediction model estimates the market price for your crop.</p>
            <div class="price-range">
                <span>Price Range: ₹${lowerRange} - ₹${upperRange}</span>
            </div>
            <p class="prediction-note">Note: This prediction is based on historical data and market trends. Actual prices may vary.</p>
        `;
    }
});