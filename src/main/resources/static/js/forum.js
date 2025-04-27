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
                    .split(',')
                    .map(tag => tag.trim())
                    .filter(tag => tag)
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