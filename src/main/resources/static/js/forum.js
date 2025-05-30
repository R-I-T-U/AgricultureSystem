document.addEventListener('DOMContentLoaded', function() {
    // Modal handling
    const newTopicBtn = document.getElementById('new-topic-btn');
    const modal = document.getElementById('newTopicModal');
    const closeBtn = document.querySelector('.close-modal');

    // Open modal
    newTopicBtn.addEventListener('click', openModal);
    closeBtn.addEventListener('click', closeModal);

    // Form submission
    const form = document.getElementById('newTopicForm');
    form.addEventListener('submit', handleSubmit);
});

function openModal() {
    document.getElementById('newTopicModal').style.display = 'block';
}

function closeModal() {
    document.getElementById('newTopicModal').style.display = 'none';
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

        if (!response.ok) {
            throw new Error(result.message || "Failed to create topic");
        }

        // Handle successful creation
        if (result.status === "success") {
            closeModal();

            // Option 1: Hard redirect to forum list
            window.location.href = result.redirectUrl;

            // Option 2: Soft reload (if using SPA)
            // loadForumList();
            // closeModal();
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

    document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".date").forEach(function (el) {
        const rawDate = el.getAttribute("data-updated-at");
        if (rawDate) {
            el.querySelector("span").innerText = timeAgo(rawDate);
        }
    });
});

document.getElementById("replyForm").addEventListener('submit', function (e){
    e.preventDefault();

    const replyData = {
        topicId: document.getElementById("topicId").value,
        content: document.getElementById("replyContent").value,
        notifyReplies: document.getElementById("notifyReplies").checked
    };

    fetch('api/forum/replies', {
        method: 'POST',
        headers: {
            'Content-Type':'application/json',
        },
        body: JSON.stringify(replyData)
    })
        .then(response =>{
            if(!response.ok){
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(data => {
            window.location.reload();
        })
        .catch(error =>{
            console.error('Error: ', error);
            alert('Error posting reply: '+ error.message);
        });
});