async function loadData() {
    const [statsRes, tokensRes] = await Promise.all([fetch('/api/stats'), fetch('/api/tokens')]);
    const stats = await statsRes.json();
    const tokens = await tokensRes.json();

    document.getElementById('total').textContent = stats.total;
    document.getElementById('waiting').textContent = stats.waiting;
    document.getElementById('completed').textContent = stats.completed;

    document.getElementById('tokenTable').innerHTML = tokens.map(t => `
        <tr>
            <td>#${t.tokenId}</td>
            <td>${escapeHtml(t.customerName)}</td>
            <td>${escapeHtml(t.service)}</td>
            <td class="status-cell">${t.status}</td>
            <td>${t.counterNumber ? 'Counter ' + t.counterNumber : '—'}</td>
        </tr>`).join('');
}
function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#039;'}[m]));
}
loadData();
setInterval(loadData, 4000);
