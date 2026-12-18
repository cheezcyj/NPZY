(() => {
    const form = document.getElementById('share-form');
    if (!form) return;

    const submit = form.querySelector('button[type="submit"]');
    const originalText = submit.textContent;
    const revoke = submit.id === 'revoke-share';
    form.addEventListener('submit', event => {
        if (submit.disabled || (revoke && !window.confirm('공유를 중단할까요? 기존 링크로는 더 이상 운세를 볼 수 없어요.'))) {
            event.preventDefault();
            return;
        }
        submit.disabled = true;
        submit.textContent = revoke ? '공유 중단 중' : '링크 만드는 중';
    });
    window.addEventListener('pageshow', event => {
        if (event.persisted) {
            // A link might have been revoked after the browser cached this page.
            window.location.reload();
        } else {
            submit.disabled = false;
            submit.textContent = originalText;
        }
    });

    if (['localhost', '127.0.0.1', '[::1]'].includes(location.hostname)) {
        document.getElementById('local-share').hidden = false;
    }

    const copy = document.getElementById('copy-link');
    if (!copy) return;
    const link = location.origin + copy.dataset.path + '?token=' + encodeURIComponent(copy.dataset.token);
    const status = document.getElementById('share-status');
    const url = document.getElementById('share-url');
    const networks = document.querySelector('.share-links');
    networks.hidden = false;
    copy.hidden = false;

    networks.addEventListener('click', event => {
        const button = event.target.closest('button[data-network]');
        if (!button) return;
        const destinations = {
            facebook: 'https://www.facebook.com/sharer/sharer.php',
            naver: 'https://share.naver.com/web/shareView',
            twitter: 'https://twitter.com/intent/tweet'
        };
        const network = button.dataset.network;
        const target = new URL(destinations[network]);
        target.searchParams.set(network === 'facebook' ? 'u' : 'url', link);
        if (network === 'naver') target.searchParams.set('title', '운세 공유');
        if (network === 'twitter') target.searchParams.set('text', '운세 공유');
        window.open(target.href, '_blank', 'noopener,noreferrer');
    });

    copy.addEventListener('click', async () => {
        copy.disabled = true;
        try {
            await navigator.clipboard.writeText(link);
            url.hidden = true;
            status.textContent = '링크를 복사했어요.';
        } catch {
            url.value = link;
            url.hidden = false;
            url.focus();
            url.select();
            status.textContent = '자동 복사가 안 돼요. 위 링크를 직접 복사해 주세요.';
        } finally {
            copy.disabled = false;
            status.hidden = false;
        }
    });
})();
