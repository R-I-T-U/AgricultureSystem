// forum.js
document.addEventListener('DOMContentLoaded', function() {
    // Initialize category filtering
    initializeCategoryFiltering();

    // Modal handling (if you have modals)
    const newTopicBtn = document.getElementById('new-topic-btn');
    if (newTopicBtn) {
        newTopicBtn.addEventListener('click', openModal);
    }

    const closeBtn = document.querySelector('.close-modal');
    if (closeBtn) {
        closeBtn.addEventListener('click', closeModal);
    }

    // Form submission for new topics (if exists)
    const topicForm = document.getElementById('newTopicForm');
    if (topicForm) {
        topicForm.addEventListener('submit', handleSubmit);
    }

    // Reply form handling
    const replyForm = document.getElementById('replyForm');
    if (replyForm) {
        replyForm.addEventListener('submit', handleReplySubmit);
    }

    // Date formatting
    document.querySelectorAll(".date").forEach(function(el) {
        const rawDate = el.getAttribute("data-updated-at");
        if (rawDate) {
            el.querySelector("span").innerText = timeAgo(rawDate);
        }
    });
});

// Category filtering functionality
function initializeCategoryFiltering() {
    const categoryTabs = document.querySelectorAll('.category-tab');
    const topicCards = document.querySelectorAll('.topic-card');

    // Add click event listeners to category tabs
    categoryTabs.forEach(tab => {
        tab.addEventListener('click', function() {
            const selectedCategory = this.getAttribute('data-category');

            // Update active tab
            categoryTabs.forEach(t => t.classList.remove('active'));
            this.classList.add('active');

            // Filter topics
            filterTopics(selectedCategory, topicCards);

            // Update URL without page reload (optional)
            updateURL(selectedCategory);
        });
    });
}

function filterTopics(selectedCategory, topicCards) {
    let visibleCount = 0;

    topicCards.forEach(card => {
        const shouldShow = shouldShowTopic(card, selectedCategory);

        if (shouldShow) {
            card.style.display = 'block';
            card.style.animation = 'fadeIn 0.3s ease-in';
            visibleCount++;
        } else {
            card.style.display = 'none';
        }
    });

    // Show/hide no results message
    handleNoResultsMessage(visibleCount);
}

function shouldShowTopic(topicCard, selectedCategory) {
    // If "all" is selected, show all topics
    if (selectedCategory === 'all') {
        return true;
    }

    // Get the topic's category from the card
    // Since we're working with Thymeleaf-rendered content, we need to extract
    // the category information from the topic card
    const topicCategory = getTopicCategory(topicCard);

    if (!topicCategory) {
        return false;
    }

    // Convert topic category to match the data-category format
    const normalizedTopicCategory = topicCategory.toLowerCase().replace(/\s+/g, '-');

    return normalizedTopicCategory === selectedCategory;
}

function getTopicCategory(topicCard) {
    // Method 1: If category is stored in a data attribute
    const categoryFromData = topicCard.getAttribute('data-category');
    if (categoryFromData) {
        return categoryFromData;
    }

    // Method 2: If category is displayed in the topic meta or content
    // Look for category information in the topic card
    const categoryElement = topicCard.querySelector('.topic-category');
    if (categoryElement) {
        return categoryElement.textContent.trim();
    }

    // Method 3: Extract from topic URL or other elements
    // This is a fallback method - you might need to adjust based on your HTML structure
    const topicLink = topicCard.querySelector('a[href*="/forum/"]');
    if (topicLink) {
        // If category info is embedded in the URL or link structure
        const href = topicLink.getAttribute('href');
        // Extract category from URL if it follows a pattern like /forum/category/topic-slug
        const urlParts = href.split('/');
        if (urlParts.length > 3) {
            return urlParts[2]; // Assuming category is the second part after /forum/
        }
    }

    // If no category found, return null
    return null;
}

function handleNoResultsMessage(visibleCount) {
    let noResultsMsg = document.querySelector('.no-results-message');

    if (visibleCount === 0) {
        if (!noResultsMsg) {
            noResultsMsg = document.createElement('div');
            noResultsMsg.className = 'no-results-message';
            noResultsMsg.innerHTML = `
                <div style="text-align: center; padding: 40px; color: #666;">
                    <i class="fas fa-search" style="font-size: 48px; margin-bottom: 16px; opacity: 0.5;"></i>
                    <h3>No discussions found</h3>
                    <p>No topics match the selected category. Try selecting a different category or start a new discussion.</p>
                </div>
            `;
            document.querySelector('.forum-topics').appendChild(noResultsMsg);
        }
        noResultsMsg.style.display = 'block';
    } else {
        if (noResultsMsg) {
            noResultsMsg.style.display = 'none';
        }
    }
}

