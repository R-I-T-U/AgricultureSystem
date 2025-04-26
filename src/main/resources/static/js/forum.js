// Modal functionality
const addCategoryBtn = document.getElementById('new-topic-btn');
const modal = document.getElementById('newTopicModal');
const closeButtons = document.querySelectorAll('.close-modal');

if (addCategoryBtn && modal) {
    addCategoryBtn.addEventListener('click', () => {
        modal.style.display = 'block';
    });

    closeButtons.forEach(button => {
        button.addEventListener('click', () => {
            modal.style.display = 'none';
        });
    });

    window.addEventListener('click', (event) => {
        if (event.target === modal) {
            modal.style.display = 'none';
        }
    });
}
