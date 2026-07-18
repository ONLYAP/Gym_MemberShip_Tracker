document.addEventListener('DOMContentLoaded', function () {
    setActiveSidebarLink();
    updateReminderBadge();
    
    // Auto-dismiss toasts after 5 seconds
    document.querySelectorAll('.toast').forEach(function (toast) {
        setTimeout(function () {
            toast.style.animation = 'slideOut 0.3s ease forwards';
            setTimeout(function () {
                toast.remove();
            }, 300);
        }, 5000);
    });
});

function setActiveSidebarLink() {
    var path = window.location.pathname;
    document.querySelectorAll('.sidebar-nav a').forEach(function (link) {
        link.classList.remove('active');
        var page = link.getAttribute('data-page');
        
        if (page === 'dashboard' && path === '/') {
            link.classList.add('active');
        } else if (page === 'members-add' && path === '/members/add') {
            link.classList.add('active');
        } else if (page === 'members' && path.startsWith('/members') && path !== '/members/add') {
            link.classList.add('active');
        } else if (page === 'plans' && path.startsWith('/plans')) {
            link.classList.add('active');
        } else if (page === 'reminders' && path.startsWith('/reminders')) {
            link.classList.add('active');
        } else if (page === 'reports' && path.startsWith('/reports')) {
            link.classList.add('active');
        }
    });
}

function toggleSidebar() {
    document.querySelector('.sidebar').classList.toggle('active');
}

// Close sidebar on outside click (mobile)
document.addEventListener('click', function (e) {
    const sidebar = document.querySelector('.sidebar');
    const menuToggle = document.querySelector('.menu-toggle');
    if (sidebar && sidebar.classList.contains('active') && 
        !sidebar.contains(e.target) && !menuToggle.contains(e.target)) {
        sidebar.classList.remove('active');
    }
});

function showToast(message, type) {
    const container = document.getElementById('toastContainer') || createToastContainer();
    const toast = document.createElement('div');
    toast.className = 'toast toast-' + (type || 'success');
    
    toast.innerHTML = '<span class="toast-icon">' + 
                     (type === 'error' ? '✕' : '✓') + 
                     '</span><span>' + message + '</span><button class="toast-close" onclick="this.parentElement.remove()">✕</button>';
    
    container.appendChild(toast);
    
    setTimeout(function () {
        toast.style.animation = 'slideOut 0.3s ease forwards';
        setTimeout(function () {
            toast.remove();
        }, 300);
    }, 5000);
}

function createToastContainer() {
    const container = document.createElement('div');
    container.id = 'toastContainer';
    container.className = 'toast-container';
    document.body.appendChild(container);
    return container;
}

function updateReminderBadge() {
    fetch('/reminders/api/count')
        .then(function (response) {
            return response.json();
        })
        .then(function (data) {
            const badge = document.getElementById('reminderBadge');
            if (badge) {
                badge.textContent = data.count || 0;
                badge.style.display = data.count > 0 ? 'block' : 'none';
            }
        })
        .catch(function () {
            // Silent error handling
        });
}

// Delete confirmation dialog
let deleteUrl = '';
let deleteMethod = 'DELETE';

function showDeleteConfirm(url, method = 'DELETE') {
    deleteUrl = url;
    deleteMethod = method;
    document.getElementById('deleteModal').style.display = 'flex';
}

function closeDeleteModal() {
    document.getElementById('deleteModal').style.display = 'none';
}

function confirmDelete() {
    if (!deleteUrl) return;
    
    closeDeleteModal();
    
    const fetchOptions = {
        method: deleteMethod,
        headers: {
            'Content-Type': 'application/json'
        }
    };
    
    if (deleteMethod === 'DELETE') {
        fetch(deleteUrl, fetchOptions)
            .then(function (response) {
                if (response.ok) {
                    showToast('Record deleted successfully', 'success');
                    setTimeout(function () {
                        location.reload();
                    }, 1500);
                } else {
                    return response.json().then(function (data) {
                        showToast(data.error || 'Error deleting record', 'error');
                    });
                }
            })
            .catch(function (error) {
                showToast(error.message || 'Error deleting record', 'error');
            });
    } else {
        // For POST method (form submission)
        fetch(deleteUrl, {
            method: 'POST'
        })
        .then(function (response) {
            if (response.ok) {
                showToast('Record deleted successfully', 'success');
                setTimeout(function () {
                    location.reload();
                }, 1500);
            } else {
                showToast('Error deleting record', 'error');
            }
        })
        .catch(function (error) {
            showToast(error.message || 'Error deleting record', 'error');
        });
    }
}

// Close modal when clicking outside
document.addEventListener('click', function (e) {
    const modal = document.getElementById('deleteModal');
    if (e.target === modal) {
        closeDeleteModal();
    }
});

// Keyboard shortcuts
document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') {
        closeDeleteModal();
    }
});

// Add slideOut animation if not already defined
if (!document.querySelector('style[data-app-styles]')) {
    var styleSheet = document.createElement('style');
    styleSheet.setAttribute('data-app-styles', 'true');
    styleSheet.textContent = `
        @keyframes slideOut {
            from {
                transform: translateX(0);
                opacity: 1;
            }
            to {
                transform: translateX(100%);
                opacity: 0;
            }
        }
    `;
    document.head.appendChild(styleSheet);
}
