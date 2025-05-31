document.addEventListener('DOMContentLoaded', function() {
    // Tab navigation
    const tabLinks = document.querySelectorAll('.profile-tabs a');
    const tabContents = document.querySelectorAll('.profile-tab-content');

    tabLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();

            // Remove active class from all tabs and contents
            tabLinks.forEach(tab => tab.classList.remove('active'));
            tabContents.forEach(content => content.classList.remove('active'));

            // Add active class to clicked tab
            this.classList.add('active');

            // Show corresponding content
            const tabId = this.getAttribute('data-tab');
            document.getElementById(tabId + '-content').classList.add('active');
        });
    });

    // Farmer Info Edit Toggle
    const editFarmerInfoBtn = document.getElementById('editFarmerInfoBtn');
    const farmerInfoDisplay = document.getElementById('farmerInfoDisplay');
    const farmerInfoEdit = document.getElementById('farmerInfoEdit');
    const cancelFarmerInfoBtn = document.getElementById('cancelFarmerInfoBtn');

    if (editFarmerInfoBtn && farmerInfoDisplay && farmerInfoEdit && cancelFarmerInfoBtn) {
        editFarmerInfoBtn.addEventListener('click', function() {
            farmerInfoDisplay.classList.add('hidden');
            farmerInfoEdit.classList.remove('hidden');
        });

        cancelFarmerInfoBtn.addEventListener('click', function() {
            farmerInfoDisplay.classList.remove('hidden');
            farmerInfoEdit.classList.add('hidden');
        });
    }

    // Add Farm Modal
    const addFarmBtn = document.getElementById('addFarmBtn');
    const addFarmModal = document.getElementById('addFarmModal');
    const closeModalBtns = document.querySelectorAll('.close-modal, .cancel-modal');

    if (addFarmBtn && addFarmModal) {
        addFarmBtn.addEventListener('click', function() {
            addFarmModal.classList.add('show');
        });
    }

    // Close all modals
    if (closeModalBtns) {
        closeModalBtns.forEach(btn => {
            btn.addEventListener('click', function() {
                document.querySelectorAll('.modal').forEach(modal => {
                    modal.classList.remove('show');
                });
            });
        });
    }

    // Profile image upload preview
    const profileImageUpload = document.getElementById('profileImageUpload');
    const profileAvatar = document.querySelector('.profile-avatar img');
    const profileAvatarPlaceholder = document.querySelector('.profile-avatar-placeholder');

    if (profileImageUpload && (profileAvatar || profileAvatarPlaceholder)) {
        profileImageUpload.addEventListener('change', function() {
            if (this.files && this.files[0]) {
                const reader = new FileReader();

                reader.onload = function(e) {
                    if (profileAvatar) {
                        profileAvatar.src = e.target.result;
                    } else if (profileAvatarPlaceholder) {
                        // Create new image element
                        const newImg = document.createElement('img');
                        newImg.src = e.target.result;
                        newImg.alt = 'Profile Picture';

                        // Replace placeholder with image
                        profileAvatarPlaceholder.parentNode.replaceChild(newImg, profileAvatarPlaceholder);
                    }
                }

                reader.readAsDataURL(this.files[0]);
            }
        });
    }

    // Form submissions (prevent default for demo)
    const forms = document.querySelectorAll('form');
    forms.forEach(form => {
        form.addEventListener('submit', function(e) {
            e.preventDefault();
            alert('Form submitted successfully! (This is a demo)');

            // Close modal if form is in a modal
            const modal = this.closest('.modal');
            if (modal) {
                modal.classList.remove('show');
            }

            // Reset form
            this.reset();
        });
    });
});