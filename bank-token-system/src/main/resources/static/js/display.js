let stompClient = null;

function connect() {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    stompClient.debug = null;
    stompClient.connect({}, () => {
        setConnection(true);
        stompClient.subscribe('/topic/token-updates', refresh);
        stompClient.subscribe('/topic/counter-updates', refresh);
        refresh();
    }, () => {
        setConnection(false);
        setTimeout(connect, 2500);
    });
}

function setConnection(ok) {
    document.getElementById('connectionText').textContent = ok ? 'LIVE' : 'RECONNECTING';
    document.querySelector('.connection').classList.toggle('connected', ok);
}

async function refresh() {
    try {
        const res = await fetch('/api/counters');
        const counters = await res.json();
        const active = Object.entries(counters);
        const root = document.getElementById('displayCards');

        if (!active.length) {
            root.innerHTML = '<div class="empty-display">No customers are currently being served.<br>Waiting for the next call...</div>';
            return;
        }

        root.innerHTML = active.sort((a,b)=>Number(a[0])-Number(b[0])).map(([counter, t]) => `
            <div class="display-card">
                <div class="counter">COUNTER ${counter}</div>
                <div class="number">${t.tokenId}</div>
                <div class="person">${escapeHtml(t.customerName)}</div>
                <div class="service">${escapeHtml(t.service)}</div>
            </div>`).join('');
    } catch(e) {}
}

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#039;'}[m]));
}

const script1 = document.createElement('script');
script1.src = 'https://cdn.jsdelivr.net/npm/sockjs-client@1/dist/sockjs.min.js';
script1.onload = () => {
    const script2 = document.createElement('script');
    script2.src = 'https://cdn.jsdelivr.net/npm/stompjs@2.3.3/lib/stomp.min.js';
    script2.onload = connect;
    document.head.appendChild(script2);
};
document.head.appendChild(script1);
