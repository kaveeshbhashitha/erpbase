(function () {
    const API = '/pos/api';

    let cart = window.POS_INITIAL_CART || { items: [], subtotal: 0, taxAmount: 0, totalAmount: 0, itemCount: 0, discountAmount: 0 };

    const els = {
        cartBody: document.getElementById('cartBody'),
        cartCount: document.getElementById('cartCount'),
        cartEmpty: document.getElementById('cartEmpty'),
        cartTableWrap: document.getElementById('cartTableWrap'),
        subtotalAmt: document.getElementById('subtotalAmt'),
        taxAmt: document.getElementById('taxAmt'),
        totalAmt: document.getElementById('totalAmt'),
        btnCheckout: document.getElementById('btnCheckout'),
        customerSelect: document.getElementById('customerSelect'),
        discountInput: document.getElementById('discountInput'),
        btnApplyDiscount: document.getElementById('btnApplyDiscount'),
        btnClearCart: document.getElementById('btnClearCart'),
        paymentMethod: document.getElementById('paymentMethod')
    };

    function fmt(n) {
        return Number(n || 0).toFixed(2);
    }

    function showError(msg) {
        alert(msg);
    }

    async function api(url, options = {}) {
        const res = await fetch(url, {
            credentials: 'include',
            headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
            ...options
        });
        if (res.status === 401) {
            window.location.href = '/login';
            return;
        }
        const data = await res.json().catch(() => ({}));
        if (!res.ok) {
            throw new Error(data.error || 'Request failed');
        }
        return data;
    }

    function renderCart() {
        const empty = !cart.items || cart.items.length === 0;
        els.cartEmpty.classList.toggle('d-none', !empty);
        els.cartTableWrap.classList.toggle('d-none', empty);
        els.btnCheckout.disabled = empty;

        els.cartCount.textContent = cart.itemCount || 0;
        els.subtotalAmt.textContent = fmt(cart.subtotal);
        els.taxAmt.textContent = fmt(cart.taxAmount);
        els.totalAmt.textContent = fmt(cart.totalAmount);

        els.cartBody.innerHTML = '';
        (cart.items || []).forEach(item => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>
                    <div class="fw-semibold">${escapeHtml(item.name)}</div>
                    <small class="text-muted">${escapeHtml(item.sku || '')}</small>
                </td>
                <td class="text-center">
                    <div class="btn-group btn-group-sm">
                        <button type="button" class="btn btn-outline-secondary btn-qty" data-id="${item.productId}" data-delta="-1">−</button>
                        <span class="px-2 align-self-center">${item.quantity}</span>
                        <button type="button" class="btn btn-outline-secondary btn-qty" data-id="${item.productId}" data-delta="1">+</button>
                    </div>
                </td>
                <td class="text-end">${fmt(item.lineTotal)}</td>
                <td><button type="button" class="btn btn-sm btn-link text-danger btn-remove" data-id="${item.productId}">×</button></td>
            `;
            els.cartBody.appendChild(tr);
        });

        bindCartEvents();
    }

    function escapeHtml(s) {
        const d = document.createElement('div');
        d.textContent = s || '';
        return d.innerHTML;
    }

    function bindCartEvents() {
        document.querySelectorAll('.btn-qty').forEach(btn => {
            btn.onclick = async () => {
                const id = btn.dataset.id;
                const delta = parseInt(btn.dataset.delta, 10);
                const item = cart.items.find(i => String(i.productId) === String(id));
                if (!item) return;
                try {
                    cart = await api(`${API}/cart/items/${id}?quantity=${item.quantity + delta}`, { method: 'PUT' });
                    renderCart();
                } catch (e) { showError(e.message); }
            };
        });
        document.querySelectorAll('.btn-remove').forEach(btn => {
            btn.onclick = async () => {
                try {
                    cart = await api(`${API}/cart/items/${btn.dataset.id}`, { method: 'DELETE' });
                    renderCart();
                } catch (e) { showError(e.message); }
            };
        });
    }

    document.querySelectorAll('.product-tile').forEach(tile => {
        tile.addEventListener('click', async () => {
            const id = tile.dataset.id;
            try {
                cart = await api(`${API}/cart/add?productId=${id}&quantity=1`, { method: 'POST' });
                renderCart();
            } catch (e) { showError(e.message); }
        });
    });

    els.btnClearCart?.addEventListener('click', async () => {
        if (!confirm('Clear cart?')) return;
        try {
            cart = await api(`${API}/cart/clear`, { method: 'POST' });
            renderCart();
        } catch (e) { showError(e.message); }
    });

    els.customerSelect?.addEventListener('change', async () => {
        const customerId = els.customerSelect.value || '';
        const url = customerId ? `${API}/cart/customer?customerId=${customerId}` : `${API}/cart/customer`;
        try {
            cart = await api(url, { method: 'POST' });
        } catch (e) { showError(e.message); }
    });

    els.btnApplyDiscount?.addEventListener('click', async () => {
        const amount = els.discountInput.value || '0';
        try {
            cart = await api(`${API}/cart/discount?amount=${amount}`, { method: 'POST' });
            renderCart();
        } catch (e) { showError(e.message); }
    });

    document.getElementById('checkoutForm')?.addEventListener('submit', function (e) {
        if (!cart.items || cart.items.length === 0) {
            e.preventDefault();
            showError('Cart is empty');
        }
    });

    renderCart();
})();
