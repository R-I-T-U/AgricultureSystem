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






const currentTopicSlug = /*[[${forumTopic.slug}]]*/ '';
let currentPage = /*[[${repliesPage.number}]]*/ 0;

function loadMoreReplies() {
    currentPage++;
    fetch('/forum/' + currentTopicSlug + '?page=' + currentPage)
        .then(response => response.text())
        .then(html => {
            // Extract just the new replies from the response
            const parser = new DOMParser();
            const doc = parser.parseFromString(html, 'text/html');
            const newReplies = doc.querySelectorAll('.post-replies .post');

            // Append new replies to the list
            const repliesContainer = document.querySelector('.post-replies');
            newReplies.forEach(reply => {
                repliesContainer.insertBefore(reply, document.querySelector('.load-more'));
            });

            // Update the "Showing X of Y" text
            const showingText = doc.querySelector('.load-more span').textContent;
            document.querySelector('.load-more span').textContent = showingText;

            // Hide Load More button if we've reached the end
            if (currentPage >= /*[[${repliesPage.totalPages - 1}]]*/ 0) {
                document.querySelector('.load-more button').style.display = 'none';
            }
        })
        .catch(error => console.error('Error loading more replies:', error));
}