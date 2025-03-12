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
  
    // Smooth scrolling for navigation links
    document.querySelectorAll('a[href^="#"]').forEach((anchor) => {
      anchor.addEventListener("click", function (e) {
        e.preventDefault()
  
        // Close mobile menu if open
        if (navMenu.classList.contains("active")) {
          navMenu.classList.remove("active")
          mobileMenu.classList.remove("active")
        }
  
        const targetId = this.getAttribute("href")
        const targetElement = document.querySelector(targetId)
  
        if (targetElement) {
          window.scrollTo({
            top: targetElement.offsetTop - 70, // Adjust for fixed header
            behavior: "smooth",
          })
        }
      })
    })
  
    // Search functionality
    const searchInput = document.getElementById("guidesSearch")
    const searchButton = document.getElementById("searchButton")
  
    if (searchButton && searchInput) {
      searchButton.addEventListener("click", () => {
        performSearch(searchInput.value)
      })
  
      searchInput.addEventListener("keypress", (e) => {
        if (e.key === "Enter") {
          performSearch(searchInput.value)
        }
      })
    }
  
    // Load guides data
    loadSeasonalGuides()
    loadCropGuides()
    loadSoilGuides()
    loadPestGuides()
    loadSustainableGuides()
    loadEquipmentGuides()
  
    // Filter functionality for seasonal guides
    const seasonFilterButtons = document.querySelectorAll(".filter-btn[data-season]")
  
    if (seasonFilterButtons.length > 0) {
      seasonFilterButtons.forEach((button) => {
        button.addEventListener("click", function () {
          const season = this.getAttribute("data-season")
  
          // Update active button
          seasonFilterButtons.forEach((btn) => btn.classList.remove("active"))
          this.classList.add("active")
  
          // Filter guides
          filterGuides("seasonalGuides", "season", season)
        })
      })
    }
  
    // Filter functionality for crop guides
    const cropFilterButtons = document.querySelectorAll(".filter-btn[data-crop]")
  
    if (cropFilterButtons.length > 0) {
      cropFilterButtons.forEach((button) => {
        button.addEventListener("click", function () {
          const crop = this.getAttribute("data-crop")
  
          // Update active button
          cropFilterButtons.forEach((btn) => btn.classList.remove("active"))
          this.classList.add("active")
  
          // Filter guides
          filterGuides("cropGuides", "type", crop)
        })
      })
    }
  
    // Newsletter form submission
    const newsletterForm = document.getElementById("newsletterForm")
  
    if (newsletterForm) {
      newsletterForm.addEventListener("submit", function (e) {
        e.preventDefault()
  
        // Get email
        const email = this.querySelector('input[type="email"]').value
  
        // Simulate form submission
        alert(`Thank you for subscribing with ${email}! You'll now receive our latest farming guides and tips.`)
  
        // Reset form
        this.reset()
      })
    }
  })
  
  // Perform search
  function performSearch(query) {
    if (!query.trim()) {
      alert("Please enter a search term")
      return
    }
  
    // In a real application, this would search the database
    // For this demo, we'll just show an alert
    alert(`Searching for: ${query}`)
  
    // You could redirect to a search results page
    // window.location.href = `search-results.html?q=${encodeURIComponent(query)}`;
  }
  
  // Filter guides by category
  function filterGuides(containerId, filterProperty, filterValue) {
    const container = document.getElementById(containerId)
    if (!container) return
  
    const guides = container.querySelectorAll(".guide-card")
  
    guides.forEach((guide) => {
      if (filterValue === "all") {
        guide.style.display = "block"
      } else {
        const guideValue = guide.getAttribute(`data-${filterProperty}`)
        guide.style.display = guideValue === filterValue ? "block" : "none"
      }
    })
  }
  
  // Load seasonal guides
  function loadSeasonalGuides() {
    const container = document.getElementById("seasonalGuides")
    if (!container) return
  
    const seasonalGuides = [
      {
        title: "Spring Planting Guide 2025",
        image: "/placeholder.svg?height=180&width=280",
        date: "March 1, 2025",
        readTime: "15 min",
        description: "Get your fields ready for the growing season with our comprehensive spring planting guide.",
        season: "spring",
        tags: ["Soil Preparation", "Seed Selection", "Planting Times"],
      },
      {
        title: "Summer Crop Maintenance",
        image: "/placeholder.svg?height=180&width=280",
        date: "May 15, 2025",
        readTime: "12 min",
        description: "Tips for maintaining healthy crops during the hot summer months.",
        season: "summer",
        tags: ["Irrigation", "Pest Control", "Heat Stress"],
      },
      {
        title: "Fall Harvest Optimization",
        image: "/placeholder.svg?height=180&width=280",
        date: "August 20, 2025",
        readTime: "18 min",
        description: "Maximize your harvest yield with these fall harvesting techniques.",
        season: "fall",
        tags: ["Harvesting", "Storage", "Equipment"],
      },
      {
        title: "Winter Farm Maintenance",
        image: "/placeholder.svg?height=180&width=280",
        date: "November 10, 2025",
        readTime: "10 min",
        description: "Essential maintenance tasks to prepare your farm for the winter season.",
        season: "winter",
        tags: ["Equipment", "Soil Protection", "Planning"],
      },
      {
        title: "Early Spring Frost Protection",
        image: "/placeholder.svg?height=180&width=280",
        date: "February 15, 2025",
        readTime: "8 min",
        description: "Protect your early spring crops from unexpected frost damage.",
        season: "spring",
        tags: ["Frost Protection", "Row Covers", "Temperature Management"],
      },
      {
        title: "Summer Drought Management",
        image: "/placeholder.svg?height=180&width=280",
        date: "June 5, 2025",
        readTime: "14 min",
        description: "Strategies for managing crops during summer drought conditions.",
        season: "summer",
        tags: ["Water Conservation", "Irrigation", "Drought-Resistant Crops"],
      },
    ]
  
    renderGuides(container, seasonalGuides, "season")
  }
  
  // Load crop guides
  function loadCropGuides() {
    const container = document.getElementById("cropGuides")
    if (!container) return
  
    const cropGuides = [
      {
        title: "Corn Growing Guide",
        image: "/placeholder.svg?height=180&width=280",
        date: "February 25, 2025",
        readTime: "12 min",
        description: "Complete guide to growing corn, from planting to harvest.",
        type: "grains",
        tags: ["Planting", "Fertilization", "Pest Management"],
      },
      {
        title: "Tomato Cultivation Techniques",
        image: "/placeholder.svg?height=180&width=280",
        date: "March 10, 2025",
        readTime: "15 min",
        description: "Expert tips for growing healthy, high-yielding tomato plants.",
        type: "vegetables",
        tags: ["Staking", "Pruning", "Disease Prevention"],
      },
      {
        title: "Apple Orchard Management",
        image: "/placeholder.svg?height=180&width=280",
        date: "April 5, 2025",
        readTime: "20 min",
        description: "Best practices for managing a productive apple orchard.",
        type: "fruits",
        tags: ["Pruning", "Pest Control", "Harvesting"],
      },
      {
        title: "Wheat Variety Selection",
        image: "/placeholder.svg?height=180&width=280",
        date: "January 15, 2025",
        readTime: "10 min",
        description: "How to choose the right wheat varieties for your climate and soil conditions.",
        type: "grains",
        tags: ["Varieties", "Climate Adaptation", "Yield Potential"],
      },
      {
        title: "Growing Specialty Mushrooms",
        image: "/placeholder.svg?height=180&width=280",
        date: "May 20, 2025",
        readTime: "18 min",
        description: "Guide to cultivating specialty mushrooms for market.",
        type: "specialty",
        tags: ["Substrate Preparation", "Inoculation", "Harvesting"],
      },
      {
        title: "Berry Production Guide",
        image: "/placeholder.svg?height=180&width=280",
        date: "March 25, 2025",
        readTime: "14 min",
        description: "Comprehensive guide to growing strawberries, blueberries, and raspberries.",
        type: "fruits",
        tags: ["Planting", "Trellising", "Pest Management"],
      },
    ]
  
    renderGuides(container, cropGuides, "type")
  }
  
  // Load soil management guides
  function loadSoilGuides() {
    const container = document.getElementById("soilGuides")
    if (!container) return
  
    const soilGuides = [
      {
        title: "Understanding Soil pH",
        image: "/placeholder.svg?height=180&width=280",
        date: "March 10, 2025",
        readTime: "10 min",
        description: "Learn how soil pH affects nutrient availability and how to adjust it for optimal crop growth.",
        tags: ["Soil Testing", "pH Adjustment", "Nutrient Availability"],
      },
      {
        title: "Cover Crops for Soil Health",
        image: "/placeholder.svg?height=180&width=280",
        date: "April 15, 2025",
        readTime: "12 min",
        description: "How to use cover crops to improve soil structure, fertility, and prevent erosion.",
        tags: ["Cover Crops", "Soil Structure", "Nitrogen Fixation"],
      },
      {
        title: "Organic Matter Management",
        image: "/placeholder.svg?height=180&width=280",
        date: "February 20, 2025",
        readTime: "15 min",
        description: "Strategies for increasing organic matter in your soil for long-term fertility.",
        tags: ["Compost", "Manure", "Crop Residue"],
      },
      {
        title: "Soil Compaction Prevention",
        image: "/placeholder.svg?height=180&width=280",
        date: "May 5, 2025",
        readTime: "8 min",
        description: "Techniques to prevent and remediate soil compaction in agricultural fields.",
        tags: ["Equipment Selection", "Tillage", "Traffic Management"],
      },
    ]
  
    renderGuides(container, soilGuides)
  }
  
  // Load pest control guides
  function loadPestGuides() {
    const container = document.getElementById("pestGuides")
    if (!container) return
  
    const pestGuides = [
      {
        title: "Integrated Pest Management",
        image: "/placeholder.svg?height=180&width=280",
        date: "April 10, 2025",
        readTime: "18 min",
        description: "Comprehensive approach to pest management that minimizes chemical use.",
        tags: ["Monitoring", "Biological Control", "Cultural Practices"],
      },
      {
        title: "Common Crop Diseases",
        image: "/placeholder.svg?height=180&width=280",
        date: "March 25, 2025",
        readTime: "15 min",
        description: "Identification and management of common crop diseases.",
        tags: ["Disease Identification", "Prevention", "Treatment"],
      },
      {
        title: "Weed Management Strategies",
        image: "/placeholder.svg?height=180&width=280",
        date: "May 15, 2025",
        readTime: "12 min",
        description: "Effective strategies for controlling weeds in agricultural fields.",
        tags: ["Mechanical Control", "Chemical Control", "Prevention"],
      },
      {
        title: "Beneficial Insects Guide",
        image: "/placeholder.svg?height=180&width=280",
        date: "June 5, 2025",
        readTime: "10 min",
        description: "How to attract and maintain beneficial insects for natural pest control.",
        tags: ["Predatory Insects", "Habitat Creation", "Pollinator Support"],
      },
    ]
  
    renderGuides(container, pestGuides)
  }
  
  // Load sustainable farming guides
  function loadSustainableGuides() {
    const container = document.getElementById("sustainableGuides")
    if (!container) return
  
    const sustainableGuides = [
      {
        title: "Water Conservation Techniques",
        image: "/placeholder.svg?height=180&width=280",
        date: "April 22, 2025",
        readTime: "14 min",
        description: "Effective water management strategies to reduce usage while maintaining crop health.",
        tags: ["Drip Irrigation", "Rainwater Harvesting", "Soil Moisture Monitoring"],
      },
      {
        title: "Renewable Energy on Farms",
        image: "/placeholder.svg?height=180&width=280",
        date: "May 10, 2025",
        readTime: "16 min",
        description: "Implementing renewable energy solutions for farm operations.",
        tags: ["Solar Power", "Wind Energy", "Biofuels"],
      },
      {
        title: "Organic Certification Guide",
        image: "/placeholder.svg?height=180&width=280",
        date: "March 15, 2025",
        readTime: "20 min",
        description: "Step-by-step guide to achieving organic certification for your farm.",
        tags: ["Certification Process", "Organic Standards", "Record Keeping"],
      },
      {
        title: "Reducing Carbon Footprint",
        image: "/placeholder.svg?height=180&width=280",
        date: "June 1, 2025",
        readTime: "12 min",
        description: "Strategies for reducing greenhouse gas emissions in agricultural operations.",
        tags: ["Carbon Sequestration", "Fuel Efficiency", "Sustainable Practices"],
      },
    ]
  
    renderGuides(container, sustainableGuides)
  }
  
  // Load equipment guides
  function loadEquipmentGuides() {
    const container = document.getElementById("equipmentGuides")
    if (!container) return
  
    const equipmentGuides = [
      {
        title: "Tractor Maintenance Guide",
        image: "/placeholder.svg?height=180&width=280",
        date: "February 15, 2025",
        readTime: "15 min",
        description: "Essential maintenance tasks to keep your tractor running efficiently.",
        tags: ["Preventive Maintenance", "Troubleshooting", "Seasonal Care"],
      },
      {
        title: "Calibrating Your Planter",
        image: "/placeholder.svg?height=180&width=280",
        date: "March 5, 2025",
        readTime: "8 min",
        description: "Step-by-step instructions for calibrating your planter for optimal seed placement.",
        tags: ["Calibration", "Seed Spacing", "Depth Control"],
      },
      {
        title: "Irrigation System Setup",
        image: "/placeholder.svg?height=180&width=280",
        date: "April 10, 2025",
        readTime: "18 min",
        description: "Comprehensive guide to setting up efficient irrigation systems.",
        tags: ["System Design", "Installation", "Maintenance"],
      },
      {
        title: "Harvesting Equipment Selection",
        image: "/placeholder.svg?height=180&width=280",
        date: "July 15, 2025",
        readTime: "12 min",
        description: "How to choose the right harvesting equipment for your specific crops.",
        tags: ["Combines", "Specialized Harvesters", "Efficiency"],
      },
    ]
  
    renderGuides(container, equipmentGuides)
  }
  
  // Render guides to container
  function renderGuides(container, guides, filterAttribute = null) {
    guides.forEach((guide) => {
      const guideCard = document.createElement("div")
      guideCard.className = "guide-card"
  
      // Add data attribute for filtering if provided
      if (filterAttribute) {
        guideCard.setAttribute(`data-${filterAttribute}`, guide[filterAttribute])
      }
  
      // Create tags HTML
      let tagsHTML = ""
      if (guide.tags && guide.tags.length > 0) {
        tagsHTML = '<div class="guide-tags">'
        guide.tags.forEach((tag) => {
          tagsHTML += `<span class="guide-tag">${tag}</span>`
        })
        tagsHTML += "</div>"
      }
  
      // Set guide card HTML
      guideCard.innerHTML = `
              <div class="guide-image" style="background-image: url('${guide.image}')"></div>
              <div class="guide-content">
                  <span class="guide-category">${filterAttribute ? guide[filterAttribute].charAt(0).toUpperCase() + guide[filterAttribute].slice(1) : "Guide"}</span>
                  <h3>${guide.title}</h3>
                  <div class="guide-meta">
                      <span>${guide.date}</span>
                      <span>${guide.readTime} read</span>
                  </div>
                  <p>${guide.description}</p>
                  ${tagsHTML}
                  <a href="${guide.title === "Spring Planting Guide 2025" ? "guide-spring-planting.html" : "#"}" class="btn btn-primary">Read Guide</a>
              </div>
          `
  
      container.appendChild(guideCard)
    })
  }
  
  