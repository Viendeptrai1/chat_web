// Chat JavaScript

let stompClient = null;
let currentUser = null;
let selectedUser = null;
let users = [];
let messages = {};

// Initialize chat when page loads
window.addEventListener('load', function() {
    const user = localStorage.getItem('currentUser');
    
    if (!user) {
        // Not logged in, redirect to login
        window.location.href = '/';
        return;
    }
    
    currentUser = JSON.parse(user);
    document.getElementById('currentUser').textContent = currentUser.username;
    
    // Connect to WebSocket
    connect();
    
    // Load users
    loadUsers();
    
    // Setup event listeners
    setupEventListeners();
});

// Connect to WebSocket
function connect() {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, function(frame) {
        console.log('Connected: ' + frame);
        
        // Subscribe to user's private queue
        stompClient.subscribe('/user/queue/messages', function(message) {
            const chatMessage = JSON.parse(message.body);
            displayMessage(chatMessage);
        });
        
        // Subscribe to user status updates
        stompClient.subscribe('/topic/user.status', function(message) {
            const statusUpdate = JSON.parse(message.body);
            updateUserStatus(statusUpdate.username, statusUpdate.online);
        });
        
        // Send user online status
        stompClient.send("/app/chat.addUser", {}, JSON.stringify({
            sender: currentUser.username,
            type: 'JOIN'
        }));
    }, function(error) {
        console.log('STOMP error: ' + error);
        setTimeout(connect, 5000); // Retry connection
    });
}

// Load users from server
async function loadUsers() {
    try {
        const response = await fetch('/api/users');
        
        if (response.ok) {
            users = await response.json();
            displayUsers();
        }
    } catch (error) {
        console.error('Error loading users:', error);
    }
}

// Display users in sidebar
function displayUsers() {
    const usersList = document.getElementById('usersList');
    usersList.innerHTML = '';
    
    // Filter out current user and AI bot
    const otherUsers = users.filter(user => 
        user.username !== currentUser.username && user.username !== 'ai-bot'
    );
    
    otherUsers.forEach(user => {
        const userElement = createUserElement(user);
        usersList.appendChild(userElement);
    });
}

// Create user element
function createUserElement(user) {
    const userDiv = document.createElement('div');
    userDiv.className = 'user-item';
    userDiv.onclick = () => selectUser(user.username);
    
    userDiv.innerHTML = `
        <div class="user-avatar">
            ${user.fullName ? user.fullName.charAt(0).toUpperCase() : user.username.charAt(0).toUpperCase()}
            <div class="${user.onlineStatus ? 'online-indicator' : 'offline-indicator'}"></div>
        </div>
        <div class="user-details">
            <div class="user-name">${user.fullName || user.username}</div>
            <div class="user-status ${user.onlineStatus ? 'online' : 'offline'}">
                ${user.onlineStatus ? 'Trực tuyến' : 'Ngoại tuyến'}
            </div>
        </div>
    `;
    
    return userDiv;
}

// Select user to chat with
function selectUser(username) {
    selectedUser = username;
    
    // Update UI
    document.querySelectorAll('.user-item').forEach(item => {
        item.classList.remove('active');
    });
    
    event.currentTarget.classList.add('active');
    
    // Update chat header
    const user = users.find(u => u.username === username);
    if (user) {
        document.getElementById('chatUserName').textContent = user.fullName || user.username;
        document.getElementById('chatUserStatus').textContent = user.onlineStatus ? 'Trực tuyến' : 'Ngoại tuyến';
        document.getElementById('chatUserAvatar').textContent = 
            user.username === 'ai-bot' ? '🤖' : 
            (user.fullName ? user.fullName.charAt(0).toUpperCase() : user.username.charAt(0).toUpperCase());
    }
    
    // Show chat input
    document.getElementById('chatInputContainer').style.display = 'block';
    
    // Load chat history
    loadChatHistory(username);
}

// Load chat history
async function loadChatHistory(username) {
    try {
        const response = await fetch(`/api/chat/history?user1=${currentUser.username}&user2=${username}`);
        
        if (response.ok) {
            const history = await response.json();
            displayChatHistory(history);
        }
    } catch (error) {
        console.error('Error loading chat history:', error);
    }
}

