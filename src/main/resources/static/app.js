const API_BASE = 'http://localhost:8080/cache';

let hitMissChart = null;
let performanceChart = null;

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    initializeNavigation();
    initializeOperationTabs();
    initializeCharts();
    loadInitialData();
    
    // Auto-refresh every 5 seconds
    setInterval(loadStats, 5000);
});

// Navigation
function initializeNavigation() {
    const navItems = document.querySelectorAll('.nav-item');
    const sections = document.querySelectorAll('.content-section');
    
    navItems.forEach(item => {
        item.addEventListener('click', function(e) {
            e.preventDefault();
            const targetSection = this.dataset.section;
            
            navItems.forEach(nav => nav.classList.remove('active'));
            sections.forEach(section => section.classList.remove('active'));
            
            this.classList.add('active');
            document.getElementById(targetSection).classList.add('active');
            
            // Load section-specific data
            if (targetSection === 'nodes') loadNodes();
            if (targetSection === 'logs') loadLogs();
        });
    });
}

// Operation Tabs
function initializeOperationTabs() {
    const tabBtns = document.querySelectorAll('.tab-btn');
    const forms = document.querySelectorAll('.operation-form');
    
    tabBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const operation = this.dataset.op;
            
            tabBtns.forEach(b => b.classList.remove('active'));
            forms.forEach(f => f.classList.add('hidden'));
            
            this.classList.add('active');
            document.getElementById(operation + 'Form').classList.remove('hidden');
        });
    });
}

// Initialize Charts
function initializeCharts() {
    const hitMissCtx = document.getElementById('hitMissChart').getContext('2d');
    hitMissChart = new Chart(hitMissCtx, {
        type: 'doughnut',
        data: {
            labels: ['Hits', 'Misses'],
            datasets: [{
                data: [0, 0],
                backgroundColor: ['#34d399', '#fbbf24'],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    labels: { color: '#e8eaed' }
                }
            }
        }
    });
    
    const performanceCtx = document.getElementById('performanceChart').getContext('2d');
    performanceChart = new Chart(performanceCtx, {
        type: 'line',
        data: {
            labels: [],
            datasets: [{
                label: 'Response Time (ms)',
                data: [],
                borderColor: '#4a9eff',
                backgroundColor: 'rgba(74, 158, 255, 0.1)',
                tension: 0.4,
                fill: true
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { color: '#9aa0a6' },
                    grid: { color: '#2d3748' }
                },
                x: {
                    ticks: { color: '#9aa0a6' },
                    grid: { color: '#2d3748' }
                }
            },
            plugins: {
                legend: {
                    labels: { color: '#e8eaed' }
                }
            }
        }
    });
}

// Load Initial Data
function loadInitialData() {
    loadStats();
    loadNodes();
    loadLogs();
}

// Load Statistics
async function loadStats() {
    try {
        const response = await fetch(`${API_BASE}/stats`);
        const data = await response.json();
        
        document.getElementById('totalRequests').textContent = data.totalRequests || 0;
        document.getElementById('cacheHits').textContent = data.hits || 0;
        document.getElementById('cacheMisses').textContent = data.misses || 0;
        document.getElementById('hitRate').textContent = data.hitRate || '0%';
        document.getElementById('missRate').textContent = data.missRate || '0%';
        document.getElementById('avgResponseTime').textContent = data.avgResponseTime || '0ms';
        
        // Update chart
        if (hitMissChart) {
            hitMissChart.data.datasets[0].data = [data.hits || 0, data.misses || 0];
            hitMissChart.update();
        }
    } catch (error) {
        console.error('Error loading stats:', error);
    }
}

// Load Nodes
async function loadNodes() {
    try {
        const response = await fetch(`${API_BASE}/nodes`);
        const nodes = await response.json();
        
        const nodesGrid = document.getElementById('nodesGrid');
        nodesGrid.innerHTML = '';
        
        nodes.forEach(node => {
            const nodeCard = `
                <div class="node-card">
                    <div class="node-header">
                        <h3>${node.name}</h3>
                        <span class="node-badge">${node.evictionPolicy}</span>
                    </div>
                    <div class="node-info">
                        <div class="node-info-row">
                            <span>Size:</span>
                            <strong>${node.size} / ${node.capacity}</strong>
                        </div>
                        <div class="node-info-row">
                            <span>Memory:</span>
                            <strong>${node.memoryUsage}</strong>
                        </div>
                        <div class="node-info-row">
                            <span>Evictions:</span>
                            <strong>${node.evictions}</strong>
                        </div>
                        <div class="progress-bar">
                            <div class="progress-fill" style="width: ${node.utilizationPercent}%"></div>
                        </div>
                        <div class="node-info-row">
                            <span>Utilization:</span>
                            <strong>${node.utilizationPercent}%</strong>
                        </div>
                    </div>
                </div>
            `;
            nodesGrid.innerHTML += nodeCard;
        });
    } catch (error) {
        console.error('Error loading nodes:', error);
    }
}

// Load Logs
async function loadLogs() {
    try {
        const response = await fetch(`${API_BASE}/logs`);
        const logs = await response.json();
        
        const tbody = document.getElementById('logsTableBody');
        tbody.innerHTML = '';
        
        if (logs.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="text-center">No logs yet</td></tr>';
            return;
        }
        
        logs.forEach(log => {
            const hitMissBadge = log.hitOrMiss ? 
                `<span class="badge badge-${log.hitOrMiss.toLowerCase()}">${log.hitOrMiss}</span>` : '-';
            const opBadge = `<span class="badge badge-${log.operation.toLowerCase()}">${log.operation}</span>`;
            
            const row = `
                <tr>
                    <td>${formatTimestamp(log.timestamp)}</td>
                    <td>${log.keyName}</td>
                    <td>${opBadge}</td>
                    <td>${hitMissBadge}</td>
                    <td>${log.responseTimeMs}ms</td>
                    <td>${log.nodeName || '-'}</td>
                </tr>
            `;
            tbody.innerHTML += row;
        });
    } catch (error) {
        console.error('Error loading logs:', error);
    }
}

// Cache Operations
async function performSet() {
    const key = document.getElementById('setKey').value;
    const value = document.getElementById('setValue').value;
    const ttl = document.getElementById('setTtl').value;
    
    if (!key || !value) {
        showResult({ error: 'Key and value are required' });
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/set`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ key, value, ttl: parseInt(ttl) })
        });
        
        const data = await response.json();
        showResult(data);
        loadStats();
    } catch (error) {
        showResult({ error: error.message });
    }
}

async function performGet() {
    const key = document.getElementById('getKey').value;
    
    if (!key) {
        showResult({ error: 'Key is required' });
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/get/${encodeURIComponent(key)}`);
        const data = await response.json();
        showResult(data);
        loadStats();
    } catch (error) {
        showResult({ error: error.message });
    }
}

async function performDelete() {
    const key = document.getElementById('deleteKey').value;
    
    if (!key) {
        showResult({ error: 'Key is required' });
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/delete/${encodeURIComponent(key)}`, {
            method: 'DELETE'
        });
        const data = await response.json();
        showResult(data);
        loadStats();
    } catch (error) {
        showResult({ error: error.message });
    }
}

// Show Result
function showResult(data) {
    const resultContent = document.getElementById('resultContent');
    resultContent.textContent = JSON.stringify(data, null, 2);
}

// Refresh All Data
function refreshData() {
    loadStats();
    loadNodes();
    loadLogs();
}

// Format Timestamp
function formatTimestamp(timestamp) {
    if (!timestamp) return '-';
    const date = new Date(timestamp);
    return date.toLocaleString();
}
