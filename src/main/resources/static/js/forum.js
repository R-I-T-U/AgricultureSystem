// forum.js
document.addEventListener('DOMContentLoaded', function() {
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

    // Search functionality
    const searchInput = document.getElementById('forumSearch');
    const searchButton = document.getElementById('searchButton');
    const searchResults = document.getElementById('searchResults');
    const resultsContainer = document.getElementById('resultsContainer');
    const noResults = document.getElementById('noResults');
    const originalTopics = document.getElementById('forumTopics');

// Get all topics data from the page
    function getAllTopics() {
        const topics = [];
        const topicCards = document.querySelectorAll('.topic-card');

        topicCards.forEach(card => {
            topics.push({
                title: card.querySelector('h3').textContent,
                author: card.querySelector('.author span').textContent,
                date: card.querySelector('.date span').textContent,
                replies: card.querySelector('.replies span').textContent,
                content: card.querySelector('.topic-preview').textContent,
                url: card.querySelector('a').getAttribute('href'),
                category: card.getAttribute('data-category'),
                tags: card.querySelector('.topic-tags') ?
                    Array.from(card.querySelectorAll('.topic-tags .tag')).map(tag => tag.textContent) : []
            });
        });

        return topics;
    }

// Perform search
    function performSearch(query) {
        const topics = getAllTopics();
        query = query.toLowerCase().trim();

        if (!query) {
            searchResults.style.display = 'none';
            if (originalTopics) originalTopics.style.display = 'block';
            return;
        }

        const results = topics.filter(topic =>
            topic.title.toLowerCase().includes(query) ||
            topic.content.toLowerCase().includes(query)
        );

        displayResults(results, query);
    }

// Display search results
    function displayResults(results, query) {
        // Ensure elements exist
        if (!resultsContainer || !noResults || !searchResults) return;

        resultsContainer.innerHTML = '';
        if (originalTopics) originalTopics.style.display = 'none';

        if (results.length === 0) {
            noResults.style.display = 'block';
            resultsContainer.style.display = 'none'; // Hide results container if no results
        } else {
            noResults.style.display = 'none';
            resultsContainer.style.display = 'block'; // Show results container if results are found

            results.forEach(topic => {
                // Highlight matching text in title and content
                const title = highlightMatches(topic.title, query);
                const previewContent = topic.content.substring(0, 200) + (topic.content.length > 200 ? '...' : '');
                const content = highlightMatches(previewContent, query); // Pass query here

                const resultCard = document.createElement('div');
                resultCard.className = 'topic-card';
                resultCard.setAttribute('data-category', topic.category);
                resultCard.innerHTML = `
              <a href="${topic.url}">
                  <div class="topic-info">
                      <h3>${title}</h3>
                      <div class="topic-meta">
                          <span class="author"><i class="fas fa-user"></i><span>${topic.author}</span></span>
                          <span class="date"><i class="fas fa-calendar"></i><span>${topic.date}</span></span>
                          <span class="replies"><i class="fas fa-comments"></i><span>${topic.replies}</span> Replies</span>
                      </div>
                      <p class="topic-preview">${content}</p>
                  </div>
                  ${topic.tags.length > 0 ?
                    `<div class="topic-tags">${
                        topic.tags.map(tag => `<span class="tag">${tag}</span>`).join('')
                    }</div>` : ''}
              </a>
          `;
                resultsContainer.appendChild(resultCard);
            });
        }
        searchResults.style.display = 'block'; // Always show the searchResults section if a search was performed
    }

// Highlight matching text
    function highlightMatches(text, query) {
        if (!query) return text; // Return original text if no query
        const regex = new RegExp(query, 'gi');
        return text.replace(regex, match =>
            `<span class="highlight">${match}</span>`
        );
    }

// Event listeners
    if (searchButton) {
        searchButton.addEventListener('click', () => {
            performSearch(searchInput.value);
        });
    }

    if (searchInput) {
        searchInput.addEventListener('keyup', (e) => {
            if (e.key === 'Enter') {
                performSearch(searchInput.value);
            }
        });
    }

// Category filtering
    // ==========================================
// CATEGORY FILTERING
// ==========================================

    const categoryTabs = document.querySelectorAll('.category-tab');
    const forumTopics = document.getElementById('forumTopics');
    const noCategoryResults = document.getElementById('noCategoryResults');

    if (categoryTabs.length > 0 && forumTopics) {

        categoryTabs.forEach(tab => {

            tab.addEventListener('click', function () {

                const selectedCategory = this.dataset.category;

                console.log("=================================");
                console.log("Selected category:", selectedCategory);

                // ------------------------------------------
                // Set active tab
                // ------------------------------------------

                categoryTabs.forEach(t => {
                    t.classList.remove('active');
                });

                this.classList.add('active');


                // ------------------------------------------
                // Clear search
                // ------------------------------------------

                if (searchInput) {
                    searchInput.value = '';
                }

                if (searchResults) {
                    searchResults.style.display = 'none';
                }


                // ------------------------------------------
                // Get CURRENT topic cards
                // ------------------------------------------

                const topicCards =
                    forumTopics.querySelectorAll('.topic-card');

                console.log("Total topic cards:", topicCards.length);


                let visibleTopics = 0;


                // ------------------------------------------
                // Filter topics
                // ------------------------------------------

                topicCards.forEach(card => {

                    const topicCategory = card.dataset.category;

                    console.log(
                        "Topic:",
                        card.querySelector('h3')?.textContent,
                        "| Category:",
                        topicCategory,
                        "| Selected:",
                        selectedCategory
                    );


                    if (
                        selectedCategory === 'all' ||
                        topicCategory === selectedCategory
                    ) {

                        card.style.display = 'flex';

                        visibleTopics++;

                    } else {

                        card.style.display = 'none';

                    }

                });


                // ------------------------------------------
                // Show / hide "No Forums Found"
                // ------------------------------------------

                if (noCategoryResults) {

                    if (visibleTopics === 0) {

                        noCategoryResults.style.display = 'block';

                    } else {

                        noCategoryResults.style.display = 'none';

                    }

                }


                console.log("Visible topics:", visibleTopics);
                console.log("=================================");

            });

        });

    }

});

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

let currentPage = 0; // This value should ideally be passed from the server or initialized based on the page.
const currentTopicSlug = window.location.pathname.split('/').pop();
const totalPages = 0; // This value should ideally be passed from the server.

function loadMoreReplies() {
    currentPage++;
    fetch('/forum/' + currentTopicSlug + '?page=' + currentPage, {
        headers: {
            'X-Requested-With': 'XMLHttpRequest' // Important for server-side detection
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

            // Update showing text
            const newShowingText = doc.querySelector('.load-more span');
            if (newShowingText) {
                document.querySelector('.load-more span').textContent = newShowingText.textContent;
            }

            // Hide button if no more pages
            if (currentPage >= totalPages - 1) {
                document.querySelector('.load-more button').style.display = 'none';
            }
        })
        .catch(error => {
            console.error('Error loading more replies:', error);
            currentPage--; // Revert page increment on error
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
            console.log(`Fetching from: /api/forum/topics/${id}`);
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

        // Update reaction count based on action
        switch (result.action) {
            case "added":
                countSpan.innerText = currentCount + 1;
                button.classList.add('active');
                // Remove active class from other reaction buttons in the same group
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
                // Remove one from previous reaction and add one to new reaction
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
