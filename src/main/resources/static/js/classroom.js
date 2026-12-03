const navigation = document.querySelector('[data-attention-url]');
if (navigation) {
    const receipt = document.querySelector('[data-mark-read]');
    const newMessages = document.querySelector('[data-new-messages]');
    const conversation = document.querySelector('.conversation');
    if (conversation) conversation.scrollTop = conversation.scrollHeight;
    let checking = false;

    async function refreshAttention() {
        if (checking || document.hidden) return;
        checking = true;
        try {
            if (receipt && !receipt.hidden) {
                const result = await fetch(receipt.action, {method: 'POST', body: new FormData(receipt),
                    headers: {'Accept': 'application/json'}});
                if (result.status === 204) receipt.hidden = true;
            }
            const response = await fetch(navigation.dataset.attentionUrl, {headers: {'Accept': 'application/json'}});
            if (!response.ok || !response.headers.get('content-type')?.includes('application/json')) return;
            const counts = await response.json();
            navigation.querySelectorAll('[data-count]').forEach(badge => {
                const count = counts[badge.dataset.count];
                badge.textContent = count;
                badge.hidden = count === 0;
            });
            if (newMessages) newMessages.hidden = counts.messages === 0;
        } catch {
            // Links, initial counts and the read button remain available offline.
        } finally {
            checking = false;
        }
    }
    refreshAttention();
    document.addEventListener('visibilitychange', refreshAttention);
    window.addEventListener('focus', refreshAttention);
    window.setInterval(refreshAttention, 10000);
}
