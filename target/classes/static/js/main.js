// Main JS functions for Smart Car Rental Management System

document.addEventListener('DOMContentLoaded', () => {
    // 1. Auto-close Alerts after 5 seconds
    const alerts = document.querySelectorAll('.alert-custom');
    alerts.forEach(alert => {
        setTimeout(() => {
            alert.style.transition = 'opacity 0.6s ease';
            alert.style.opacity = '0';
            setTimeout(() => {
                alert.remove();
            }, 600);
        }, 5000);
    });

    // 2. Client-side Booking Date & Price Calculator
    const startDateInput = document.getElementById('startDate');
    const endDateInput = document.getElementById('endDate');
    const costCalculatorCard = document.getElementById('costCalculatorCard');
    const calcDaysSpan = document.getElementById('calcDays');
    const calcTotalSpan = document.getElementById('calcTotal');

    if (startDateInput && endDateInput && costCalculatorCard) {
        const pricePerDay = parseFloat(document.getElementById('pricePerDay').value);

        const calculateCost = () => {
            const startDateVal = startDateInput.value;
            const endDateVal = endDateInput.value;

            if (startDateVal && endDateVal) {
                const start = new Date(startDateVal);
                const end = new Date(endDateVal);

                if (end >= start) {
                    const diffTime = Math.abs(end - start);
                    let diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
                    if (diffDays === 0) diffDays = 1; // Minimum 1 day rental

                    const totalCost = diffDays * pricePerDay;

                    calcDaysSpan.textContent = diffDays;
                    calcTotalSpan.textContent = totalCost.toFixed(2);
                    costCalculatorCard.classList.remove('d-none');
                } else {
                    costCalculatorCard.classList.add('d-none');
                }
            } else {
                costCalculatorCard.classList.add('d-none');
            }
        };

        startDateInput.addEventListener('change', calculateCost);
        endDateInput.addEventListener('change', calculateCost);
    }

    // 3. Simple Form Validation Utility
    const forms = document.querySelectorAll('.needs-validation-custom');
    forms.forEach(form => {
        form.addEventListener('submit', event => {
            let isValid = true;
            const inputs = form.querySelectorAll('input[required], select[required], textarea[required]');
            
            inputs.forEach(input => {
                if (!input.value.trim()) {
                    input.classList.add('is-invalid');
                    isValid = false;
                } else {
                    input.classList.remove('is-invalid');
                }
            });

            if (!isValid) {
                event.preventDefault();
                event.stopPropagation();
            }
        });
    });
});
