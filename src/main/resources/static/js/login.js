(function () {
    const form = document.getElementById('loginForm');
    const errorEl = document.getElementById('loginError');
    const btn = document.getElementById('btnLogin');
    const btnText = document.getElementById('btnLoginText');
    const btnSpinner = document.getElementById('btnLoginSpinner');

    function showError(message) {
        errorEl.textContent = message;
        errorEl.classList.remove('d-none');
    }

    function setLoading(loading) {
        btn.disabled = loading;
        btnText.classList.toggle('d-none', loading);
        btnSpinner.classList.toggle('d-none', !loading);
    }

    form.addEventListener('submit', async function (e) {
        e.preventDefault();
        errorEl.classList.add('d-none');
        setLoading(true);

        const username = document.getElementById('username').value.trim();
        const password = document.getElementById('password').value;

        try {
            const res = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                credentials: 'include',
                body: JSON.stringify({ username, password })
            });
            const data = await res.json().catch(() => ({}));
            if (!res.ok) {
                showError(data.error || 'Sign in failed');
                return;
            }
            window.location.href = data.redirectUrl || '/';
        } catch (err) {
            showError('Unable to connect. Please try again.');
        } finally {
            setLoading(false);
        }
    });
})();
