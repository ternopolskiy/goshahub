// Chat JavaScript

const API_URL = 'http://localhost:8080/api';
let currentChatId = null;
let models = [];

// Error Types
const ErrorType = {
    NETWORK: 'network',
    AUTH: 'auth',
    SERVER: 'server',
    RATE_LIMIT: 'rate_limit',
    NOT_FOUND: 'not_found',
    PERMISSION: 'permission',
    VALIDATION: 'validation',
    UNKNOWN: 'unknown'
};

// Centralized Error Handler
function handleError(error, context = {}) {
    console.error('Error:', error, 'Context:', context);
    
    let errorType = ErrorType.UNKNOWN;
    let message = 'Произошла ошибка';
    let shouldRetry = false;
    let shouldRedirect = false;
    let redirectUrl = null;
    
    // Classify error by type
    if (error instanceof TypeError && error.message.includes('fetch')) {
        // Network error
        errorType = ErrorType.NETWORK;
        message = 'Потеряно соединение с сервером';
        shouldRetry = true;
    } else if (error.status === 401 || error.statusCode === 401) {
        // Authentication error
        errorType = ErrorType.AUTH;
        message = 'Сессия истекла. Пожалуйста, войдите снова';
        shouldRedirect = true;
        redirectUrl = '/login.html';
    } else if (error.status === 403 || error.statusCode === 403) {
        // Permission error
        errorType = ErrorType.PERMISSION;
        message = 'Доступ запрещен';
    } else if (error.status === 404 || error.statusCode === 404) {
        // Not found error
        errorType = ErrorType.NOT_FOUND;
        message = 'Ресурс не найден';
    } else if (error.status === 429 || error.statusCode === 429) {
        // Rate limit error
        errorType = ErrorType.RATE_LIMIT;
        const resetTime = error.resetTime || 'неизвестно';
        message = `Превышен лимит запросов. Попробуйте через ${resetTime}`;
    } else if (error.status >= 500 || error.statusCode >= 500) {
        // Server error
        errorType = ErrorType.SERVER;
        message = 'Ошибка сервера. Пожалуйста, попробуйте позже';
        shouldRetry = true;
    } else if (error.message) {
        // Use error message if available
        message = error.message;
        
        // Check for specific error messages
        if (message.includes('AI service') || message.includes('LLM')) {
            errorType = ErrorType.SERVER;
            message = 'Сервис ИИ временно недоступен';
            shouldRetry = true;
        } else if (message.includes('validation') || message.includes('invalid')) {
            errorType = ErrorType.VALIDATION;
        }
    }
    
    // Handle redirect
    if (shouldRedirect && redirectUrl) {
        showToast(message, 'error');
        setTimeout(() => {
            localStorage.clear();
            window.location.href = redirectUrl;
        }, 2000);
        return;
    }
    
    // Display error based on context
    if (context.silent) {
        // Just log, don't show to user
        return;
    }
    
    if (context.inline && context.element) {
        // Show inline error
        showInlineError(context.element, message);
    } else {
        // Show toast notification
        showToast(message, 'error', shouldRetry ? () => {
            if (context.retryCallback) {
                context.retryCallback();
            }
        } : null);
    }
    
    return {
        type: errorType,
        message,
        shouldRetry,
        shouldRedirect
    };
}

// Parse error from response
async function parseError(response) {
    const error = {
        status: response.status,
        statusCode: response.status
    };
    
    try {
        const data = await response.json();
        error.message = data.message || data.error || `HTTP ${response.status}`;
        
        // Extract rate limit reset time if available
        if (response.status === 429 && data.resetTime) {
            error.resetTime = data.resetTime;
        }
    } catch (e) {
        error.message = `HTTP ${response.status}`;
    }
    
    return error;
}

// Show inline error message
function showInlineError(element, message) {
    const errorDiv = document.createElement('div');
    errorDiv.className = 'inline-error';
    errorDiv.textContent = message;
    
    // Remove existing inline errors
    const existing = element.parentElement.querySelector('.inline-error');
    if (existing) {
        existing.remove();
    }
    
    element.parentElement.appendChild(errorDiv);
    
    // Auto-remove after 5 seconds
    setTimeout(() => {
        errorDiv.remove();
    }, 5000);
}

// Show toast notification
function showToast(message, type = 'info', retryCallback = null) {
    const container = document.getElementById('toastContainer');
    if (!container) {
        console.error('Toast container not found');
        return;
    }
    
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    
    // Icon based on type
    const icons = {
        error: '❌',
        success: '✅',
        info: 'ℹ️',
        warning: '⚠️'
    };
    
    const icon = icons[type] || icons.info;
    
    toast.innerHTML = `
        <div class="toast-icon">${icon}</div>
        <div class="toast-content">
            <div class="toast-message">${message}</div>
            ${retryCallback ? '<div class="toast-actions"><button class="toast-btn" onclick="this.closest(\'.toast\').retryCallback()">Повторить</button></div>' : ''}
        </div>
        <button class="toast-close" onclick="this.closest('.toast').remove()">×</button>
    `;
    
    // Store retry callback on the element
    if (retryCallback) {
        toast.retryCallback = retryCallback;
    }
    
    container.appendChild(toast);
    
    // Auto-dismiss after 5 seconds (unless it has a retry button)
    if (!retryCallback) {
        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(400px)';
            setTimeout(() => toast.remove(), 300);
        }, 5000);
    } else {
        // Longer timeout for error messages with retry
        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(400px)';
            setTimeout(() => toast.remove(), 300);
        }, 10000);
    }
}

