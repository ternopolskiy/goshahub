// Admin Panel JavaScript

const API_BASE = '/api';

// Initialize admin panel
document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadSystemStatistics();
    loadAllUsers();
    loadChatStatistics();
    loadModelUsageStatistics();
});

// Load system statistics
async function loadSystemStatistics() {
    try {
        const response = await fetch(`${API_BASE}/admin/statistics/system`, {
            headers: {
                'Authorization': `Bearer ${getToken()}`
            }
        });

        if (!response.ok) {
            throw new Error('Failed to load system statistics');
        }

        const stats = await response.json();
        
        document.getElementById('totalUsers').textContent = stats.totalUsers;
        document.getElementById('activeUsers').textContent = stats.activeUsers;
        document.getElementById('newUsersToday').textContent = stats.newUsersToday;
        document.getElementById('totalChats').textContent = stats.totalChats;
        document.getElementById('totalMessages').textContent = stats.totalMessages;
        document.getElementById('totalTokens').textContent = stats.totalTokensUsed.toLocaleString();
    } catch (error) {
        console.error('Error loading system statistics:', error);
        showError('Failed to load system statistics');
    }
}

// Load all users
async function loadAllUsers() {
    try {
        const response = await fetch(`${API_BASE}/admin/users`, {
            headers: {
                'Authorization': `Bearer ${getToken()}`
            }
        });

        if (!response.ok) {
            throw new Error('Failed to load users');
        }

        const users = await response.json();
        displayUsers(users);
    } catch (error) {
        console.error('Error loading users:', error);
        showError('Failed to load users');
    }
}

// Search users
async function searchUsers() {
    const query = document.getElementById('userSearch').value.trim();
    
    try {
        const url = query 
            ? `${API_BASE}/admin/users/search?query=${encodeURIComponent(query)}`
            : `${API_BASE}/admin/users`;
            
        const response = await fetch(url, {
            headers: {
                'Authorization': `Bearer ${getToken()}`
            }
        });

        if (!response.ok) {
            throw new Error('Failed to search users');
        }

        const users = await response.json();
        displayUsers(users);
    } catch (error) {
        console.error('Error searching users:', error);
        showError('Failed to search users');
    }
}

// Display users in table
function displayUsers(users) {
    const tbody = document.getElementById('usersTableBody');
    
    if (users.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="no-data">No users found</td></tr>';
        return;
    }
    
    tbody.innerHTML = users.map(user => `
        <tr>
            <td>${user.id}</td>
            <td>${escapeHtml(user.username)}</td>
            <td>${escapeHtml(user.email)}</td>
            <td>
                <span class="role-badge role-${user.role.toLowerCase()}">${user.role}</span>
            </td>
            <td>
                <span class="status-badge status-${user.enabled ? 'active' : 'inactive'}">
                    ${user.enabled ? 'Active' : 'Inactive'}
                </span>
            </td>
            <td>${formatDate(user.createdAt)}</td>
            <td class="actions">
                <button onclick="changeUserRole(${user.id}, '${user.role}')" class="btn-small">
                    Change Role
                </button>
                <button onclick="deleteUser(${user.id}, '${escapeHtml(user.username)}')" 
                        class="btn-small btn-danger">
                    Delete
                </button>
            </td>
        </tr>
    `).join('');
}

// Change user role
async function changeUserRole(userId, currentRole) {
    const newRole = currentRole === 'USER' ? 'ADMIN' : 'USER';
    
    if (!confirm(`Change user role to ${newRole}?`)) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/admin/users/${userId}/role`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${getToken()}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ role: newRole })
        });

        if (!response.ok) {
            throw new Error('Failed to change user role');
        }

        showSuccess(`User role changed to ${newRole}`);
        loadAllUsers();
    } catch (error) {
        console.error('Error changing user role:', error);
        showError('Failed to change user role');
    }
}

// Delete user
async function deleteUser(userId, username) {
    if (!confirm(`Are you sure you want to delete user "${username}"? This will delete all their chats and messages.`)) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/admin/users/${userId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${getToken()}`
            }
        });

        if (!response.ok) {
            throw new Error('Failed to delete user');
        }

        showSuccess(`User "${username}" deleted successfully`);
        loadAllUsers();
        loadSystemStatistics();
    } catch (error) {
        console.error('Error deleting user:', error);
        showError('Failed to delete user');
    }
}

// Load chat statistics
async function loadChatStatistics() {
    try {
        const response = await fetch(`${API_BASE}/admin/statistics/chats`, {
            headers: {
                'Authorization': `Bearer ${getToken()}`
            }
        });

        if (!response.ok) {
            throw new Error('Failed to load chat statistics');
        }

        const chats = await response.json();
        displayChats(chats);
    } catch (error) {
        console.error('Error loading chat statistics:', error);
        showError('Failed to load chat statistics');
    }
}

// Display chats in table
function displayChats(chats) {
    const tbody = document.getElementById('chatsTableBody');
    
    if (chats.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="no-data">No chats found</td></tr>';
        return;
    }
    
    // Sort by last activity (most recent first)
    chats.sort((a, b) => new Date(b.lastActivity) - new Date(a.lastActivity));
    
    // Show only the 20 most recent chats
    const recentChats = chats.slice(0, 20);
    
    tbody.innerHTML = recentChats.map(chat => `
        <tr>
            <td>${chat.chatId}</td>
            <td>${escapeHtml(chat.title || 'Untitled')}</td>
            <td>${escapeHtml(chat.username)}</td>
            <td>${escapeHtml(chat.modelId)}</td>
            <td>${chat.messageCount}</td>
            <td>${formatDate(chat.lastActivity)}</td>
        </tr>
    `).join('');
}

// Load model usage statistics
async function loadModelUsageStatistics() {
    try {
        const response = await fetch(`${API_BASE}/admin/statistics/models`, {
            headers: {
                'Authorization': `Bearer ${getToken()}`
            }
        });

        if (!response.ok) {
            throw new Error('Failed to load model statistics');
        }

        const models = await response.json();
        displayModelStatistics(models);
    } catch (error) {
        console.error('Error loading model statistics:', error);
        showError('Failed to load model statistics');
    }
}

// Display model statistics in table
function displayModelStatistics(models) {
    const tbody = document.getElementById('modelsTableBody');
    
    if (models.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="no-data">No model usage data</td></tr>';
        return;
    }
    
    // Sort by request count (highest first)
    models.sort((a, b) => b.requestCount - a.requestCount);
    
    tbody.innerHTML = models.map(model => `
        <tr>
            <td>${escapeHtml(model.modelId)}</td>
            <td>${escapeHtml(model.modelName)}</td>
            <td>${model.requestCount}</td>
            <td>${model.totalTokens.toLocaleString()}</td>
            <td>${model.averageTokensPerRequest.toFixed(2)}</td>
        </tr>
    `).join('');
}

// Utility functions
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleString();
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function showError(message) {
    alert('Error: ' + message);
}

function showSuccess(message) {
    alert(message);
}

function getToken() {
    return localStorage.getItem('token');
}

function checkAuth() {
    const token = getToken();
    if (!token) {
        window.location.href = '/login.html';
    }
}

function logout() {
    localStorage.removeItem('token');
    window.location.href = '/login.html';
}
