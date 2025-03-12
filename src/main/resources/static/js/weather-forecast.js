// Wait for DOM to be fully loaded
document.addEventListener("DOMContentLoaded", () => {
    // Mobile menu toggle
    const mobileMenu = document.getElementById("mobile-menu")
    const navMenu = document.querySelector(".nav-menu")
  
    if (mobileMenu) {
      mobileMenu.addEventListener("click", () => {
        mobileMenu.classList.toggle("active")
        navMenu.classList.toggle("active")
      })
    }
  
    // Location search functionality
    const locationSearch = document.getElementById("locationSearch")
    const searchButton = document.getElementById("searchButton")
    const useCurrentLocationButton = document.getElementById("useCurrentLocation")
  
    if (searchButton && locationSearch) {
      searchButton.addEventListener("click", () => {
        const location = locationSearch.value.trim()
        if (location) {
          loadWeatherData(location)
        } else {
          alert("Please enter a location")
        }
      })
  
      locationSearch.addEventListener("keypress", (e) => {
        if (e.key === "Enter") {
          const location = locationSearch.value.trim()
          if (location) {
            loadWeatherData(location)
          } else {
            alert("Please enter a location")
          }
        }
      })
    }
  
    if (useCurrentLocationButton) {
      useCurrentLocationButton.addEventListener("click", () => {
        if (navigator.geolocation) {
          navigator.geolocation.getCurrentPosition(
            (position) => {
              const lat = position.coords.latitude
              const lon = position.coords.longitude
              loadWeatherData(`${lat},${lon}`)
              reverseGeocode(lat, lon)
            },
            (error) => {
              console.error("Error getting location:", error)
              alert("Unable to get your current location. Please enter a location manually.")
            }
          )
        } else {
          alert("Geolocation is not supported by your browser. Please enter a location manually.")
        }
      })
    }
  
    // Load default weather data
    loadWeatherData("Farm Location")
  
    // Initialize charts
    initCharts()
  
    // Impact tabs functionality
    const impactTabs = document.querySelectorAll(".impact-tab")
  
    if (impactTabs.length > 0) {
      impactTabs.forEach((tab) => {
        tab.addEventListener("click", function () {
          // Update active tab
          impactTabs.forEach((t) => t.classList.remove("active"))
          this.classList.add("active")
  
          // Filter impact cards by crop
          const crop = this.getAttribute("data-crop")
          filterImpactCards(crop)
        })
      })
    }
  
    // Map type buttons functionality
    const mapTypeButtons = document.querySelectorAll(".map-type-btn")
  
    if (mapTypeButtons.length > 0) {
      mapTypeButtons.forEach((btn) => {
        btn.addEventListener("click", function () {
          // Update active button
          mapTypeButtons.forEach((b) => b.classList.remove("active"))
          this.classList.add("active")
  
          // Change map type
          const mapType = this.getAttribute("data-map")
          changeMapType(mapType)
        })
      })
    }
  
    // Time slider functionality
    const timeSlider = document.getElementById("timeSlider")
    const timeDisplay = document.getElementById("timeDisplay")
  
    if (timeSlider && timeDisplay) {
      timeSlider.addEventListener("input", function () {
        const value = parseInt(this.value)
        updateTimeDisplay(value)
        updateMapTime(value)
      })
    }
  
    // Date range selector functionality
    const dateRange = document.getElementById("dateRange")
  
    if (dateRange) {
      dateRange.addEventListener("change", function () {
        const days = parseInt(this.value)
        updateCharts(days)
      })
    }
  
    // Notification form functionality
    const notificationForm = document.getElementById("notificationForm")
    const alertType = document.getElementById("alertType")
    const thresholdUnit = document.getElementById("thresholdUnit")
  
    if (alertType && thresholdUnit) {
      alertType.addEventListener("change", function () {
        updateThresholdUnit(this.value)
      })
    }
  
    if (notificationForm) {
      notificationForm.addEventListener("submit", function (e) {
        e.preventDefault()
        
        // Get form data
        const type = alertType.value
        const threshold = document.getElementById("thresholdValue").value
        const method = document.getElementById("notificationMethod").value
        
        // Add notification
        addNotification(type, threshold, method)
        
        // Reset form
        this.reset()
      })
    }
  })
  
  // Load weather data
  function loadWeatherData(location) {
    // Show loading state
    const currentWeatherCard = document.getElementById("currentWeatherCard")
    if (currentWeatherCard) {
      currentWeatherCard.innerHTML = `
        <div class="weather-loading">
          <i class="fas fa-spinner fa-pulse"></i>
          <p>Loading weather data for ${location}...</p>
        </div>
      `
    }
  
    // In a real application, this would fetch data from a weather API
    // For this demo, we'll simulate loading with a timeout and use sample data
    setTimeout(() => {
      // Load current weather
      loadCurrentWeather(location)
      
      // Load forecast
      loadForecast()
      
      // Load alerts
      loadAlerts()
      
      // Load impact analysis
      loadImpactAnalysis()
    }, 1500)
  }
  
  // Reverse geocode coordinates to get location name
  function reverseGeocode(lat, lon) {
    // In a real application, this would use a geocoding API
    // For this demo, we'll just update the input with the coordinates
    const locationSearch = document.getElementById("locationSearch")
    if (locationSearch) {
      locationSearch.value = `Latitude: ${lat.toFixed(4)}, Longitude: ${lon.toFixed(4)}`
    }
  }
  
  // Load current weather
  function loadCurrentWeather(location) {
    const currentWeatherCard = document.getElementById("currentWeatherCard")
    if (!currentWeatherCard) return
  
    // Sample current weather data
    const currentWeather = {
      temperature: 28,
      feelsLike: 30,
      description: "Partly Cloudy",
      icon: "cloud-sun",
      humidity: 65,
      windSpeed: 12,
      windDirection: "NE",
      pressure: 1012,
      visibility: 10,
      uvIndex: 7,
      dewPoint: 20,
      precipitation: 0,
      soilMoisture: 42,
      soilTemperature: 24,
      growingDegreeDays: 1850,
      chillHours: 0,
      evapotranspiration: 5.2,
      lastUpdate: new Date()
    }
  
    // Format last update time
    const formattedTime = currentWeather.lastUpdate.toLocaleTimeString("en-US", {
      hour: "numeric",
      minute: "numeric",
      hour12: true
    })
  
    // Set current weather HTML
    currentWeatherCard.innerHTML = `
      <div class="current-weather-main">
        <div class="current-weather-icon">
          <i class="fas fa-${currentWeather.icon}"></i>
        </div>
        <div class="current-weather-info">
          <h2>${currentWeather.temperature}°C <span>Feels like ${currentWeather.feelsLike}°C</span></h2>
          <div class="current-weather-location">
            <i class="fas fa-map-marker-alt"></i>
            <span>${location}</span>
          </div>
          <div class="current-weather-description">${currentWeather.description}</div>
          <div class="current-weather-update">Last updated: ${formattedTime}</div>
        </div>
      </div>
      <div class="current-weather-details">
        <div class="weather-detail-item">
          <div class="weather-detail-icon">
            <i class="fas fa-tint"></i>
          </div>
          <div class="weather-detail-value">${currentWeather.humidity}%</div>
          <div class="weather-detail-label">Humidity</div>
        </div>
        <div class="weather-detail-item">
          <div class="weather-detail-icon">
            <i class="fas fa-wind"></i>
          </div>
          <div class="weather-detail-value">${currentWeather.windSpeed} km/h</div>
          <div class="weather-detail-label">Wind (${currentWeather.windDirection})</div>
        </div>
        <div class="weather-detail-item">
          <div class="weather-detail-icon">
            <i class="fas fa-compress-alt"></i>
          </div>
          <div class="weather-detail-value">${currentWeather.pressure} hPa</div>
          <div class="weather-detail-label">Pressure</div>
        </div>
        <div class="weather-detail-item">
          <div class="weather-detail-icon">
            <i class="fas fa-eye"></i>
          </div>
          <div class="weather-detail-value">${currentWeather.visibility} km</div>
          <div class="weather-detail-label">Visibility</div>
        </div>
        <div class="weather-detail-item">
          <div class="weather-detail-icon">
            <i class="fas fa-sun"></i>
          </div>
          <div class="weather-detail-value">${currentWeather.uvIndex}</div>
          <div class="weather-detail-label">UV Index</div>
        </div>
        <div class="weather-detail-item">
          <div class="weather-detail-icon">
            <i class="fas fa-water"></i>
          </div>
          <div class="weather-detail-value">${currentWeather.dewPoint}°C</div>
          <div class="weather-detail-label">Dew Point</div>
        </div>
      </div>
      <div class="current-weather-agricultural">
        <h3>Agricultural Metrics</h3>
        <div class="agricultural-metrics">
          <div class="agricultural-metric">
            <div class="agricultural-metric-icon">
              <i class="fas fa-seedling"></i>
            </div>
            <div class="agricultural-metric-content">
              <div class="agricultural-metric-label">Growing Degree Days (Base 10°C)</div>
              <div class="agricultural-metric-value">${currentWeather.growingDegreeDays} GDD</div>
            </div>
          </div>
          <div class="agricultural-metric">
            <div class="agricultural-metric-icon">
              <i class="fas fa-thermometer-empty"></i>
            </div>
            <div class="agricultural-metric-content">
              <div class="agricultural-metric-label">Chill Hours</div>
              <div class="agricultural-metric-value">${currentWeather.chillHours} hours</div>
            </div>
          </div>
          <div class="agricultural-metric">
            <div class="agricultural-metric-icon">
              <i class="fas fa-mountain"></i>
            </div>
            <div class="agricultural-metric-content">
              <div class="agricultural-metric-label">Soil Moisture</div>
              <div class="agricultural-metric-value">${currentWeather.soilMoisture}%</div>
            </div>
          </div>
          <div class="agricultural-metric">
            <div class="agricultural-metric-icon">
              <i class="fas fa-temperature-high"></i>
            </div>
            <div class="agricultural-metric-content">
              <div class="agricultural-metric-label">Soil Temperature</div>
              <div class="agricultural-metric-value">${currentWeather.soilTemperature}°C</div>
            </div>
          </div>
          <div class="agricultural-metric">
            <div class="agricultural-metric-icon">
              <i class="fas fa-cloud-rain"></i>
            </div>
            <div class="agricultural-metric-content">
              <div class="agricultural-metric-label">Precipitation (24h)</div>
              <div class="agricultural-metric-value">${currentWeather.precipitation} mm</div>
            </div>
          </div>
          <div class="agricultural-metric">
            <div class="agricultural-metric-icon">
              <i class="fas fa-tint-slash"></i>
            </div>
            <div class="agricultural-metric-content">
              <div class="agricultural-metric-label">Evapotranspiration (24h)</div>
              <div class="agricultural-metric-value">${currentWeather.evapotranspiration} mm</div>
            </div>
          </div>
        </div>
      </div>
    `
  }
  
  // Load forecast
  function loadForecast() {
    const forecastContainer = document.getElementById("forecastContainer")
    if (!forecastContainer) return
  
    // Clear container
    forecastContainer.innerHTML = ""
  
    // Sample forecast data
    const forecast = [
      {
        day: "Today",
        date: "Jun 5",
        icon: "sun",
        highTemp: 28,
        lowTemp: 18,
        description: "Sunny",
        precipitation: "0%",
        humidity: "60%",
        wind: "10 km/h"
      },
      {
        day: "Tomorrow",
        date: "Jun 6",
        icon: "cloud-sun",
        highTemp: 26,
        lowTemp: 17,
        description: "Partly Cloudy",
        precipitation: "10%",
        humidity: "65%",
        wind: "12 km/h"
      },
      {
        day: "Wednesday",
        date: "Jun 7",
        icon: "cloud",
        highTemp: 24,
        lowTemp: 16,
        description: "Cloudy",
        precipitation: "20%",
        humidity: "70%",
        wind: "15 km/h"
      },
      {
        day: "Thursday",
        date: "Jun 8",
        icon: "cloud-showers-heavy",
        highTemp: 22,
        lowTemp: 15,
        description: "Rain",
        precipitation: "80%",
        humidity: "85%",
        wind: "20 km/h"
      },
      {
        day: "Friday",
        date: "Jun 9",
        icon: "cloud-rain",
        highTemp: 20,
        lowTemp: 14,
        description: "Light Rain",
        precipitation: "60%",
        humidity: "80%",
        wind: "18 km/h"
      },
      {
        day: "Saturday",
        date: "Jun 10",
        icon: "cloud-sun",
        highTemp: 23,
        lowTemp: 15,
        description: "Partly Cloudy",
        precipitation: "20%",
        humidity: "75%",
        wind: "12 km/h"
      },
      {
        day: "Sunday",
        date: "Jun 11",
        icon: "sun",
        highTemp: 25,
        lowTemp: 16,
        description: "Sunny",
        precipitation: "0%",
        humidity: "65%",
        wind: "10 km/h"
      }
    ]
  
    // Create forecast cards
    forecast.forEach(day => {
      const forecastCard = document.createElement("div")
      forecastCard.className = "forecast-card"
      forecastCard.innerHTML = `
        <div class="forecast-day">${day.day}</div>
        <div class="forecast-date">${day.date}</div>
        <div class="forecast-icon">
          <i class="fas fa-${day.icon}"></i>
        </div>
        <div class="forecast-temp">
          <div class="forecast-high">${day.highTemp}°</div>
          <div class="forecast-low">${day.lowTemp}°</div>
        </div>
        <div class="forecast-description">${day.description}</div>
        <div class="forecast-details">
          <div class="forecast-detail">
            <span>Precipitation:</span>
            <span>${day.precipitation}</span>
          </div>
          <div class="forecast-detail">
            <span>Humidity:</span>
            <span>${day.humidity}</span>
          </div>
          <div class="forecast-detail">
            <span>Wind:</span>
            <span>${day.wind}</span>
          </div>
        </div>
      `
      forecastContainer.appendChild(forecastCard)
    })
  }
  
  // Load alerts
  function loadAlerts() {
    const alertsContainer = document.getElementById("alertsContainer")
    if (!alertsContainer) return
  
    // Sample alerts data
    const alerts = [
      {
        type: "warning",
        title: "Heat Advisory",
        description: "Temperatures expected to exceed 30°C for the next 3 days. Consider adjusting irrigation schedules.",
        time: "Valid until Jun 8, 6:00 PM"
      },
      {
        type: "danger",
        title: "Severe Thunderstorm Watch",
        description: "Potential for severe thunderstorms with hail and strong winds on Thursday afternoon.",
        time: "Jun 8, 12:00 PM - 8:00 PM"
      },
      {
        type: "info",
        title: "Frost Risk Advisory",
        description: "Potential for light frost in low-lying areas next Monday morning. Protect sensitive crops.",
        time: "Jun 12, 2:00 AM - 8:00 AM"
      }
    ]
  
    // Check if there are alerts
    if (alerts.length === 0) {
      alertsContainer.innerHTML = `
        <div class="no-alerts">
          <i class="fas fa-check-circle"></i>
          <p>No active weather alerts for your area.</p>
        </div>
      `
      return
    }
  
    // Clear container
    alertsContainer.innerHTML = ""
  
    // Create alert cards
    alerts.forEach(alert => {
      const alertCard = document.createElement("div")
      alertCard.className = `alert-card ${alert.type}`
      alertCard.innerHTML = `
        <div class="alert-icon">
          <i class="fas fa-${alert.type === 'warning' ? 'exclamation-triangle' : alert.type === 'danger' ? 'exclamation-circle' : 'info-circle'}"></i>
        </div>
        <div class="alert-content">
          <div class="alert-title">${alert.title}</div>
          <div class="alert-description">${alert.description}</div>
          <div class="alert-time">${alert.time}</div>
        </div>
        <div class="alert-actions">
          <button class="alert-btn dismiss">Dismiss</button>
          <button class="alert-btn details">Details</button>
        </div>
      `
      alertsContainer.appendChild(alertCard)
    })
  
    // Add event listeners to alert buttons
    const dismissButtons = document.querySelectorAll(".alert-btn.dismiss")
    dismissButtons.forEach(button => {
      button.addEventListener("click", function() {
        const alertCard = this.closest(".alert-card")
        alertCard.style.display = "none"
      })
    })
  
    const detailButtons = document.querySelectorAll(".alert-btn.details")
    detailButtons.forEach(button => {
      button.addEventListener("click", function() {
        const alertTitle = this.closest(".alert-card").querySelector(".alert-title").textContent
        alert(`Detailed information for "${alertTitle}" would be shown here.`)
      })
    })
  }
  
  // Load impact analysis
  function loadImpactAnalysis() {
    const impactContainer = document.getElementById("impactContainer")
    if (!impactContainer) return
  
    // Sample impact data
    const impacts = [
      {
        title: "Heat Stress Risk",
        icon: "temperature-high",
        description: "Current high temperatures may cause heat stress in crops. Consider increasing irrigation frequency and applying shade cloth where possible.",
        severity: "medium",
        severityValue: "Moderate",
        crops: ["all", "corn", "vegetables"]
      },
      {
        title: "Disease Pressure",
        icon: "disease",
        description: "Humid conditions increase risk of fungal diseases. Monitor crops closely and consider preventative fungicide application.",
        severity: "high",
        severityValue: "High",
        crops: ["all", "wheat", "vegetables"]
      },
      {
        title: "Irrigation Needs",
        icon: "tint",
        description: "Soil moisture levels are adequate but expected to decline with forecasted heat. Plan irrigation accordingly.",
        severity: "low",
        severityValue: "Low",
        crops: ["all", "corn", "soybeans", "vegetables"]
      },
      {
        title: "Harvest Conditions",
        icon: "tractor",
        description: "Favorable conditions for harvest operations in the next 3 days, followed by potential rain on Thursday.",
        severity: "low",
        severityValue: "Low",
        crops: ["all", "wheat"]
      }
    ]
  
    // Clear container
    impactContainer.innerHTML = ""
  
    // Create impact cards
    impacts.forEach(impact => {
      const impactCard = document.createElement("div")
      impactCard.className = "impact-card"
      impactCard.setAttribute("data-crops", impact.crops.join(","))
      impactCard.innerHTML = `
        <div class="impact-header">
          <div class="impact-icon">
            <i class="fas fa-${impact.icon}"></i>
          </div>
          <div class="impact-title">${impact.title}</div>
        </div>
        <div class="impact-description">${impact.description}</div>
        <div class="impact-severity">
          <div class="severity-label">Impact Level:</div>
          <div class="severity-indicator">
            <div class="severity-fill ${impact.severity}"></div>
          </div>
          <div class="severity-value ${impact.severity}">${impact.severityValue}</div>
        </div>
      `
      impactContainer.appendChild(impactCard)
    })
  }
  
  // Filter impact cards by crop
  function filterImpactCards(crop) {
    const impactCards = document.querySelectorAll(".impact-card")
    if (!impactCards.length) return
  
    impactCards.forEach(card => {
      const crops = card.getAttribute("data-crops").split(",")
      if (crop === "all" || crops.includes(crop)) {
        card.style.display = "flex"
      } else {
        card.style.display = "none"
      }
    })
  }
  
  // Change map type
  function changeMapType(mapType) {
    const weatherMap = document.getElementById("weatherMap")
    const mapLegend = document.querySelector(".map-legend")
    if (!weatherMap || !mapLegend) return
  
    // Update map image (in a real app, this would load a different map)
    const placeholderMap = weatherMap.querySelector(".placeholder-map")
    if (placeholderMap) {
      placeholderMap.src = `/placeholder.svg?height=400&width=800&text=${mapType.charAt(0).toUpperCase() + mapType.slice(1)} Map`
    }
  
    // Update legend
    const legendGradient = mapLegend.querySelector(".legend-gradient")
    const legendTitle = mapLegend.querySelector("h4")
    
    if (legendGradient && legendTitle) {
      legendGradient.className = "legend-gradient"
      
      switch (mapType) {
        case "precipitation":
          legendTitle.textContent = "Precipitation (mm)"
          legendGradient.classList.add("precipitation-gradient")
          break
        case "temperature":
          legendTitle.textContent = "Temperature (°C)"
          legendGradient.style.background = "linear-gradient(to right, #9ed8db, #fffda1, #f69f5c, #ee6256, #9e0142)"
          break
        case "wind":
          legendTitle.textContent = "Wind Speed (km/h)"
          legendGradient.style.background = "linear-gradient(to right, #f7fcf5, #c7e9c0, #74c476, #31a354, #006d2c)"
          break
        case "humidity":
          legendTitle.textContent = "Humidity (%)"
          legendGradient.style.background = "linear-gradient(to right, #f7fbff, #c8ddf0, #73b3d8, #2878b8, #08306b)"
          break
      }
    }
  }
  
  // Update time display
  function updateTimeDisplay(value) {
    const timeDisplay = document.getElementById("timeDisplay")
    if (!timeDisplay) return
  
    if (value === 0) {
      timeDisplay.textContent = "Now"
    } else {
      timeDisplay.textContent = `+${value}h`
    }
  }
  
  // Update map time
  function updateMapTime(value) {
    // In a real app, this would update the map to show the forecast for the selected time
    const weatherMap = document.getElementById("weatherMap")
    if (!weatherMap) return
  
    const placeholderMap = weatherMap.querySelector(".placeholder-map")
    if (placeholderMap) {
      const currentMapType = document.querySelector(".map-type-btn.active").getAttribute("data-map")
      placeholderMap.src = `/placeholder.svg?height=400&width=800&text=${currentMapType.charAt(0).toUpperCase() + currentMapType.slice(1)} Map (${value === 0 ? 'Now' : '+' + value + 'h'})`
    }
  }
  
  // Initialize charts
  function initCharts() {
    // Temperature chart
    const temperatureCtx = document.getElementById("temperatureChart")
    if (temperatureCtx) {
      new Chart(temperatureCtx, {
        type: "line",
        data: {
          labels: generateDateLabels(30),
          datasets: [
            {
              label: "High Temperature (°C)",
              data: generateRandomData(30, 25, 35),
              borderColor: "#f44336",
              backgroundColor: "rgba(244, 67, 54, 0.1)",
              fill: false,
              tension: 0.4
            },
            {
              label: "Low Temperature (°C)",
              data: generateRandomData(30, 15, 25),
              borderColor: "#2196f3",
              backgroundColor: "rgba(33, 150, 243, 0.1)",
              fill: false,
              tension: 0.4
            }
          ]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: "top"
            }
          },
          scales: {
            y: {
              beginAtZero: false
            }
          }
        }
      })
    }
  
    // Precipitation chart
    const precipitationCtx = document.getElementById("precipitationChart")
    if (precipitationCtx) {
      new Chart(precipitationCtx, {
        type: "bar",
        data: {
          labels: generateDateLabels(30),
          datasets: [
            {
              label: "Precipitation (mm)",
              data: generateRandomData(30, 0, 20, true),
              backgroundColor: "#2196f3"
            }
          ]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: "top"
            }
          },
          scales: {
            y: {
              beginAtZero: true
            }
          }
        }
      })
    }
  
    // Growing Degree Days chart
    const gddCtx = document.getElementById("gddChart")
    if (gddCtx) {
      new Chart(gddCtx, {
        type: "line",
        data: {
          labels: generateDateLabels(30),
          datasets: [
            {
              label: "Daily GDD",
              data: generateRandomData(30, 5, 15),
              borderColor: "#4caf50",
              backgroundColor: "rgba(76, 175, 80, 0.1)",
              fill: false,
              tension: 0.4
            },
            {
              label: "Cumulative GDD",
              data: generateCumulativeData(30, 5, 15),
              borderColor: "#ff9800",
              backgroundColor: "rgba(255, 152, 0, 0.1)",
              fill: true,
              tension: 0.4
            }
          ]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: "top"
            }
          },
          scales: {
            y: {
              beginAtZero: true
            }
          }
        }
      })
    }
  
    // Soil Moisture chart
    const soilMoistureCtx = document.getElementById("soilMoistureChart")
    if (soilMoistureCtx) {
      new Chart(soilMoistureCtx, {
        type: "line",
        data: {
          labels: generateDateLabels(30),
          datasets: [
            {
              label: "Soil Moisture (%)",
              data: generateRandomData(30, 30, 60),
              borderColor: "#8d6e63",
              backgroundColor: "rgba(141, 110, 99, 0.1)",
              fill: true,
              tension: 0.4
            },
            {
              label: "Field Capacity",
              data: Array(30).fill(55),
              borderColor: "#4caf50",
              borderDash: [5, 5],
              fill: false
            },
            {
              label: "Wilting Point",
              data: Array(30).fill(25),
              borderColor: "#f44336",
              borderDash: [5, 5],
              fill: false
            }
          ]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: "top"
            }
          },
          scales: {
            y: {
              beginAtZero: false
            }
          }
        }
      })
    }
  }
  
  // Update charts based on selected date range
  function updateCharts(days) {
    // In a real app, this would fetch new data and update the charts
    // For this demo, we'll just simulate it with an alert
    alert(`Charts would be updated to show data for the last ${days} days.`)
  }
  
  // Generate random data for charts
  function generateRandomData(count, min, max, allowZero = false) {
    return Array.from({ length: count }, () => {
      const value = Math.random() * (max - min) + min
      return allowZero && Math.random() > 0.7 ? 0 : Math.round(value * 10) / 10
    })
  }
  
  // Generate cumulative data for charts
  function generateCumulativeData(count, min, max) {
    const dailyData = generateRandomData(count, min, max)
    let cumulative = 0
    return dailyData.map(value => {
      cumulative += value
      return Math.round(cumulative * 10) / 10
    })
  }
  