// Check authentication
const token = localStorage.getItem('token');
if (!token) {
    window.location.href = '/login.html';
}

// Load user profile
async function loadUserProfile() {
    try {
        const response = await fetch(`${API_URL}/user/profile`, {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        
        if (!response.ok) {
            const error = await parseError(response);
            throw error;
        }
        
        const profile = await response.json();
        
        // Update profile widget
        document.getElementById('profileUsername').textContent = profile.username;
        document.getElementById('profileRole').textContent = profile.role;
        
        // Show admin link if user is admin
        if (profile.role === 'ADMIN') {
            document.getElementById('adminLink').style.display = 'block';
        }
    } catch (error) {
        handleError(error, { silent: true });
        document.getElementById('profileUsername').textContent = 'Пользователь';
    }
}

// Toggle profile menu
function toggleProfileMenu() {
    const menu = document.getElementById('profileMenu');
    menu.style.display = menu.style.display === 'none' ? 'block' : 'none';
}

// Close profile menu when clicking outside
document.addEventListener('click', (event) => {
    const profileWidget = document.querySelector('.profile-widget');
    const profileMenu = document.getElementById('profileMenu');
    
    if (profileWidget && !profileWidget.contains(event.target)) {
        profileMenu.style.display = 'none';
    }
});

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    loadUserProfile();
    loadModels();
    loadChats();
});

// Load available models
async function loadModels() {
    try {
        const response = await fetch(`${API_URL}/models`);
        
        if (!response.ok) {
            const error = await parseError(response);
            throw error;
        }
        
        models = await response.json();
        
        const select = document.getElementById('modelSelect');
        select.innerHTML = models.map(model => 
            `<option value="${model.id}">${model.name} - ${model.provider}</option>`
        ).join('');
    } catch (error) {
        handleError(error, { 
            retryCallback: () => loadModels()
        });
    }
}