// Display chat history
function displayChatHistory(history) {
    const chatMessages = document.getElementById('chatMessages');
    chatMessages.innerHTML = '';
    
    if (history.length === 0) {
        chatMessages.innerHTML = `
            <div class="welcome-message">
                <h3>Bắt đầu cuộc trò chuyện với ${selectedUser === 'ai-bot' ? 'AI Assistant' : selectedUser}</h3>
                <p>Gửi tin nhắn đầu tiên để bắt đầu!</p>
            </div>
        `;
        return;
    }
    
    history.forEach(message => {
        displayMessage(message);
    });
    
    // Scroll to bottom
    scrollToBottom();
}

// Display a message
function displayMessage(message) {
    const chatMessages = document.getElementById('chatMessages');
    
    // Remove welcome message if exists
    const welcomeMessage = chatMessages.querySelector('.welcome-message');
    if (welcomeMessage) {
        welcomeMessage.remove();
    }
    
    const messageDiv = document.createElement('div');
    messageDiv.className = `message ${message.sender === currentUser.username ? 'sent' : 'received'} ${message.messageType === 'AI_RESPONSE' ? 'ai' : ''}`;
    
    const time = new Date(message.timestamp).toLocaleTimeString('vi-VN', {
        hour: '2-digit',
        minute: '2-digit'
    });
    
    messageDiv.innerHTML = `
        <div class="message-content">
            ${message.content}
            <div class="message-time">${time}</div>
        </div>
    `;
    
    chatMessages.appendChild(messageDiv);
    scrollToBottom();
}

// Send message
function sendMessage() {
    const messageInput = document.getElementById('messageInput');
    const content = messageInput.value.trim();
    
    if (!content || !selectedUser) return;
    
    const message = {
        sender: currentUser.username,
        receiver: selectedUser,
        content: content,
        messageType: 'TEXT'
    };
    
    // Send via WebSocket
    if (selectedUser === 'ai-bot') {
        stompClient.send("/app/chat.ai", {}, JSON.stringify(message));
    } else {
        stompClient.send("/app/chat.private", {}, JSON.stringify(message));
    }
    
    // Clear input
    messageInput.value = '';
}

// Update user status
function updateUserStatus(username, isOnline) {
    const user = users.find(u => u.username === username);
    if (user) {
        user.onlineStatus = isOnline;
        displayUsers(); // Refresh user list
    }
    
    // Update chat header if this is the selected user
    if (selectedUser === username) {
        document.getElementById('chatUserStatus').textContent = isOnline ? 'Trực tuyến' : 'Ngoại tuyến';
    }
}

// Scroll to bottom of chat
function scrollToBottom() {
    const chatMessages = document.getElementById('chatMessages');
    chatMessages.scrollTop = chatMessages.scrollHeight;
}

// Setup event listeners
function setupEventListeners() {
    // Send button click
    document.getElementById('sendBtn').addEventListener('click', sendMessage);
    
    // Enter key in message input
    document.getElementById('messageInput').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            sendMessage();
        }
    });
    
    // Logout button
    document.getElementById('logoutBtn').addEventListener('click', logout);
    
    // Search users
    document.getElementById('searchUsers').addEventListener('input', function(e) {
        const searchTerm = e.target.value.toLowerCase();
        const userItems = document.querySelectorAll('.user-item');
        
        userItems.forEach(item => {
            const userName = item.querySelector('.user-name').textContent.toLowerCase();
            if (userName.includes(searchTerm)) {
                item.style.display = 'flex';
            } else {
                item.style.display = 'none';
            }
        });
    });
}

// Logout
async function logout() {
    try {
        await fetch('/web/logout', {
            method: 'POST'
        });
    } catch (error) {
        console.error('Logout error:', error);
    } finally {
        // Disconnect WebSocket
        if (stompClient) {
            stompClient.disconnect();
        }
        
        // Clear local storage
        localStorage.removeItem('currentUser');
        
        // Redirect to login
        window.location.href = '/';
    }
}

// Handle page unload
window.addEventListener('beforeunload', function() {
    if (stompClient) {
        stompClient.disconnect();
    }
});