function updateURL(category) {
    // Update URL without page reload for better UX
    const url = new URL(window.location);
    if (category === 'all') {
        url.searchParams.delete('category');
    } else {
        url.searchParams.set('category', category);
    }
    window.history.replaceState({}, '', url);
}

// Initialize filtering based on URL parameter on page load
function initializeFromURL() {
    const urlParams = new URLSearchParams(window.location.search);
    const categoryFromURL = urlParams.get('category');

    if (categoryFromURL) {
        const targetTab = document.querySelector(`[data-category="${categoryFromURL}"]`);
        if (targetTab) {
            // Remove active from all tabs
            document.querySelectorAll('.category-tab').forEach(tab => {
                tab.classList.remove('active');
            });

            // Activate the target tab
            targetTab.classList.add('active');

            // Filter topics
            const topicCards = document.querySelectorAll('.topic-card');
            filterTopics(categoryFromURL, topicCards);
        }
    }
}

// Call this after DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    // Add a small delay to ensure all content is rendered
    setTimeout(initializeFromURL, 100);
});

// Add CSS for smooth animations
const style = document.createElement('style');
style.textContent = `
    @keyframes fadeIn {
        from { opacity: 0; transform: translateY(10px); }
        to { opacity: 1; transform: translateY(0); }
    }
    
    .topic-card {
        transition: all 0.3s ease;
    }
    
    .category-tab {
        cursor: pointer;
        transition: all 0.2s ease;
    }
    
    .category-tab:hover {
        opacity: 0.8;
    }
    
    .no-results-message {
        margin: 20px 0;
        padding: 20px;
        background: #f8f9fa;
        border-radius: 8px;
        border: 1px solid #e9ecef;
    }
`;
document.head.appendChild(style);

function openModal() {
    const modal = document.getElementById('newTopicModal');
    if (modal) modal.style.display = 'block';
}

function closeModal() {
    const modal = document.getElementById('newTopicModal');
    if (modal) modal.style.display = 'none';
}

async function handleSubmit(e) {
    e.preventDefault();

    const idField = document.getElementById("id");
    const isEdit = idField && idField.value;

    const topicData = {
        title: document.getElementById('topicTitle').value.trim(),
        content: document.getElementById('topicContent').value.trim(),
        categoryId: document.getElementById('topicCategory').value,
        tags: document.getElementById('topicTags').value.trim()
    };

    const url = isEdit ? `/api/forum/topics/${idField.value}` : '/api/forum/topics';
    const method = isEdit ? 'PATCH' : 'POST';

    try {
        const response = await fetch(url, {
            method,
            headers: {'Content-Type': 'application/json'},
            credentials: 'include',
            body: JSON.stringify(topicData)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || 'Failed to save topic');
        }

        if (result.redirectUrl) {
            window.location.href = result.redirectUrl;
        } else {
            location.reload();
        }

    } catch (err) {
        alert("Error: " + err.message);
    }
}

function handleReplySubmit(e) {
    e.preventDefault();

    const replyData = {
        topicId: parseInt(document.getElementById("topicId").value),
        content: document.getElementById("replyContent").value.trim(),
        notifyReplies: document.getElementById("notifyReplies").checked
    };

    if (!replyData.content) {
        alert("Please enter your reply content");
        return;
    }

    fetch('/api/forum/replies', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        credentials: 'include',
        body: JSON.stringify(replyData)
    })
        .then(response => {
            if (!response.ok) {
                return response.json().then(err => { throw err; });
            }
            return response.json();
        })
        .then(data => {
            if (data.status === "success") {
                document.getElementById("replyContent").value = "";
                window.location.reload();
            } else {
                throw new Error(data.message || "Failed to post reply");
            }
        })
        .catch(error => {
            alert("Error: " + (error.message || "Failed to post reply"));
        });
}

let currentPage = 0;
const currentTopicSlug = window.location.pathname.split('/').pop();
const totalPages = 0;

