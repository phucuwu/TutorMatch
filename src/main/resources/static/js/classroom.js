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
                const list = thread.querySelector('.conversation').getBoundingClientRect();
                const visible = [...thread.querySelectorAll('[data-unseen-id]')].filter(message => {
                    const box = message.getBoundingClientRect();
                    const exposed = Math.min(box.bottom, list.bottom, window.innerHeight)
                        - Math.max(box.top, list.top, 0);
                    return exposed >= Math.min(24, box.height / 2);
                }).slice(0, 100);
                if (visible.length) {
                    const data = new FormData(receipt);
                    data.delete('through');
                    visible.forEach(message => data.append('ids', message.dataset.unseenId));
                    const result = await fetch(receipt.dataset.seenUrl, {method: 'POST', body: data});
                    if (result.status === 204) {
                        visible.forEach(message => delete message.dataset.unseenId);
                        receipt.hidden = !thread.querySelector('[data-unseen-id]');
                    }
                }
            }
            const response = await fetch(navigation.dataset.attentionUrl, {headers: {'Accept': 'application/json'}});
            if (!response.ok || !response.headers.get('content-type')?.includes('application/json')) return;
            const counts = await response.json();
            navigation.querySelectorAll('[data-count]').forEach(badge => {
                const count = counts[badge.dataset.count];
                badge.textContent = count;
                badge.hidden = count === 0;
            });
            const unseenInThread = thread?.querySelectorAll('[data-unseen-id]').length ?? 0;
            const hasNewMessages = counts.messages > unseenInThread;
            if (newMessages) newMessages.hidden = !hasNewMessages;
            if (thread && (hasNewMessages || thread.querySelector('[data-awaiting-read]'))) {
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
