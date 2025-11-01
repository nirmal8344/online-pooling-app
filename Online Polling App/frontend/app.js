const API_BASE_URL = 'http://localhost:8080/api';

let currentPolls = [];
let currentPoll = null;

// Initialize app
document.addEventListener('DOMContentLoaded', function() {
    loadPolls();
    setupEventListeners();
    setDefaultCloseTime();
});

function setupEventListeners() {
    // Create poll form
    document.getElementById('createPollForm').addEventListener('submit', handleCreatePoll);
}

function setDefaultCloseTime() {
    const now = new Date();
    now.setDate(now.getDate() + 7); // Default to 7 days from now
    const datetimeLocal = now.toISOString().slice(0, 16);
    document.getElementById('closesAt').value = datetimeLocal;
}

// Navigation functions
function showPage(pageId) {
    // Hide all pages
    document.querySelectorAll('.page').forEach(page => {
        page.classList.remove('active');
    });
    
    // Show selected page
    document.getElementById(pageId).classList.add('active');
    
    // Update nav buttons
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    
    // Update active nav button
    if (pageId === 'polls-list') {
        document.querySelector('.nav-btn[onclick="showPage(\'polls-list\')"]').classList.add('active');
    } else if (pageId === 'create-poll') {
        document.querySelector('.nav-btn[onclick="showPage(\'create-poll\')"]').classList.add('active');
    }
    
    // Load data if needed
    if (pageId === 'polls-list') {
        loadPolls();
    }
}

// Poll management functions
async function loadPolls() {
    try {
        showLoading('pollsContainer');
        const response = await fetch(`${API_BASE_URL}/polls`);
        if (!response.ok) throw new Error('Failed to load polls');
        
        currentPolls = await response.json();
        renderPolls(currentPolls);
    } catch (error) {
        showError('pollsContainer', 'Failed to load polls: ' + error.message);
    }
}

function renderPolls(polls) {
    const container = document.getElementById('pollsContainer');
    
    if (polls.length === 0) {
        container.innerHTML = `
            <div class="loading">
                <i class="fas fa-poll" style="font-size: 3rem; margin-bottom: 20px; color: #a0aec0;"></i>
                <h3>No polls available</h3>
                <p>Be the first to create a poll!</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = polls.map(poll => `
        <div class="poll-card">
            <div class="poll-question">${escapeHtml(poll.question)}</div>
            <div class="poll-meta">
                <div class="poll-owner">
                    <i class="fas fa-user"></i>
                    ${escapeHtml(poll.owner)}
                </div>
                <div class="poll-status ${poll.canVote ? 'status-active' : 'status-closed'}">
                    ${poll.canVote ? 'Active' : 'Closed'}
                </div>
            </div>
            <div class="poll-options">
                ${poll.options.map(option => `
                    <div class="option-item">${escapeHtml(option.text)}</div>
                `).join('')}
            </div>
            <div class="poll-actions">
                <button class="btn btn-primary" onclick="viewPoll(${poll.id})">
                    <i class="fas fa-eye"></i> View Details
                </button>
                ${poll.canVote ? `
                    <button class="btn btn-success" onclick="viewPoll(${poll.id})">
                        <i class="fas fa-vote-yea"></i> Vote
                    </button>
                ` : `
                    <button class="btn btn-secondary" onclick="viewPoll(${poll.id})">
                        <i class="fas fa-chart-bar"></i> Results
                    </button>
                `}
            </div>
        </div>
    `).join('');
}

async function viewPoll(pollId) {
    try {
        showLoading('pollDetailContainer');
        const response = await fetch(`${API_BASE_URL}/polls/${pollId}`);
        if (!response.ok) throw new Error('Failed to load poll');
        
        currentPoll = await response.json();
        renderPollDetail(currentPoll);
        showPage('poll-detail');
    } catch (error) {
        showError('pollDetailContainer', 'Failed to load poll: ' + error.message);
    }
}

function renderPollDetail(poll) {
    const container = document.getElementById('pollDetailContainer');
    document.getElementById('pollDetailTitle').textContent = escapeHtml(poll.question);
    
    container.innerHTML = `
        <div class="poll-detail-card">
            <div class="poll-detail-question">${escapeHtml(poll.question)}</div>
            <div class="poll-meta">
                <div class="poll-owner">
                    <i class="fas fa-user"></i>
                    Created by ${escapeHtml(poll.owner)}
                </div>
                <div class="poll-status ${poll.canVote ? 'status-active' : 'status-closed'}">
                    ${poll.canVote ? 'Active' : 'Closed'}
                </div>
            </div>
            
            ${poll.canVote ? `
                <div class="voting-section">
                    <h3>Cast Your Vote</h3>
                    <form id="voteForm" class="vote-form">
                        <div class="voter-input">
                            <input type="text" id="voterName" placeholder="Enter your name" required>
                        </div>
                        <div class="vote-options">
                            ${poll.options.map(option => `
                                <div class="vote-option">
                                    <input type="radio" name="option" value="${option.id}" id="option-${option.id}">
                                    <label for="option-${option.id}">${escapeHtml(option.text)}</label>
                                </div>
                            `).join('')}
                        </div>
                        <button type="submit" class="btn btn-primary">
                            <i class="fas fa-vote-yea"></i> Submit Vote
                        </button>
                    </form>
                </div>
            ` : ''}
            
            <div class="results-section">
                <h3 class="results-title">Poll Results</h3>
                <div class="results-chart">
                    ${poll.options.map(option => {
                        const percentage = poll.totalVotes > 0 ? 
                            ((option.voteCount / poll.totalVotes) * 100).toFixed(1) : 0;
                        return `
                            <div class="result-item">
                                <div class="result-header">
                                    <div class="result-text">${escapeHtml(option.text)}</div>
                                    <div class="result-stats">${option.voteCount} votes (${percentage}%)</div>
                                </div>
                                <div class="progress-bar">
                                    <div class="progress-fill" style="width: ${percentage}%"></div>
                                </div>
                            </div>
                        `;
                    }).join('')}
                </div>
                <div style="text-align: center; margin-top: 20px; color: #718096;">
                    Total Votes: ${poll.totalVotes}
                </div>
            </div>
        </div>
    `;
    
    // Setup vote form
    if (poll.canVote) {
        document.getElementById('voteForm').addEventListener('submit', handleVote);
    }
}

async function handleVote(event) {
    event.preventDefault();
    
    const voterName = document.getElementById('voterName').value.trim();
    const selectedOption = document.querySelector('input[name="option"]:checked');
    
    if (!voterName) {
        alert('Please enter your name');
        return;
    }
    
    if (!selectedOption) {
        alert('Please select an option');
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/polls/${currentPoll.id}/vote`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                optionId: parseInt(selectedOption.value),
                voter: voterName
            })
        });
        
        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || 'Failed to submit vote');
        }
        
        const updatedPoll = await response.json();
        currentPoll = updatedPoll;
        renderPollDetail(updatedPoll);
        showSuccess('Vote submitted successfully!');
        
    } catch (error) {
        alert('Error: ' + error.message);
    }
}

