document.getElementById("recommendForm").addEventListener("submit", function(e) {
    e.preventDefault();

    const data = {
        nitrogen: document.getElementById("nitrogen").value,
        phosphorus: document.getElementById("phosphorus").value,
        potassium: document.getElementById("potassium").value,
        temperature: document.getElementById("temperature").value,
        humidity: document.getElementById("humidity").value,
        ph: document.getElementById("ph").value,
        rainfall: document.getElementById("rainfall").value
    };

    document.getElementById("loadingSpinner").style.display = "block";

    fetch("/api/recommend-crop", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(data)
    })
        .then(res => res.json())
        .then(result => {
            document.getElementById("loadingSpinner").style.display = "none";
            document.getElementById("recommendResult").innerHTML = `
            <h2>Recommended Crop</h2>
            <div class="result-container">
                <h3>${result.crop}</h3>
                <p>Confidence: ${result.confidence}%</p>
            </div>
        `;
        })
        .catch(() => {
            document.getElementById("loadingSpinner").style.display = "none";
            Swal.fire("Error", "Unable to get recommendation", "error");
        });
});