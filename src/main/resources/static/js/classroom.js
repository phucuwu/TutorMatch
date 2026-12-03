const navigation = document.querySelector('[data-attention-url]');
if (navigation) {
    let thread = document.querySelector('[data-thread]');
    const newMessages = document.querySelector('[data-new-messages]');
    const conversation = document.querySelector('.conversation');
    if (conversation) conversation.scrollTop = conversation.scrollHeight;
    let checking = false;

    async function refreshAttention() {
        if (checking || document.hidden) return;
        checking = true;
        try {
            const receipt = thread?.querySelector('[data-mark-read]');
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
            if (thread && (counts.messages || thread.querySelector('[data-awaiting-read]'))) {
                const current = thread.querySelector('.conversation');
                const atEnd = current.scrollHeight - current.scrollTop - current.clientHeight < 12;
                if (!atEnd || thread.contains(document.activeElement)) return;
                const response = await fetch(thread.dataset.threadUrl);
                if (!response.ok || response.redirected || document.hidden) return;
                const html = new DOMParser().parseFromString(await response.text(), 'text/html');
                const fresh = html.querySelector('[data-thread]');
                if (!fresh || thread.contains(document.activeElement)) return;
                thread.replaceWith(fresh);
                thread = fresh;
                const list = thread.querySelector('.conversation');
                list.scrollTop = list.scrollHeight;
                if (newMessages) newMessages.hidden = true;
            }
        } catch {
            // Links, initial counts and the read button remain available offline.
        } finally {
            checking = false;
        }
    }
    refreshAttention();
    document.addEventListener('visibilitychange', refreshAttention);
    window.addEventListener('focus', refreshAttention);
    window.setInterval(refreshAttention, thread ? 3000 : 10000);
}
