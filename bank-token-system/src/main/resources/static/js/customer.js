const form = document.getElementById('tokenForm');
const result = document.getElementById('result');
const errorBox = document.getElementById('error');

form.addEventListener('submit', async (e) => {
    e.preventDefault();
    errorBox.classList.add('hidden');

    const payload = {
        name: document.getElementById('customerName').value,
        service: document.getElementById('service').value
    };

    try {
        const res = await fetch('/api/tokens', {
            method: 'POST',
            headers: {'Content-Type':'application/json'},
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || 'Unable to generate token.');

        document.getElementById('tokenNumber').textContent = data.tokenId;
        form.classList.add('hidden');
        result.classList.remove('hidden');
    } catch (err) {
        errorBox.textContent = err.message;
        errorBox.classList.remove('hidden');
    }
});

function resetForm() {
    form.reset();
    form.classList.remove('hidden');
    result.classList.add('hidden');
}
