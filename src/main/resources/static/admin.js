// Wait for the DOM to be fully loaded
document.addEventListener('DOMContentLoaded', function() {
  // User Menu Dropdown Functionality
  const userMenuButton = document.getElementById('userMenuButton');
  const userDropdown = document.getElementById('userDropdown');

  if (userMenuButton && userDropdown) {
    // Toggle dropdown when clicking the button
    userMenuButton.addEventListener('click', function(e) {
      e.preventDefault();
      e.stopPropagation();
      userDropdown.style.display = userDropdown.style.display === 'block' ? 'none' : 'block';
    });

    // Close dropdown when clicking outside
    document.addEventListener('click', function(event) {
      if (!userMenuButton.contains(event.target) && !userDropdown.contains(event.target)) {
        userDropdown.style.display = 'none';
      }
    });
  }

  // Sidebar Toggle Functionality
  const sidebarToggle = document.getElementById('sidebarToggle');
  const adminSidebar = document.getElementById('adminSidebar');

  if (sidebarToggle && adminSidebar) {
    sidebarToggle.addEventListener('click', function() {
      adminSidebar.classList.toggle('collapsed');
    });
  }

  // User Modal Functionality
  const addCategoryBtn = document.getElementById('addNewUser');
  const modal = document.getElementById('addUserModel');
  const closeButtons = document.querySelectorAll('.admin-modal-close');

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

  // Alert Dismissal
  const alertCloseButtons = document.querySelectorAll('.btn-close');
  if (alertCloseButtons) {
    alertCloseButtons.forEach(button => {
      button.addEventListener('click', function() {
        const alert = this.closest('.alert');
        if (alert) {
          alert.remove();
        }
      });
    });
  }
});

// User Management Functions
function deleteUser(id) {
  if (confirm("Are you sure you want to delete this user?")) {
    fetch(`/deleteUser/${id}`, { method: 'DELETE' })
        .then(() => {
          location.reload();
        })
        .catch(err => alert("Delete failed: " + err));
  }
}

function editUser(id) {
  document.querySelector('#addUserModel h3').textContent = 'Update User';
  fetch(`/getUser/${id}`)
      .then(res => res.json())
      .then(data => {
        document.getElementById('name').value = data.name;
        document.getElementById('email').value = data.email;
        document.getElementById('password').value = data.password;
        document.getElementById('role').value = data.role?.toLowerCase();
        document.getElementById('editId').value = data.id;

        const form = document.getElementById('addUserForm');
        form.action = `/editUser/${id}`;

        document.getElementById('addUserModel').style.display = 'block';
      })
      .catch(err => alert("Failed to load user: " + err));
}

// Search Functionality
const searchInput = document.querySelector('.admin-search input');
if (searchInput) {
  searchInput.addEventListener('input', function(e) {
    const searchTerm = e.target.value.toLowerCase();
    const tableRows = document.querySelectorAll('.admin-table tbody tr');

    tableRows.forEach(row => {
      const text = row.textContent.toLowerCase();
      row.style.display = text.includes(searchTerm) ? '' : 'none';
    });
  });
}

// Prevent form submission on enter in search
document.querySelectorAll('.admin-search input').forEach(input => {
  input.addEventListener('keypress', function(e) {
    if (e.key === 'Enter') {
      e.preventDefault();
    }
  });
});