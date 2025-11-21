// Authentication JavaScript

const API_URL = 'http://localhost:8080/api';

// Parse error from response
async function parseError(response) {
    const error = {
        status: response.status,
        statusCode: response.status
    };
    
    try {
        const data = await response.json();
        error.message = data.message || data.error || `HTTP ${response.status}`;
    } catch (e) {
        error.message = `HTTP ${response.status}`;
    }
    
    return error;
}

// Show error in form
function showFormError(errorDiv, message) {
    errorDiv.textContent = message;
    errorDiv.classList.add('show');
    
    // Auto-hide after 5 seconds
    setTimeout(() => {
        errorDiv.classList.remove('show');
    }, 5000);
}

// Show login form
function showLogin() {
    document.getElementById('loginForm').style.display = 'block';
    document.getElementById('registerForm').style.display = 'none';
    document.querySelectorAll('.tab-btn')[0].classList.add('active');
    document.querySelectorAll('.tab-btn')[1].classList.remove('active');
}

// Show register form
function showRegister() {
    document.getElementById('loginForm').style.display = 'none';
    document.getElementById('registerForm').style.display = 'block';
    document.querySelectorAll('.tab-btn')[0].classList.remove('active');
    document.querySelectorAll('.tab-btn')[1].classList.add('active');
}

// Handle login
document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;
    const errorDiv = document.getElementById('loginError');
    
    // Clear previous errors
    errorDiv.classList.remove('show');
    
    try {
        const response = await fetch(`${API_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        });
        
        if (response.ok) {
            const data = await response.json();
            localStorage.setItem('token', data.token);
            localStorage.setItem('userId', data.userId);
            localStorage.setItem('username', data.username);
            window.location.href = '/chat.html';
        } else {
            const error = await parseError(response);
            showFormError(errorDiv, error.message || 'Ошибка входа');
        }
    } catch (error) {
        // Network error
        if (error instanceof TypeError && error.message.includes('fetch')) {
            showFormError(errorDiv, 'Ошибка подключения к серверу. Проверьте соединение');
        } else {
            showFormError(errorDiv, error.message || 'Ошибка входа');
        }
    }
});

// Handle registration
document.getElementById('registerForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const username = document.getElementById('registerUsername').value;
    const email = document.getElementById('registerEmail').value;
    const password = document.getElementById('registerPassword').value;
    const errorDiv = document.getElementById('registerError');
    
    // Clear previous errors
    errorDiv.classList.remove('show');
    
    try {
        const response = await fetch(`${API_URL}/auth/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, email, password })
        });
        
        if (response.ok) {
            const data = await response.json();
            localStorage.setItem('token', data.token);
            localStorage.setItem('userId', data.userId);
            localStorage.setItem('username', data.username);
            window.location.href = '/chat.html';
        } else {
            const error = await parseError(response);
            showFormError(errorDiv, error.message || 'Ошибка регистрации');
        }
    } catch (error) {
        // Network error
        if (error instanceof TypeError && error.message.includes('fetch')) {
            showFormError(errorDiv, 'Ошибка подключения к серверу. Проверьте соединение');
        } else {
            showFormError(errorDiv, error.message || 'Ошибка регистрации');
        }
    }
});
