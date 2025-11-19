
const dataElement = document.getElementById('weekly-sales-data');

const weeklyLabels = JSON.parse(dataElement.getAttribute('data-labels'));
const weeklyData = JSON.parse(dataElement.getAttribute('data-values'));

// create chart
const ctx = document.getElementById('weeklySalesChart').getContext('2d');
const weeklySalesChart = new Chart(ctx, {
    type: 'line',
    data: {
        labels: weeklyLabels,
        datasets: [{
            label: '€ Sales',
            data: weeklyData,
            borderColor: '#4F46E5',
            backgroundColor: 'rgba(79, 70, 229, 0.1)',
            tension: 0.4,
            fill: true,
            pointRadius: 4
        }]
    },
    options: {
        plugins: {
            legend: { display: false }
        },
        scales: {
            y: { beginAtZero: true }
        }
    }
});