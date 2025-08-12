document.addEventListener("DOMContentLoaded", () => {
  // Mobile menu toggle
  const mobileMenu = document.getElementById("mobile-menu");
  const navMenu = document.querySelector(".nav-menu");

  if (mobileMenu) {
    mobileMenu.addEventListener("click", () => {
      mobileMenu.classList.toggle("active");
      navMenu.classList.toggle("active");
    });
  }

  // Smooth scrolling for navigation links
  document.querySelectorAll('a[href^="#"]').forEach((anchor) => {
    anchor.addEventListener("click", function (e) {
      e.preventDefault();

      // Close mobile menu if open
      if (navMenu.classList.contains("active")) {
        navMenu.classList.remove("active");
        mobileMenu.classList.remove("active");
      }

      const targetId = this.getAttribute("href");
      const targetElement = document.querySelector(targetId);

      if (targetElement) {
        window.scrollTo({
          top: targetElement.offsetTop - 70,
          behavior: "smooth",
        });
      }
    });
  });


  // Filter functionality for crop guides
  const cropFilterButtons = document.querySelectorAll(".filter-btn[data-crop]");

  if (cropFilterButtons.length > 0) {
    cropFilterButtons.forEach((button) => {
      button.addEventListener("click", function() {
        const crop = this.getAttribute("data-crop");

        // Update active button
        document.querySelectorAll(".filter-btn").forEach(btn => {
          btn.classList.remove("active");
        });
        this.classList.add("active");

        // Get the parent section and its guides grid
        const section = this.closest(".guides-section");
        const guidesGrid = section.querySelector(".guides-grid");
        const guides = guidesGrid.querySelectorAll(".guide-card");

        // Filter guides
        guides.forEach((guide) => {
          if (crop === "all") {
            guide.style.display = "block";
          } else {
            const guideSubcategory = guide.getAttribute("data-subcategory");
            guide.style.display = guideSubcategory === crop ? "block" : "none";
          }
        });
      });
    });
  }

  // Newsletter form submission
  const newsletterForm = document.getElementById("newsletterForm");

  if (newsletterForm) {
    newsletterForm.addEventListener("submit", function (e) {
      e.preventDefault();

      // Get email
      const email = this.querySelector('input[type="email"]').value;

      // Simulate form submission
      alert(`Thank you for subscribing with ${email}! You'll now receive our latest farming guides and tips.`);

      // Reset form
      this.reset();
    });
  }

  const searchInput = document.getElementById('guidesSearch');
  const searchButton = document.getElementById('searchButton');
  const searchResults = document.getElementById('searchResults');
  const resultsContainer = document.getElementById('resultsContainer');
  const noResults = document.getElementById('noResults');

  function getAllGuides() {
    const guides = [];
    const guideCards = document.querySelectorAll('.guide-card');

    guideCards.forEach(card => {
      // Extract just the image URL from background-image property
      const bgImage = card.querySelector('.guide-image').style.backgroundImage;
      const imageUrl = bgImage.replace(/^url\(["']?/, '').replace(/["']?\)$/, '');

      guides.push({
        title: card.querySelector('h3').textContent,
        category: card.querySelector('.guide-category').textContent,
        excerpt: card.querySelector('p').textContent,
        date: card.querySelector('.guide-meta span').textContent,
        imageUrl: imageUrl,  // Store just the URL
        url: card.querySelector('a.btn-primary').getAttribute('href')
      });
    });

    return guides;
  }
  // Perform search
  function performSearch(query) {
    const guides = getAllGuides();
    query = query.toLowerCase().trim();

    if (!query) {
      searchResults.style.display = 'none';
      return;
    }

    const results = guides.filter(guide =>
        guide.title.toLowerCase().includes(query)
    );

    displayResults(results, query);
  }

  function displayResults(results, query) {
    resultsContainer.innerHTML = '';

    if (results.length === 0) {
      noResults.style.display = 'block';
      searchResults.style.display = 'block';
      return;
    }

    noResults.style.display = 'none';

    results.forEach(guide => {
      // Highlight matching text in title
      const title = highlightMatches(guide.title, query);

      const resultCard = document.createElement('div');
      resultCard.className = 'guide-card';
      resultCard.innerHTML = `
            <div class="guide-image" style="background-image: url('${guide.imageUrl}')"></div>
            <div class="guide-content">
                <span class="guide-category">${guide.category}</span>
                <h3>${title}</h3>
                <div class="guide-meta">
                    <span>${guide.date}</span>
                </div>
                <p>${guide.excerpt}</p>
                <a href="${guide.url}" class="btn btn-primary">Read Guide</a>
            </div>
        `;
      resultsContainer.appendChild(resultCard);
    });

    searchResults.style.display = 'block';
  }

  // Highlight matching text
  function highlightMatches(text, query) {
    const regex = new RegExp(query, 'gi');
    return text.replace(regex, match =>
        `<span class="highlight">${match}</span>`
    );
  }

  // Event listeners
  searchButton.addEventListener('click', () => {
    performSearch(searchInput.value);
  });

  searchInput.addEventListener('keyup', (e) => {
    if (e.key === 'Enter') {
      performSearch(searchInput.value);
    }
  });
});
