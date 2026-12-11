let stompClient = null;
let selectedCounter = 1;

const tabs = document.querySelectorAll('.counter-tab');
tabs.forEach(tab => tab.addEventListener('click', () => {
    tabs.forEach(t => t.classList.remove('active'));
    tab.classList.add('active');
    selectedCounter = Number(tab.dataset.counter);
    document.getElementById('counterTitle').textContent = `Counter ${selectedCounter}`;
    refresh();
}));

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
    document.getElementById('connectionText').textContent = ok ? 'Live connection' : 'Reconnecting...';
    document.querySelector('.connection').classList.toggle('connected', ok);
}

async function refresh() {
    try {
        const [counterRes, queueRes] = await Promise.all([fetch('/api/counters'), fetch('/api/queue')]);
        const counters = await counterRes.json();
        const queue = await queueRes.json();
        const token = counters[selectedCounter];
        renderCurrent(token);
        renderQueue(queue);
    } catch(e) {}
}

function renderCurrent(token) {
    const current = document.getElementById('currentToken');
    const customer = document.getElementById('currentCustomer');
    const service = document.getElementById('currentService');
    const complete = document.getElementById('completeBtn');

    if (!token) {
        current.textContent = '—';
        customer.textContent = 'No active customer';
        service.textContent = 'Waiting for the next token';
        complete.disabled = true;
        return;
    }
    current.textContent = token.tokenId;
    customer.textContent = token.customerName;
    service.textContent = token.service;
    complete.disabled = false;
}

function renderQueue(queue) {
    document.getElementById('queueCount').textContent = queue.length;
    const list = document.getElementById('queueList');
    if (!queue.length) {
        list.innerHTML = '<div class="empty-display" style="padding:35px">No customers waiting</div>';
        return;
    }
    list.innerHTML = queue.map(t => `
        <div class="queue-item">
            <div><div class="queue-number">#${t.tokenId}</div><div class="queue-name">${escapeHtml(t.customerName)}</div></div>
            <div class="queue-service">${escapeHtml(t.service)}</div>
        </div>`).join('');
}

async function action(url) {
    const error = document.getElementById('counterError');
    error.classList.add('hidden');
    try {
        const res = await fetch(url, {method:'POST'});
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || 'Operation failed.');
        refresh();
    } catch(e) {
        error.textContent = e.message;
        error.classList.remove('hidden');
    }
}

document.getElementById('nextBtn').addEventListener('click', () => action(`/api/counters/${selectedCounter}/next`));
document.getElementById('completeBtn').addEventListener('click', () => action(`/api/counters/${selectedCounter}/complete`));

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
