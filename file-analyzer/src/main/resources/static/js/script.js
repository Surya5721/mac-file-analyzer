let currentIndex = 0;
let myChart;

function updateUI() {
    if (!reports || reports.length === 0) {
        alert("No analysis data available!");
        return;
    }

    const data = reports[currentIndex];

    // English: Setting values to HTML IDs
    // Tamil: HTML-இல் உள்ள ID-களுக்கு மதிப்பினை வழங்குகிறது
    document.getElementById('fileName').innerText = data.fileName;
    document.getElementById('loc').innerText = data.totalLines;
    document.getElementById('blank').innerText = data.blankLines;
    document.getElementById('comments').innerText = data.commentLines;
    document.getElementById('methods').innerText = data.methodCount;
    document.getElementById('score').innerText = data.complexityScore;
    document.getElementById('suggestion').innerText = data.suggestion;
    document.getElementById('pageInfo').innerText = `File ${currentIndex + 1} of ${reports.length}`;

    renderChart(data);
}

function renderChart(data) {
    const ctx = document.getElementById('loopChart').getContext('2d');
    if (myChart) myChart.destroy();

    myChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['For Loops', 'While Loops', 'Switch'],
            datasets: [{
                data: [data.forLoops, data.whileLoops, data.switchConditions],
                backgroundColor: ['#2563eb', '#10b981', '#f59e0b']
            }]
        }
    });
}

function nextFile() {
    if (currentIndex < reports.length - 1) {
        currentIndex++;
        updateUI();
    }
}

function prevFile() {
    if (currentIndex > 0) {
        currentIndex--;
        updateUI();
    }
}

// Initial call to fill the page on load
window.onload = updateUI;