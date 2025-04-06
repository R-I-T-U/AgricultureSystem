import { Chart } from "@/components/ui/chart"
// Wait for DOM to be fully loaded
document.addEventListener("DOMContentLoaded", () => {
  // Sidebar toggle functionality
  const sidebarToggle = document.getElementById("sidebarToggle")
  const adminSidebar = document.getElementById("adminSidebar")

  if (sidebarToggle && adminSidebar) {
    sidebarToggle.addEventListener("click", () => {
      adminSidebar.classList.toggle("show")
    })
  }

  // User dropdown menu
  const userMenuButton = document.getElementById("userMenuButton")
  const userDropdown = document.getElementById("userDropdown")

  if (userMenuButton && userDropdown) {
    userMenuButton.addEventListener("click", (e) => {
      e.stopPropagation()
      userDropdown.classList.toggle("show")
    })

    // Close dropdown when clicking outside
    document.addEventListener("click", (e) => {
      if (userDropdown.classList.contains("show") && !userMenuButton.contains(e.target)) {
        userDropdown.classList.remove("show")
      }
    })
  }

  // Admin login form submission
  const adminLoginForm = document.getElementById("adminLoginForm")

  if (adminLoginForm) {
    adminLoginForm.addEventListener("submit", (e) => {
      e.preventDefault()

      const email = document.getElementById("email").value
      const password = document.getElementById("password").value

      // In a real application, this would validate credentials against a server
      // For demo purposes, we'll just redirect to the dashboard
      if (email && password) {
        window.location.href = "dashboard.html"
      } else {
        alert("Please enter both email and password")
      }
    })
  }

  // Edit user form submission
  const editUserForm = document.getElementById("editUserForm")

  if (editUserForm) {
    editUserForm.addEventListener("submit", (e) => {
      e.preventDefault()

      // In a real application, this would send the form data to the server
      // For demo purposes, we'll just show a success message and redirect
      alert("User information updated successfully!")
      window.location.href = "users.html"
    })
  }

  // Initialize charts if they exist on the page
  initCharts()

  // Handle delete buttons
  const deleteButtons = document.querySelectorAll(".admin-table-action.delete")

  if (deleteButtons.length > 0) {
    deleteButtons.forEach((button) => {
      button.addEventListener("click", function () {
        if (confirm("Are you sure you want to delete this item? This action cannot be undone.")) {
          // In a real application, this would send a delete request to the server
          // For demo purposes, we'll just remove the row from the table
          const row = this.closest("tr")
          if (row) {
            row.remove()
          } else {
            // For media items
            const mediaItem = this.closest(".admin-media-item")
            if (mediaItem) {
              mediaItem.remove()
            }
          }
        }
      })
    })
  }

  // Upload media button
  const uploadMediaBtn = document.getElementById("uploadMediaBtn")

  if (uploadMediaBtn) {
    uploadMediaBtn.addEventListener("click", () => {
      // In a real application, this would open a file upload dialog
      // For demo purposes, we'll just show an alert
      alert("File upload functionality would be implemented here")
    })
  }
})

// Initialize charts for the dashboard
function initCharts() {
  // User Activity Chart
  const userActivityChart = document.getElementById("userActivityChart")

  if (userActivityChart) {
    new Chart(userActivityChart, {
      type: "line",
      data: {
        labels: ["Jan", "Feb", "Mar", "Apr", "May", "Jun"],
        datasets: [
          {
            label: "Active Users",
            data: [1500, 1700, 1850, 2100, 2400, 2845],
            borderColor: "#4caf50",
            backgroundColor: "rgba(76, 175, 80, 0.1)",
            tension: 0.3,
            fill: true,
          },
          {
            label: "New Registrations",
            data: [300, 350, 320, 380, 450, 520],
            borderColor: "#2196f3",
            backgroundColor: "rgba(33, 150, 243, 0.1)",
            tension: 0.3,
            fill: true,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            position: "top",
          },
          tooltip: {
            mode: "index",
            intersect: false,
          },
        },
        scales: {
          y: {
            beginAtZero: true,
            grid: {
              drawBorder: false,
            },
          },
          x: {
            grid: {
              display: false,
            },
          },
        },
      },
    })
  }

  // Content Growth Chart
  const contentGrowthChart = document.getElementById("contentGrowthChart")

  if (contentGrowthChart) {
    new Chart(contentGrowthChart, {
      type: "bar",
      data: {
        labels: ["Jan", "Feb", "Mar", "Apr", "May", "Jun"],
        datasets: [
          {
            label: "Guides",
            data: [20, 25, 30, 35, 42, 48],
            backgroundColor: "#4caf50",
          },
          {
            label: "Forum Posts",
            data: [150, 180, 210, 250, 280, 320],
            backgroundColor: "#ff9800",
          },
          {
            label: "Machinery Listings",
            data: [45, 52, 60, 68, 75, 85],
            backgroundColor: "#2196f3",
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            position: "top",
          },
          tooltip: {
            mode: "index",
            intersect: false,
          },
        },
        scales: {
          y: {
            beginAtZero: true,
            grid: {
              drawBorder: false,
            },
          },
          x: {
            grid: {
              display: false,
            },
          },
        },
      },
    })
  }
}

function deleteGuideCategory(button) {
  const categoryId = button.getAttribute('data-id');

  Swal.fire({
    title: 'Are you sure?',
    text: "You won't be able to revert this!",
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#3085d6',
    cancelButtonColor: '#d33',
    confirmButtonText: 'Yes, delete it!'
  }).then((result) => {
    if (result.isConfirmed) {
      // AJAX delete request
      fetch('/admin/deleteGuideCategory/' + categoryId, {
        method: 'DELETE',
        headers: {
          'Content-Type': 'application/json',
          'X-CSRF-TOKEN': document.querySelector('meta[name="_csrf"]').content
        }
      })
          .then(response => {
            if (!response.ok) {
              return response.json().then(err => { throw new Error(err.message); });
            }
            return response.json();
          })
          .then(data => {
            Swal.fire(
                'Deleted!',
                'Your category has been deleted.',
                'success'
            ).then(() => {
              // Reload the page or remove the row
              window.location.reload();
            });
          })
          .catch(error => {
            Swal.fire(
                'Error!',
                error.message,
                'error'
            );
          });
    }
  });
}