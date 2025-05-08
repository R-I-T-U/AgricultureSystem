const today = new Date();
const yyyy = today.getFullYear();
const mm = String(today.getMonth() + 1).padStart(2, '0');
const dd = String(today.getDate()).padStart(2, '0');

// Format today's date as YYYY-MM-DD
const minDate = `${yyyy}-${mm}-${dd}`;

// Calculate the max date (1 year from today)
const maxDate = new Date(today);
maxDate.setFullYear(maxDate.getFullYear() + 1);
const maxFormatted = maxDate.toISOString().split('T')[0];

// Set min and max attributes on the date input
const input = document.getElementById('predictionDate');
input.setAttribute('min', minDate);
input.setAttribute('max', maxFormatted);