// Create poll functions
async function handleCreatePoll(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    const options = Array.from(document.querySelectorAll('input[name="options"]'))
        .map(input => input.value.trim())
        .filter(value => value);
    
    if (options.length < 2) {
        alert('Please provide at least 2 options');
        return;
    }
    
    const pollData = {
        owner: formData.get('owner'),
        question: formData.get('question'),
        closesAt: formData.get('closesAt'),
        options: options
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/polls`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(pollData)
        });
        
        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || 'Failed to create poll');
        }
        
        const newPoll = await response.json();
        showSuccess('Poll created successfully!');
        event.target.reset();
        setDefaultCloseTime();
        showPage('polls-list');
        loadPolls();
        
    } catch (error) {
        alert('Error: ' + error.message);
    }
}

function addOption() {
    const container = document.getElementById('optionsContainer');
    const optionCount = container.children.length + 1;
    
    const optionDiv = document.createElement('div');
    optionDiv.className = 'option-input';
    optionDiv.innerHTML = `
        <input type="text" name="options" placeholder="Option ${optionCount}" required>
        <button type="button" onclick="removeOption(this)" class="remove-option">
            <i class="fas fa-times"></i>
        </button>
    `;
    
    container.appendChild(optionDiv);
}

function removeOption(button) {
    const container = document.getElementById('optionsContainer');
    if (container.children.length > 2) {
        button.parentElement.remove();
    } else {
        alert('At least 2 options are required');
    }
}

// Utility functions
function filterPolls() {
    const searchTerm = document.getElementById('searchInput').value.toLowerCase();
    const filteredPolls = currentPolls.filter(poll => 
        poll.question.toLowerCase().includes(searchTerm) ||
        poll.owner.toLowerCase().includes(searchTerm)
    );
    renderPolls(filteredPolls);
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function showLoading(containerId) {
    document.getElementById(containerId).innerHTML = `
        <div class="loading">
            <i class="fas fa-spinner fa-spin" style="font-size: 2rem; margin-bottom: 15px;"></i>
            <p>Loading...</p>
        </div>
    `;
}

function showError(containerId, message) {
    document.getElementById(containerId).innerHTML = `
        <div class="error">
            <i class="fas fa-exclamation-triangle"></i>
            ${escapeHtml(message)}
        </div>
    `;
}

function showSuccess(message) {
    const successDiv = document.createElement('div');
    successDiv.className = 'success';
    successDiv.innerHTML = `<i class="fas fa-check-circle"></i> ${escapeHtml(message)}`;
    
    const mainContent = document.querySelector('.main-content');
    mainContent.insertBefore(successDiv, mainContent.firstChild);
    
    setTimeout(() => {
        successDiv.remove();
    }, 3000);
}
