// Authentication JavaScript

let currentUser = null;

// Show register form
function showRegisterForm() {
    document.getElementById('loginForm').style.display = 'none';
    document.getElementById('registerForm').style.display = 'block';
    hideError();
}

// Show login form
function showLoginForm() {
    document.getElementById('registerForm').style.display = 'none';
    document.getElementById('loginForm').style.display = 'block';
    hideError();
}

// Show error message
function showError(message) {
    const errorDiv = document.getElementById('errorMessage');
    errorDiv.textContent = message;
    errorDiv.style.display = 'block';
}

// Hide error message
function hideError() {
    document.getElementById('errorMessage').style.display = 'none';
}

// Handle login form submission
document.getElementById('loginFormElement').addEventListener('submit', async function(e) {
    e.preventDefault();
    hideError();
    
    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;
    
    try {
        const formData = new FormData();
        formData.append('username', username);
        formData.append('password', password);
        
        const response = await fetch('/web/login', {
            method: 'POST',
            body: formData
        });
        
        const data = await response.json();
        
        if (data.success) {
            // Store user info in localStorage for frontend use
            localStorage.setItem('currentUser', JSON.stringify(data.user));
            currentUser = data.user;
            
            // Redirect to chat page
            window.location.href = '/chat';
        } else {
            showError(data.message || 'Đăng nhập thất bại');
        }
    } catch (error) {
        showError('Lỗi kết nối. Vui lòng thử lại.');
        console.error('Login error:', error);
    }
});

// Handle register form submission
document.getElementById('registerFormElement').addEventListener('submit', async function(e) {
    e.preventDefault();
    hideError();
    
    const username = document.getElementById('registerUsername').value;
    const email = document.getElementById('registerEmail').value;
    const fullName = document.getElementById('registerFullName').value;
    const password = document.getElementById('registerPassword').value;
    
    try {
        const formData = new FormData();
        formData.append('username', username);
        formData.append('email', email);
        formData.append('fullName', fullName);
        formData.append('password', password);
        
        const response = await fetch('/web/register', {
            method: 'POST',
            body: formData
        });
        
        const data = await response.json();
        
        if (data.success) {
            showError('Đăng ký thành công! Vui lòng đăng nhập.');
            showLoginForm();
            // Clear form
            document.getElementById('registerFormElement').reset();
        } else {
            showError(data.message || 'Đăng ký thất bại');
        }
    } catch (error) {
        showError('Lỗi kết nối. Vui lòng thử lại.');
        console.error('Register error:', error);
    }
});

// Check if user is already logged in
window.addEventListener('load', function() {
    const user = localStorage.getItem('currentUser');
    
    if (user) {
        // User is already logged in, redirect to chat
        window.location.href = '/chat';
    }
});