function loadMoreReplies() {
    currentPage++;
    fetch('/forum/' + currentTopicSlug + '?page=' + currentPage, {
        headers: {
            'X-Requested-With': 'XMLHttpRequest'
        }
    })
        .then(response => {
            if (!response.ok) throw new Error('Network response was not ok');
            return response.text();
        })
        .then(html => {
            const parser = new DOMParser();
            const doc = parser.parseFromString(html, 'text/html');
            const newReplies = doc.querySelectorAll('.post-replies .post');

            if (newReplies.length === 0) {
                throw new Error('No new replies found');
            }

            const repliesContainer = document.querySelector('.post-replies');
            newReplies.forEach(reply => {
                repliesContainer.appendChild(reply.cloneNode(true));
            });

            const newShowingText = doc.querySelector('.load-more span');
            if (newShowingText) {
                document.querySelector('.load-more span').textContent = newShowingText.textContent;
            }

            if (currentPage >= totalPages - 1) {
                document.querySelector('.load-more button').style.display = 'none';
            }
        })
        .catch(error => {
            console.error('Error loading more replies:', error);
            currentPage--;
        });
}

function deleteForum(id) {
    if (confirm("Are you sure you want to delete this topic?")) {
        fetch(`/api/forum/topics/${id}`, { method: 'DELETE' })
            .then(res => {
                if (!res.ok) {
                    return res.text().then(text => { throw new Error(text); });
                }
                location.reload();
            })
            .catch(err => alert(err.message));
    }
}

function editForum(id) {
    document.querySelector('#newTopicModal h2').textContent = 'Update Forum Topic';

    fetch(`/api/forum/topics/${id}`)
        .then(response => {
            if (!response.ok) {
                throw new Error('Failed to fetch topic');
            }
            return response.json();
        })
        .then(data => {
            console.log('Parsed data:', data);
            document.getElementById('id').value = data.id;
            document.getElementById('topicTitle').value = data.title;
            document.getElementById('topicCategory').value = data.categoryId;
            document.getElementById('topicContent').value = data.content;
            document.getElementById('topicTags').value = data.tags;

            document.getElementById('newTopicModal').style.display = 'block';
        })
        .catch(err => alert("Failed to load topic: " + err));
}

function deleteReply(id) {
    if (confirm("Are you sure you want to delete this reply?")) {
        fetch(`/api/forum/replies/${id}`, { method: 'DELETE' })
            .then(res => {
                if (!res.ok) {
                    return res.text().then(text => { throw new Error(text); });
                }
                location.reload();
            })
            .catch(err => alert(err.message));
    }
}

async function handleReaction(button) {
    const reactionType = button.getAttribute('data-reaction-type');
    const topicId = button.getAttribute('data-topic-id');
    const replyId = button.getAttribute('data-reply-id');
    const countSpan = button.querySelector(".count");
    const currentCount = parseInt(countSpan.innerText, 10);

    try {
        const response = await fetch('/api/reactions', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                reactionType: reactionType,
                topicId: topicId,
                replyId: replyId
            })
        });

        if (!response.ok) throw new Error(await response.text());

        const result = await response.json();

        switch (result.action) {
            case "added":
                countSpan.innerText = currentCount + 1;
                button.classList.add('active');
                const siblingButtons = button.parentElement.querySelectorAll('[data-reaction-type]');
                siblingButtons.forEach(sibling => {
                    if (sibling !== button) {
                        sibling.classList.remove('active');
                        const siblingCount = sibling.querySelector(".count");
                        const count = parseInt(siblingCount.innerText, 10);
                        if (count > 0) siblingCount.innerText = count - 1;
                    }
                });
                break;
            case "removed":
                countSpan.innerText = currentCount - 1;
                button.classList.remove('active');
                break;
            case "updated":
                button.classList.add('active');
                const otherButtons = button.parentElement.querySelectorAll('[data-reaction-type]');
                otherButtons.forEach(other => {
                    if (other !== button && other.classList.contains('active')) {
                        other.classList.remove('active');
                        const otherCount = other.querySelector(".count");
                        const count = parseInt(otherCount.innerText, 10);
                        if (count > 0) otherCount.innerText = count - 1;
                    }
                });
                countSpan.innerText = currentCount + 1;
                break;
        }
    } catch (error) {
        console.error("Reaction error:", error);
        alert("Failed to process reaction: " + error.message);
    }
}

// Utility function for time formatting (if needed)
function timeAgo(dateString) {
    const date = new Date(dateString);
    const now = new Date();
    const diffInSeconds = Math.floor((now - date) / 1000);

    if (diffInSeconds < 60) return 'Just now';
    if (diffInSeconds < 3600) return `${Math.floor(diffInSeconds / 60)} minutes ago`;
    if (diffInSeconds < 86400) return `${Math.floor(diffInSeconds / 3600)} hours ago`;
    if (diffInSeconds < 2592000) return `${Math.floor(diffInSeconds / 86400)} days ago`;

    return date.toLocaleDateString();
}
