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
        if (navMenu && navMenu.classList.contains("active")) {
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
  
    // Load topics
    loadTopics()
  
    // Category filter functionality
    const categoryItems = document.querySelectorAll(".category-list li")
  
    if (categoryItems.length > 0) {
      categoryItems.forEach((item) => {
        item.addEventListener("click", function () {
          // Update active category
          categoryItems.forEach((cat) => cat.classList.remove("active"))
          this.classList.add("active")
  
          // Filter topics by category
          const category = this.getAttribute("data-category")
          filterTopicsByCategory(category)
        })
      })
    }
  
    // Tab functionality
    const tabButtons = document.querySelectorAll(".tab-btn")
  
    if (tabButtons.length > 0) {
      tabButtons.forEach((tab) => {
        tab.addEventListener("click", function () {
          // Update active tab
          tabButtons.forEach((btn) => btn.classList.remove("active"))
          this.classList.add("active")
  
          // Filter topics by tab
          const tabType = this.getAttribute("data-tab")
          filterTopicsByTab(tabType)
        })
      })
    }
  
    // Tag filter functionality
    const tagLinks = document.querySelectorAll(".forum-tag[data-tag]")
  
    if (tagLinks.length > 0) {
      tagLinks.forEach((tag) => {
        tag.addEventListener("click", function (e) {
          e.preventDefault()
  
          // Filter topics by tag
          const tagName = this.getAttribute("data-tag")
          filterTopicsByTag(tagName)
        })
      })
    }
  
    // Sort functionality
    const sortSelect = document.getElementById("sortSelect")
  
    if (sortSelect) {
      sortSelect.addEventListener("change", function () {
        const sortBy = this.value
        sortTopics(sortBy)
      })
    }
  
    // New Topic button
    const newTopicBtn = document.getElementById("newTopicBtn")
    const newTopicModal = document.getElementById("newTopicModal")
    const loginModal = document.getElementById("loginModal")
  
    if (newTopicBtn) {
      newTopicBtn.addEventListener("click", () => {
        // Check if user is logged in (simulated)
        const isLoggedIn = false // In a real app, this would check session/auth state
  
        if (isLoggedIn) {
          // Show new topic modal
          if (newTopicModal) {
            newTopicModal.style.display = "flex"
          }
        } else {
          // Show login modal
          if (loginModal) {
            loginModal.style.display = "flex"
          }
        }
      })
    }
  
    // Close modals
    const closeModalButtons = document.querySelectorAll(".close-modal")
  
    if (closeModalButtons.length > 0) {
      closeModalButtons.forEach((button) => {
        button.addEventListener("click", function () {
          const modal = this.closest(".modal")
          if (modal) {
            modal.style.display = "none"
          }
        })
      })
    }
  
    // Cancel new topic
    const cancelTopicBtn = document.getElementById("cancelTopicBtn")
  
    if (cancelTopicBtn && newTopicModal) {
      cancelTopicBtn.addEventListener("click", () => {
        newTopicModal.style.display = "none"
      })
    }
  
    // Close modal when clicking outside
    window.addEventListener("click", (e) => {
      if (e.target.classList.contains("modal")) {
        e.target.style.display = "none"
      }
    })
  
    // New Topic form submission
    const newTopicForm = document.getElementById("newTopicForm")
  
    if (newTopicForm) {
      newTopicForm.addEventListener("submit", (e) => {
        e.preventDefault()
  
        // Get form data
        const title = document.getElementById("topicTitle").value
        const category = document.getElementById("topicCategory").value
        const tags = document.getElementById("topicTags").value
        const content = document.getElementById("topicContent").value
  
        // In a real app, this would send data to the server
        alert(`Topic "${title}" created successfully!`)
  
        // Close modal and reset form
        if (newTopicModal) {
          newTopicModal.style.display = "none"
        }
        newTopicForm.reset()
  
        // Simulate adding the new topic to the list
        addNewTopic({
          title: title,
          category: category,
          tags: tags.split(",").map((tag) => tag.trim()),
          content: content,
          author: {
            name: "You",
            avatar: "/placeholder.svg?height=50&width=50",
            posts: 1,
          },
          date: new Date(),
          votes: 0,
          replies: 0,
          views: 0,
        })
      })
    }
  
    // Login form submission
    const loginForm = document.getElementById("loginForm")
  
    if (loginForm) {
      loginForm.addEventListener("submit", (e) => {
        e.preventDefault()
  
        // Get form data
        const email = document.getElementById("loginEmail").value
        const password = document.getElementById("loginPassword").value
  
        // In a real app, this would authenticate the user
        alert(`Logged in successfully as ${email}!`)
  
        // Close modal and reset form
        if (loginModal) {
          loginModal.style.display = "none"
        }
        loginForm.reset()
      })
    }
  
    // Reply form submission
    const replyForm = document.getElementById("replyForm")
  
    if (replyForm) {
      replyForm.addEventListener("submit", (e) => {
        e.preventDefault()
  
        // Check if user is logged in (simulated)
        const isLoggedIn = false // In a real app, this would check session/auth state
  
        if (isLoggedIn) {
          // Get form data
          const replyContent = document.getElementById("replyContent").value
  
          // In a real app, this would send data to the server
          alert("Reply posted successfully!")
  
          // Reset form
          replyForm.reset()
  
          // Simulate adding the new reply
          addNewReply({
            author: {
              name: "You",
              avatar: "/placeholder.svg?height=50&width=50",
              posts: 1,
            },
            date: new Date(),
            content: replyContent,
          })
        } else {
          // Show login modal
          if (loginModal) {
            loginModal.style.display = "flex"
          }
        }
      })
    }
  
    // Like buttons
    const likeButtons = document.querySelectorAll(".topic-action-btn")
  
    if (likeButtons.length > 0) {
      likeButtons.forEach((button) => {
        if (button.querySelector("i.fa-thumbs-up")) {
          button.addEventListener("click", function () {
            // Check if user is logged in (simulated)
            const isLoggedIn = false // In a real app, this would check session/auth state
  
            if (isLoggedIn) {
              // Simulate liking the post
              const likeText = this.querySelector("span")
              if (likeText) {
                const currentLikes = Number.parseInt(likeText.textContent.match(/\d+/)[0])
                likeText.textContent = `Like (${currentLikes + 1})`
              }
            } else {
              // Show login modal
              if (loginModal) {
                loginModal.style.display = "flex"
              }
            }
          })
        }
      })
    }
  })
  
  // Sample topics data
  const topics = [
    {
      id: 1,
      title: "Best Irrigation Practices for Corn During Drought",
      category: "crops",
      tags: ["irrigation", "corn", "drought", "water management"],
      author: {
        name: "John Smith",
        avatar: "/placeholder.svg?height=50&width=50",
        posts: 42,
      },
      date: new Date("2025-06-15"),
      content:
        "Looking for advice on irrigating corn during drought conditions. What are the best practices to conserve water while maintaining yield?",
      votes: 15,
      replies: 5,
      views: 324,
      isPopular: true,
    },
    {
      id: 2,
      title: "Recommendations for Organic Pest Control in Tomatoes",
      category: "organic",
      tags: ["pests", "tomatoes", "organic"],
      author: {
        name: "Maria Garcia",
        avatar: "/placeholder.svg?height=50&width=50",
        posts: 38,
      },
      date: new Date("2025-06-10"),
      content:
        "Having issues with aphids and hornworms in my organic tomato crop. Looking for natural solutions that work.",
      votes: 12,
      replies: 8,
      views: 256,
      isPopular: true,
    },
    {
      id: 3,
      title: "New Tractor Purchase Advice Needed",
      category: "equipment",
      tags: ["tractors", "equipment", "purchasing"],
      author: {
        name: "Robert Johnson",
        avatar: "/placeholder.svg?height=50&width=50",
        posts: 27,
      },
      date: new Date("2025-06-08"),
      content:
        "Looking to upgrade my tractor for a 200-acre farm. Considering John Deere vs. Kubota. Any recommendations?",
      votes: 8,
      replies: 12,
      views: 189,
      isPopular: false,
    },
    {
      id: 4,
      title: "Soil Test Results Interpretation Help",
      category: "crops",
      tags: ["soil", "fertilizer", "testing"],
      author: {
        name: "Sarah Williams",
        avatar: "/placeholder.svg?height=50&width=50",
        posts: 23,
      },
      date: new Date("2025-06-05"),
      content:
        "Just got my soil test results back and need help understanding the phosphorus and potassium levels. How should I adjust my fertilization plan?",
      votes: 10,
      replies: 6,
      views: 142,
      isPopular: false,
    },
    {
      id: 5,
      title: "Cattle Feed Alternatives During Price Spike",
      category: "livestock",
      tags: ["cattle", "feed", "costs"],
      author: {
        name: "David Brown",
        avatar: "/placeholder.svg?height=50&width=50",
        posts: 19,
      },
      date: new Date("2025-06-03"),
      content:
        "With feed prices skyrocketing, what alternatives are you using for cattle? Looking for cost-effective solutions that maintain nutrition.",
      votes: 14,
      replies: 9,
      views: 203,
      isPopular: true,
    },
    {
      id: 6,
      title: "Weather Forecast Reliability for Planning",
      category: "weather",
      tags: ["weather", "planning", "forecasts"],
      author: {
        name: "Michael Lee",
        avatar: "/placeholder.svg?height=50&width=50",
        posts: 12,
      },
      date: new Date("2025-06-01"),
      content:
        "Which weather forecasting service do you find most reliable for agricultural planning? NOAA, AccuWeather, or something else?",
      votes: 7,
      replies: 11,
      views: 167,
      isPopular: false,
    },
  ]
  
  // Load topics into the topic list
  function loadTopics() {
    const topicList = document.getElementById("topicList")
    if (!topicList) return
  
    topicList.innerHTML = ""
  
    topics.forEach((topic) => {
      const topicCard = createTopicCard(topic)
      topicList.appendChild(topicCard)
    })
  }
  
  // Create a topic card element
  function createTopicCard(topic) {
    const topicCard = document.createElement("div")
    topicCard.className = "topic-card"
    topicCard.setAttribute("data-category", topic.category)
    topicCard.setAttribute("data-popular", topic.isPopular)
    topicCard.setAttribute("data-unanswered", topic.replies === 0)
  
    // Create tags HTML
    let tagsHTML = ""
    if (topic.tags && topic.tags.length > 0) {
      tagsHTML = '<div class="topic-tags">'
      topic.tags.forEach((tag) => {
        tagsHTML += `<span class="topic-tag">${tag}</span>`
      })
      tagsHTML += "</div>"
    }
  
    // Format date
    const formattedDate = formatDate(topic.date)
  
    // Set topic card HTML
    topicCard.innerHTML = `
          <div class="topic-votes">
              <span class="vote-count">${topic.votes}</span>
              <span class="vote-label">votes</span>
          </div>
          <div class="topic-main">
              <div class="topic-header">
                  <span class="topic-category">${getCategoryName(topic.category)}</span>
              </div>
              <h3 class="topic-title"><a href="${topic.id === 1 ? "topic-detail.html" : "#"}">${topic.title}</a></h3>
              <div class="topic-meta">
                  <div class="topic-author">
                      <div class="author-avatar-sm" style="background-image: url('${topic.author.avatar}')"></div>
                      <span>${topic.author.name}</span>
                  </div>
                  <span>${formattedDate}</span>
              </div>
              ${tagsHTML}
          </div>
          <div class="topic-stats">
              <div class="stats-replies">${topic.replies}</div>
              <div class="stats-views">${topic.views} views</div>
          </div>
      `
  
    return topicCard
  }
  
  // Add a new topic to the list
  function addNewTopic(topic) {
    // Add an ID to the new topic
    topic.id = topics.length + 1
  
    // Add the topic to the topics array
    topics.unshift(topic)
  
    // Reload the topics list
    loadTopics()
  }
  
  // Add a new reply to the topic
  function addNewReply(reply) {
    // In a real app, this would add the reply to the database
    // For this demo, we'll just simulate it by adding it to the DOM
  
    const repliesList = document.querySelector(".replies-list")
    if (!repliesList) return
  
    const replyCard = document.createElement("div")
    replyCard.className = "reply-card"
  
    // Format date
    const formattedDate = formatTime(reply.date)
  
    replyCard.innerHTML = `
          <div class="reply-header">
              <div class="reply-author">
                  <div class="member-avatar" style="background-image: url('${reply.author.avatar}')"></div>
                  <div>
                      <div class="member-name">${reply.author.name}</div>
                      <div class="member-posts">${reply.author.posts} posts</div>
                  </div>
              </div>
              <div class="reply-time">${formattedDate}</div>
          </div>
          <div class="reply-content">
              <p>${reply.content}</p>
          </div>
          <div class="reply-actions">
              <button class="topic-action-btn">
                  <i class="fas fa-thumbs-up"></i>
                  <span>Like (0)</span>
              </button>
              <button class="topic-action-btn">
                  <i class="fas fa-reply"></i>
                  <span>Reply</span>
              </button>
          </div>
      `
  
    repliesList.appendChild(replyCard)
  }
  
  // Filter topics by category
  function filterTopicsByCategory(category) {
    const topicCards = document.querySelectorAll(".topic-card")
    if (!topicCards.length) return
  
    topicCards.forEach((card) => {
      if (category === "all" || card.getAttribute("data-category") === category) {
        card.style.display = "grid"
      } else {
        card.style.display = "none"
      }
    })
  }
  
  // Filter topics by tab
  function filterTopicsByTab(tabType) {
    const topicCards = document.querySelectorAll(".topic-card")
    if (!topicCards.length) return
  
    topicCards.forEach((card) => {
      if (tabType === "all") {
        card.style.display = "grid"
      } else if (tabType === "popular" && card.getAttribute("data-popular") === "true") {
        card.style.display = "grid"
      } else if (tabType === "unanswered" && card.getAttribute("data-unanswered") === "true") {
        card.style.display = "grid"
      } else if (tabType === "my-posts") {
        // In a real app, this would filter for the current user's posts
        card.style.display = "none"
      } else {
        card.style.display = "none"
      }
    })
  }
  
  // Filter topics by tag
  function filterTopicsByTag(tag) {
    // In a real app, this would filter topics by tag
    alert(`Filtering by tag: ${tag}`)
  }
  
  // Sort topics
  function sortTopics(sortBy) {
    // In a real app, this would sort the topics array and reload the list
    alert(`Sorting by: ${sortBy}`)
  }
  
  // Get category name from category code
  function getCategoryName(categoryCode) {
    const categories = {
      crops: "Crop Farming",
      livestock: "Livestock",
      equipment: "Farm Equipment",
      organic: "Organic Farming",
      market: "Market & Prices",
      weather: "Weather",
    }
  
    return categories[categoryCode] || categoryCode
  }
  
  // Format date
  function formatDate(date) {
    const now = new Date()
    const diffMs = now - date
    const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))
  
    if (diffDays === 0) {
      return "Today"
    } else if (diffDays === 1) {
      return "Yesterday"
    } else if (diffDays < 7) {
      return `${diffDays} days ago`
    } else {
      return date.toLocaleDateString("en-US", { month: "short", day: "numeric", year: "numeric" })
    }
  }
  
  // Format time for replies
  function formatTime(date) {
    const formattedDate = date.toLocaleDateString("en-US", { month: "long", day: "numeric", year: "numeric" })
    const formattedTime = date.toLocaleTimeString("en-US", { hour: "numeric", minute: "numeric", hour12: true })
  
    return `${formattedDate} - ${formattedTime}`
  }
  
  