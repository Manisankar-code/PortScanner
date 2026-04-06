document.addEventListener('DOMContentLoaded', () => {
    // UI Elements
    const radios = document.querySelectorAll('input[name="scanMode"]');
    const customInputs = document.getElementById('customInputs');
    const rangeInputs = document.getElementById('rangeInputs');
    const scanBtn = document.getElementById('scanBtn');
    const btnText = scanBtn.querySelector('.btn-text');
    const loader = scanBtn.querySelector('.loader');
    
    // Results Elements
    const resultsSection = document.getElementById('resultsSection');
    const tbody = document.getElementById('resultsTableBody');

    // Handle Radio Changes
    radios.forEach(r => {
        r.addEventListener('change', (e) => {
            const val = e.target.value;
            if (val === 'custom') {
                customInputs.classList.remove('hidden');
                rangeInputs.classList.add('hidden');
            } else if (val === 'range') {
                rangeInputs.classList.remove('hidden');
                customInputs.classList.add('hidden');
            } else {
                customInputs.classList.add('hidden');
                rangeInputs.classList.add('hidden');
            }
        });
    });

    // Handle Scan Button
    scanBtn.addEventListener('click', async () => {
        const host = document.getElementById('host').value.trim();
        if (!host) {
            alert('Please enter a target host');
            return;
        }

        const mode = document.querySelector('input[name="scanMode"]:checked').value;
        let portsParam = '';

        if (mode === 'custom') {
            portsParam = document.getElementById('customPorts').value.trim();
            if (!portsParam) {
                alert('Please enter custom ports');
                return;
            }
        } else if (mode === 'range') {
            const start = document.getElementById('rangeStart').value;
            const end = document.getElementById('rangeEnd').value;
            if (!start || !end) {
                alert('Please enter start and end ports');
                return;
            }
            portsParam = `${start}-${end}`;
        }

        // UI Loading State
        scanBtn.disabled = true;
        btnText.textContent = 'Scanning...';
        loader.classList.remove('hidden');
        resultsSection.classList.add('hidden');
        tbody.innerHTML = '';

        try {
            const query = new URLSearchParams({ host, mode, ports: portsParam });
            // Send API Request
            const response = await fetch(`/api/scan?${query.toString()}`);
            
            if (!response.ok) {
                const err = await response.json();
                throw new Error(err.error || `HTTP Error ${response.status}`);
            }

            const data = await response.json();
            displayResults(data);
        } catch (error) {
            alert('Scan Failed: ' + error.message);
        } finally {
            scanBtn.disabled = false;
            btnText.textContent = 'Initialize Scan';
            loader.classList.add('hidden');
        }
    });

    function displayResults(data) {
        // Update summary numbers
        document.getElementById('resTotal').textContent = data.summary.total;
        document.getElementById('resOpen').textContent = data.summary.open;
        document.getElementById('resClosed').textContent = data.summary.closed;
        document.getElementById('resFiltered').textContent = data.summary.filtered;
        document.getElementById('resTime').textContent = data.summary.durationSeconds.toFixed(2) + 's';

        // Update table rows
        data.results.forEach((r, index) => {
            const tr = document.createElement('tr');
            
            const statusClass = 
                r.status === 'OPEN' ? 'status-open' :
                r.status === 'CLOSED' ? 'status-closed' : 'status-filtered';

            tr.innerHTML = `
                <td><strong>${r.port}</strong></td>
                <td><span class="status-badge ${statusClass}">${r.status}</span></td>
                <td>${r.service}</td>
                <td><span style="opacity: 0.7">${r.time}</span></td>
            `;

            // Stagger row animations seamlessly
            tr.style.animationDelay = `${(index % 20) * 0.05}s`;
            tr.classList.add('animate-row');

            tbody.appendChild(tr);
        });

        // Show section
        resultsSection.classList.remove('hidden');
        
        // Scroll to results section smoothly
        setTimeout(() => {
            resultsSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }, 100);
    }
});
