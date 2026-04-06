const API_BASE_URL = 'http://localhost:9090/api';

// Utility: Check auth
function getUserId() {
    return localStorage.getItem('userId');
}

function logout() {
    localStorage.removeItem('userId');
    window.location.href = 'login.html';
}

// 1. Auth Logic
const loginForm = document.getElementById('loginForm');
if (loginForm) {
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;
        
        try {
            const res = await fetch(`${API_BASE_URL}/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });
            if (res.ok) {
                const data = await res.json();
                localStorage.setItem('userId', data.id);
                window.location.href = 'dashboard.html';
            } else {
                alert("Login Failed: " + await res.text());
            }
        } catch (error) {
            console.error('Error:', error);
            alert("Error connecting to server. Make sure the backend is running.");
        }
    });
}

const registerForm = document.getElementById('registerForm');
if (registerForm) {
    registerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const name = document.getElementById('name').value;
        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;
        
        try {
            const res = await fetch(`${API_BASE_URL}/register`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name, email, password })
            });
            if (res.ok) {
                const data = await res.json();
                localStorage.setItem('userId', data.id);
                window.location.href = 'dashboard.html';
            } else {
                alert("Registration Failed: " + await res.text());
            }
        } catch (error) {
            console.error('Error:', error);
        }
    });
}

// 2. Dashboard Logic
let portfolioChart;
let currentInvestments = [];

async function loadDashboard() {
    const userId = getUserId();
    if (!userId) return window.location.href = 'login.html';

    loadLiveStocks();

    try {
        const res = await fetch(`${API_BASE_URL}/portfolio/view/${userId}`);
        if (res.ok) {
            const data = await res.json();
            currentInvestments = data.investments;
            document.getElementById('totalValue').innerText = `$${data.totalValue.toFixed(2)}`;
            const riskEl = document.getElementById('riskLevel');
            riskEl.innerText = data.riskLevel;
            riskEl.style.color = data.riskLevel === 'High' ? 'var(--loss-red)' : (data.riskLevel === 'Medium' ? 'yellow' : 'var(--profit-green)');
            
            renderChart(data.investments);
            
            // Auto Update Live Prices every 10 seconds
            if (!window.liveIntervalAdded) {
                setInterval(loadLiveStocks, 10000); // 10 seconds auto-refresh
                window.liveIntervalAdded = true;
            }
        }
    } catch (error) {
        console.error('Error fetching dashboard:', error);
    }
}

function renderChart(investments) {
    if (!investments || investments.length === 0) return;
    
    const types = {};
    investments.forEach(inv => {
        types[inv.assetType] = (types[inv.assetType] || 0) + inv.amountInvested;
    });
    
    const ctx = document.getElementById('portfolioChart').getContext('2d');
    if (portfolioChart) portfolioChart.destroy();
    
    portfolioChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: Object.keys(types),
            datasets: [{
                data: Object.values(types),
                backgroundColor: ['#3b82f6', '#10b981', '#ef4444', '#f59e0b', '#8b5cf6'],
                borderColor: '#1e293b',
                borderWidth: 3,
                hoverOffset: 10
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: { position: 'bottom', labels: { color: 'white' } }
            }
        }
    });
}

async function loadLiveStocks() {
    try {
        const res = await fetch(`${API_BASE_URL}/stocks/live`);
        if (res.ok) {
            const data = await res.json();
            const tbody = document.getElementById('liveStocksBody');
            const ptbody = document.getElementById('predictionsBody');
            if (tbody) tbody.innerHTML = '';
            if (ptbody) ptbody.innerHTML = '';
            
            data.forEach(stock => {
                // Populate Live Stocks Table
                if (tbody) {
                    const tr = document.createElement('tr');
                    tr.style.borderBottom = "1px solid var(--border-color)";
                    const color = stock.change >= 0 ? 'var(--profit-green)' : 'var(--loss-red)';
                    const sign = stock.change >= 0 ? '+' : '';
                    tr.innerHTML = `
                        <td style="padding: 10px 0;">
                            <strong style="color: white;">${stock.symbol}</strong><br>
                            <small style="color: gray;">${stock.company}</small>
                        </td>
                        <td style="padding: 10px 0; font-weight: bold; color: white;">$${stock.price.toFixed(2)}</td>
                        <td style="padding: 10px 0; color: ${color}; font-weight: bold;">${sign}${stock.change}%</td>
                    `;
                    tbody.appendChild(tr);
                }
                
                // Populate AI Prediction Table (Generate mock 7D forecast logic based on real prices)
                if (ptbody) {
                    // Simple "AI" mock model
                    let volatility = Math.abs(stock.change) * 1.5;
                    let trendScore = (stock.change >= 0) ? (Math.random() * volatility) : -(Math.random() * volatility);
                    let predictedMultiplier = 1 + (trendScore / 100);
                    let predictedPrice = stock.price * predictedMultiplier;
                    
                    let signal = "Hold";
                    let signalColor = "yellow";
                    if (predictedMultiplier > 1.02) { signal = "Strong Buy"; signalColor = "var(--profit-green)"; }
                    else if (predictedMultiplier > 1.005) { signal = "Buy"; signalColor = "var(--primary-color)"; }
                    else if (predictedMultiplier < 0.98) { signal = "Strong Sell"; signalColor = "var(--loss-red)"; }
                    else if (predictedMultiplier < 0.995) { signal = "Sell"; signalColor = "orange"; }
                    
                    const ptr = document.createElement('tr');
                    ptr.style.borderBottom = "1px solid var(--border-color)";
                    ptr.innerHTML = `
                        <td style="padding: 10px;">
                            <strong>${stock.symbol}</strong>
                        </td>
                        <td style="padding: 10px; color: white;">$${stock.price.toFixed(2)}</td>
                        <td style="padding: 10px; font-weight: bold; color: ${(predictedPrice > stock.price) ? 'var(--profit-green)' : 'var(--loss-red)'};">$${predictedPrice.toFixed(2)}</td>
                        <td style="padding: 10px;">
                            <span style="background: ${signalColor}22; border: 1px solid ${signalColor}; color: ${signalColor}; padding: 4px 10px; border-radius: 4px; font-size: 0.85rem; font-weight: bold;">
                                ${signal}
                            </span>
                        </td>
                    `;
                    ptbody.appendChild(ptr);
                }
            });
            
            // Recalculate Portfolio Total Value based on Live Market data!
            if (currentInvestments && currentInvestments.length > 0) {
                let liveTotal = 0;
                currentInvestments.forEach(inv => {
                    let liveStock = data.find(s => s.symbol.toUpperCase() === inv.assetName.toUpperCase());
                    if (liveStock) {
                        // Apply live percentage change to investment amount
                        liveTotal += inv.amountInvested * (1 + (liveStock.change / 100));
                    } else {
                        // Fallback to original amount if not an API tracked stock
                        liveTotal += inv.amountInvested;
                    }
                });
                
                const totalEl = document.getElementById('totalValue');
                if (totalEl) {
                    const previousValue = parseFloat(totalEl.innerText.replace('$', ''));
                    totalEl.innerText = `$${liveTotal.toFixed(2)}`;
                    
                    // Flash effect to show it updated real-time
                    if (liveTotal !== previousValue && previousValue > 0) {
                        totalEl.style.color = liveTotal > previousValue ? "var(--profit-green)" : "var(--loss-red)";
                        setTimeout(() => totalEl.style.color = "", 1500);
                    }
                }
            }
        }
    } catch (error) {
        console.error('Error fetching live stocks:', error);
    }
}

// 3. Portfolio Logic
const addInvestmentForm = document.getElementById('addInvestmentForm');
if (addInvestmentForm) {
    addInvestmentForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const userId = getUserId();
        const payload = {
            assetName: document.getElementById('assetName').value,
            assetType: document.getElementById('assetType').value,
            amountInvested: parseFloat(document.getElementById('amount').value)
        };
        
        try {
            const res = await fetch(`${API_BASE_URL}/portfolio/add/${userId}`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            if (res.ok) {
                loadPortfolioList();
                addInvestmentForm.reset();
            } else {
                alert("Failed to add investment");
            }
        } catch (error) {
            console.error(error);
        }
    });
}

async function loadPortfolioList() {
    const userId = getUserId();
    if (!userId) return window.location.href = 'login.html';
    
    try {
        const res = await fetch(`${API_BASE_URL}/portfolio/view/${userId}`);
        if (res.ok) {
            const data = await res.json();
            const tbody = document.getElementById('investmentsTableBody');
            tbody.innerHTML = '';
            
            if (data.investments.length === 0) {
                tbody.innerHTML = '<tr><td colspan="4">No investments found. Add one above!</td></tr>';
                return;
            }
            
            data.investments.forEach(inv => {
                const tr = document.createElement('tr');
                let typeColor = "#60a5fa"; // default blue
                if (inv.assetType === "Crypto") typeColor = "#f59e0b"; // gold/orange
                if (inv.assetType === "Bond") typeColor = "#10b981"; // green
                
                tr.innerHTML = `
                    <td style="font-weight: 500;">${inv.assetName}</td>
                    <td>
                        <span style="background: ${typeColor}22; border: 1px solid ${typeColor}; color: ${typeColor}; padding: 3px 8px; border-radius: 4px; font-size: 0.8rem; font-weight: bold;">
                            ${inv.assetType}
                        </span>
                    </td>
                    <td style="font-weight: 600;">$${inv.amountInvested.toFixed(2)}</td>
                    <td><button class="btn btn-red" onclick="deleteInvestment(${inv.id})" style="padding: 5px 10px; font-size: 0.8rem;">Delete</button></td>
                `;
                tbody.appendChild(tr);
            });
        }
    } catch (error) {
        console.error(error);
    }
}

window.deleteInvestment = async (investmentId) => {
    const userId = getUserId();
    try {
        const res = await fetch(`${API_BASE_URL}/portfolio/delete/${userId}/${investmentId}`, {
            method: 'DELETE'
        });
        if (res.ok) {
            loadPortfolioList();
        }
    } catch (error) {
        console.error(error);
    }
};

// 4. Recommendation Logic
async function loadRecommendations() {
    const userId = getUserId();
    if (!userId) return window.location.href = 'login.html';
    
    try {
        // Load Rebalance text
        const rebRes = await fetch(`${API_BASE_URL}/portfolio/rebalance/${userId}`);
        if (rebRes.ok) {
            document.getElementById('rebalanceText').innerText = await rebRes.text();
        }
        
        // Load Recommendations table
        const recRes = await fetch(`${API_BASE_URL}/portfolio/recommendation/${userId}`);
        if (recRes.ok) {
            const data = await recRes.json();
            const tbody = document.getElementById('recommendationsTableBody');
            tbody.innerHTML = '';
            
            if (data.length === 0) {
                tbody.innerHTML = '<tr><td colspan="3">No recommendations available at this point.</td></tr>';
                return;
            }
            
            data.forEach(rec => {
                const tr = document.createElement('tr');
                let color = "white";
                if(rec.actionType.includes("Buy")) color = "var(--primary-color)";
                if(rec.actionType.includes("Sell")) color = "var(--loss-red)";
                
                tr.innerHTML = `
                    <td>${rec.suggestedDate}</td>
                    <td>${rec.suggestionText}</td>
                    <td style="color: ${color}; font-weight: bold;">${rec.actionType}</td>
                `;
                tbody.appendChild(tr);
            });
        }
    } catch (error) {
        console.error(error);
    }
}

// 5. Export Report Logic
window.exportReport = async () => {
    if (!currentInvestments || currentInvestments.length === 0) {
        alert("Your portfolio is empty. Add investments first before exporting.");
        return;
    }
    
    let csvContent = "data:text/csv;charset=utf-8,";
    csvContent += "Asset Name,Asset Type,Amount Invested ($),Investment Date\n";
    
    currentInvestments.forEach(inv => {
        let dateVal = inv.investmentDate ? inv.investmentDate : new Date().toISOString().split('T')[0];
        let row = `${inv.assetName},${inv.assetType},${inv.amountInvested.toFixed(2)},${dateVal}`;
        csvContent += row + "\r\n";
    });
    
    const encodedUri = encodeURI(csvContent);
    const link = document.createElement("a");
    link.setAttribute("href", encodedUri);
    link.setAttribute("download", `Portfolio_Report_${new Date().toISOString().split('T')[0]}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
};