// Load user chats
async function loadChats() {
    try {
        const response = await fetch(`${API_URL}/chats`, {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        
        if (!response.ok) {
            const error = await parseError(response);
            throw error;
        }
        
        const chats = await response.json();
        const chatList = document.getElementById('chatList');
        
        chatList.innerHTML = chats.map(chat => `
            <div class="chat-item" onclick="loadChat(${chat.id}, event)">
                <div style="flex: 1;">
                    <div>${chat.title}</div>
                    <small>${new Date(chat.lastActivityAt).toLocaleDateString()}</small>
                </div>
                <button class="delete-btn" onclick="deleteChat(${chat.id}, event)" title="Удалить чат">🗑️</button>
            </div>
        `).join('');
    } catch (error) {
        handleError(error, {
            retryCallback: () => loadChats()
        });
    }
}

// Load chat messages
async function loadChat(chatId, event) {
    currentChatId = chatId;
    
    try {
        const [chatResponse, messagesResponse] = await Promise.all([
            fetch(`${API_URL}/chats/${chatId}`, {
                headers: { 'Authorization': `Bearer ${token}` }
            }),
            fetch(`${API_URL}/chats/${chatId}/messages`, {
                headers: { 'Authorization': `Bearer ${token}` }
            })
        ]);
        
        if (!chatResponse.ok) {
            const error = await parseError(chatResponse);
            throw error;
        }
        
        if (!messagesResponse.ok) {
            const error = await parseError(messagesResponse);
            throw error;
        }
        
        const chat = await chatResponse.json();
        const messages = await messagesResponse.json();
        
        document.getElementById('chatTitle').textContent = chat.title;
        
        const container = document.getElementById('messagesContainer');
        container.innerHTML = messages.map(msg => `
            <div class="message ${msg.role.toLowerCase()}">
                <div class="message-header">${msg.role === 'USER' ? 'Вы' : 'Ассистент'}</div>
                <div class="message-content">${msg.content}</div>
            </div>
        `).join('');
        
        container.scrollTop = container.scrollHeight;
        
        // Highlight active chat
        document.querySelectorAll('.chat-item').forEach(item => {
            item.classList.remove('active');
        });
        if (event && event.target) {
            event.target.closest('.chat-item').classList.add('active');
        }
    } catch (error) {
        handleError(error, {
            retryCallback: () => loadChat(chatId, event)
        });
    }
}

// Send message
async function sendMessage() {
    if (!currentChatId) {
        showToast('Выберите чат', 'warning');
        return;
    }
    
    const input = document.getElementById('messageInput');
    const content = input.value.trim();
    
    if (!content) return;
    
    // Add user message to UI
    const container = document.getElementById('messagesContainer');
    container.innerHTML += `
        <div class="message user">
            <div class="message-header">Вы</div>
            <div class="message-content">${content}</div>
        </div>
    `;
    
    input.value = '';
    container.scrollTop = container.scrollHeight;
    
    // Add assistant message placeholder with loading indicator
    const assistantDiv = document.createElement('div');
    assistantDiv.className = 'message assistant';
    assistantDiv.innerHTML = `
        <div class="message-header">Ассистент</div>
        <div class="message-content"><span class="loading-indicator">●●●</span></div>
    `;
    container.appendChild(assistantDiv);
    container.scrollTop = container.scrollHeight;
    
    let streamStarted = false;
    let fullResponse = '';
    
    try {
        const response = await fetch(`${API_URL}/messages/chats/${currentChatId}/messages`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ content })
        });
        
        // Check if response is ok before reading stream
        if (!response.ok) {
            const error = await parseError(response);
            throw error;
        }
        
        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        
        while (true) {
            const { done, value } = await reader.read();
            if (done) break;
            
            const chunk = decoder.decode(value);
            const lines = chunk.split('\n');
            
            for (const line of lines) {
                if (line.startsWith('data: ')) {
                    const textContent = line.substring(6).trim();
                    
                    // Skip empty lines and [DONE] marker
                    if (!textContent || textContent === '[DONE]') continue;
                    
                    // Check for error event
                    if (textContent.startsWith('{') && textContent.includes('"error"')) {
                        try {
                            const errorData = JSON.parse(textContent);
                            throw new Error(errorData.error || 'Unknown error from server');
                        } catch (parseError) {
                            // If not valid JSON, treat as regular content
                            if (parseError instanceof SyntaxError) {
                                fullResponse += textContent;
                            } else {
                                throw parseError;
                            }
                        }
                    } else {
                        // Stream has started successfully
                        streamStarted = true;
                        
                        // Backend sends clean text, just append it
                        fullResponse += textContent;
                        assistantDiv.querySelector('.message-content').textContent = fullResponse;
                        container.scrollTop = container.scrollHeight;
                    }
                }
            }
        }
        
        // If stream completed but no content received, show message
        if (!streamStarted || fullResponse === '') {
            assistantDiv.querySelector('.message-content').textContent = 'Нет ответа от сервера';
            showToast('Сервис ИИ временно недоступен', 'error');
        }
        
    } catch (error) {
        console.error('Error sending message:', error);
        // Only show error if stream actually failed
        assistantDiv.querySelector('.message-content').textContent = 
            `Ошибка: ${error.message || 'Не удалось отправить сообщение'}`;
        
        // Use centralized error handler
        handleError(error, {
            retryCallback: () => {
                // Remove failed message and retry
                assistantDiv.remove();
                input.value = content;
                sendMessage();
            }
        });
    }
}

// Delete chat
async function deleteChat(chatId, event) {
    // Stop event propagation to prevent loading the chat
    if (event) {
        event.stopPropagation();
    }
    
    if (!confirm('Удалить этот чат?')) return;
    
    try {
        const response = await fetch(`${API_URL}/chats/${chatId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        
        if (!response.ok) {
            const error = await parseError(response);
            throw error;
        }
        
        // If deleted chat was current, clear messages
        if (currentChatId === chatId) {
            currentChatId = null;
            document.getElementById('messagesContainer').innerHTML = '';
            document.getElementById('chatTitle').textContent = 'Выберите чат';
        }
        
        // Reload chat list
        loadChats();
        showToast('Чат удален', 'success');
    } catch (error) {
        handleError(error);
    }
}

// Create new chat
function createNewChat() {
    document.getElementById('newChatModal').classList.add('show');
}

function closeNewChatModal() {
    document.getElementById('newChatModal').classList.remove('show');
}

async function submitNewChat() {
    const title = document.getElementById('chatTitleInput').value || 'Новый чат';
    const modelId = document.getElementById('modelSelect').value;
    const systemPrompt = document.getElementById('systemPrompt').value;
    
    try {
        const response = await fetch(`${API_URL}/chats`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ title, modelId, systemPrompt })
        });
        
        if (!response.ok) {
            const error = await parseError(response);
            throw error;
        }
        
        const chat = await response.json();
        closeNewChatModal();
        loadChats();
        loadChat(chat.id);
        showToast('Чат создан', 'success');
    } catch (error) {
        handleError(error);
    }
}

// Toggle sidebar on mobile
function toggleSidebar() {
    document.getElementById('sidebar').classList.toggle('open');
}

// Logout
function logout() {
    localStorage.clear();
    window.location.href = '/login.html';
}

// Enter to send message
document.getElementById('messageInput').addEventListener('keypress', (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault();
        sendMessage();
    }
});
