(() => {
    const form = document.querySelector('form[data-next]');
    const submit = form.querySelector('button[type="submit"]');
    const submitText = submit.textContent;
    const error = form.querySelector('.form-error');
    const userId = document.getElementById('userId');
    const check = document.getElementById('check-id');
    const status = document.getElementById('id-status');
    const confirmPassword = document.getElementById('checkPassword');
    const signup = Boolean(check);
    let availableId = '';

    async function post(url, params) {
        const response = await fetch(url, {
            method: 'POST',
            body: new URLSearchParams(params),
            signal: AbortSignal.timeout(15000)
        });
        if (!response.ok) throw new Error();
        return response.json();
    }

    function showError(message, field) {
        error.textContent = message;
        error.hidden = false;
        if (field) field.focus();
    }

    function validateId() {
        const invalid = /[ㄱ-ㅎㅏ-ㅣ가-힣A-Z!@#$%^&*()]/.test(userId.value);
        userId.setCustomValidity(invalid ? '아이디에서 한글, 대문자, 특수문자를 빼 주세요.' :
            !userId.value.trim() ? '아이디를 입력해 주세요.' : '');
        return userId.reportValidity();
    }

    async function checkId() {
        if (check.disabled || !validateId()) return false;
        const id = userId.value;
        check.disabled = true;
        check.textContent = '확인 중';
        status.hidden = true;
        availableId = '';
        try {
            const count = await post(form.dataset.check, { id });
            if (id !== userId.value) return false;
            if (!Number.isInteger(count) || count < 0) throw new Error();
            if (count === 0) availableId = id;
            status.textContent = count === 0 ? '사용할 수 있는 아이디예요.' : '이미 사용 중인 아이디예요.';
        } catch {
            if (id !== userId.value) return false;
            status.textContent = '아이디 중복 여부를 확인하지 못했어요. 다시 확인해 주세요.';
        } finally {
            check.disabled = false;
            check.textContent = '중복 확인';
        }
        status.className = availableId ? '' : 'form-error';
        status.hidden = false;
        if (!availableId) userId.focus();
        return Boolean(availableId);
    }

    if (signup) {
        check.addEventListener('click', checkId);
        userId.addEventListener('input', () => {
            availableId = '';
            status.hidden = true;
            userId.setCustomValidity('');
        });
        form.addEventListener('input', () => {
            const nickname = form.elements.nickname;
            nickname.setCustomValidity(nickname.value.trim() ? '' : '닉네임을 입력해 주세요.');
            confirmPassword.setCustomValidity(confirmPassword.value === form.elements.password.value
                ? '' : '비밀번호가 일치하지 않아요.');
        });
    }

    form.addEventListener('input', () => { error.hidden = true; });
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (submit.disabled || (check && check.disabled)) return;
        error.hidden = true;
        submit.disabled = true;
        try {
            if (signup) {
                if (availableId !== userId.value && !await checkId()) return;
                if (!form.reportValidity()) return;
                check.disabled = true;
            }
            submit.textContent = signup ? '가입 중' : '로그인 중';
            const result = await post(form.action, new FormData(form));
            if (signup ? result === 1 : result.msgId === '30') {
                window.location.assign(form.dataset.next);
            } else if (signup) {
                availableId = '';
                status.hidden = true;
                showError('가입하지 못했어요. 아이디와 입력 정보를 확인해 주세요.');
            } else if (['1', '10', '2', '20'].includes(result.msgId)) {
                const passwordError = ['2', '20'].includes(result.msgId);
                showError('아이디와 비밀번호를 확인해 주세요.', passwordError ? form.elements.passwd : userId);
            } else {
                showError('로그인하지 못했어요. 잠시 후 다시 시도해 주세요.');
            }
        } catch {
            showError(signup ? '가입 여부를 확인하지 못했어요. 로그인 화면에서 가입 여부를 확인해 주세요.' :
                '로그인 결과를 확인하지 못했어요. 홈에서 로그인 상태를 확인해 주세요.');
        } finally {
            submit.disabled = false;
            submit.textContent = submitText;
            if (check) check.disabled = false;
        }
    });
})();
