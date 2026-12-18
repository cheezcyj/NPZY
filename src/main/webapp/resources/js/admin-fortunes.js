(() => {
    const editor = document.getElementById('fortune-editor');
    const field = document.getElementById('fortune-luck');
    if (!editor || !field) return;

    if (window.TextEncoder) {
        const limit = Number(field.dataset.maxBytes);
        const encoder = new TextEncoder();
        const hint = document.getElementById('fortune-byte-hint');
        function measure() {
            // Match the service's line endings and Java String.trim().
            const content = field.value.replace(/^[\x00-\x20]+|[\x00-\x20]+$/g, '');
            const bytes = encoder.encode(content).length;
            const over = bytes > limit;
            hint.textContent = bytes.toLocaleString('ko-KR') + ' / ' + limit.toLocaleString('ko-KR')
                + '바이트' + (over ? ' · 용량 초과' : '');
            field.setCustomValidity(over ? '문구를 4,000바이트 이내로 줄여 주세요.' : '');
        }
        field.addEventListener('input', measure);
        measure();
    }

    const submit = editor.querySelector('button[type="submit"]');
    if (!submit) return;
    const label = submit.textContent;
    editor.addEventListener('submit', event => {
        if (submit.disabled) {
            event.preventDefault();
            return;
        }
        submit.disabled = true;
        submit.textContent = '저장 중';
    });
    window.addEventListener('pageshow', () => {
        submit.disabled = false;
        submit.textContent = label;
    });
})();
