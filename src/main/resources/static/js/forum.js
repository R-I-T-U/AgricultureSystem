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
    try {
        const response = await fetch('/api/forum/topics', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                title: document.getElementById('topicTitle').value,
                content: document.getElementById('topicContent').value,
                categoryId: parseInt(document.getElementById('topicCategory').value),
                tags: document.getElementById('topicTags').value
            })
        });

        const result = await response.json();
        if (!response.ok) throw new Error(result.message || "Failed to create topic");

        if (result.status === "success") {
            closeModal();
            window.location.href = result.redirectUrl;
        }
    } catch (err) {
        console.error('Error:', err);
        alert(err.message);
    }
}

function timeAgo(dateString) {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now - date;
    const diffSec = Math.floor(diffMs / 1000);
    const diffMin = Math.floor(diffSec / 60);
    const diffHrs = Math.floor(diffMin / 60);
    const diffDays = Math.floor(diffHrs / 24);
    const diffWeeks = Math.floor(diffDays / 7);
    const diffMonths = Math.floor(diffDays / 30);
    const diffYears = Math.floor(diffDays / 365);

    if (diffSec < 60) return 'Just now';
    if (diffMin < 60) return `${diffMin} minute${diffMin > 1 ? 's' : ''} ago`;
    if (diffHrs < 24) return `${diffHrs} hour${diffHrs > 1 ? 's' : ''} ago`;
    if (diffDays < 7) return `${diffDays} day${diffDays > 1 ? 's' : ''} ago`;
    if (diffWeeks < 5) return `${diffWeeks} week${diffWeeks > 1 ? 's' : ''} ago`;
    if (diffMonths < 12) return `${diffMonths} month${diffMonths > 1 ? 's' : ''} ago`;
    return `${diffYears} year${diffYears > 1 ? 's' : ''} ago`;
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

        if (result.action === "added") {
            countSpan.innerText = currentCount + 1;
        } else if (result.action === "removed") {
            countSpan.innerText = currentCount - 1;
        }

    } catch (error) {
        console.error("Reaction error:", error);
    }
}





let currentPage = /*[[${currentPage}]]*/ 0;
const currentTopicSlug = window.location.pathname.split('/').pop();
const totalPages = /*[[${repliesPage.totalPages}]]*/ 0;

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
            document.getElementById('topicTitle').value = data.title;
            document.getElementById('topicCategory').value = data.categoryId;
            document.getElementById('topicContent').value = data.content;
            document.getElementById('topicTags').value = data.tags;

            const form = document.getElementById('newTopicForm');
            form.action = `/api/forum/topics/${id}`;
            form.method = "PATCH"

            document.getElementById('newTopicModal').style.display = 'block';
        })
        .catch(err => alert("Failed to load topic: " + err));
}