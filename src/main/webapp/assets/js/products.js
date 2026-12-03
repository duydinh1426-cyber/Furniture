(function () {
    const pageEl = document.querySelector('.catalog-page, .product-detail-page');
    if (pageEl && pageEl.parentElement && pageEl.parentElement.matches('main.container')) {
        pageEl.parentElement.classList.add('products-main-full');
    }

    // Graceful fallback when a product image URL fails to load
    document.querySelectorAll('img[data-fallback-img]').forEach(function (img) {
        function replaceWithPlaceholder() {
            const parent = img.parentElement;
            if (!parent || parent.querySelector('.shop-thumb-fallback')) {
                return;
            }
            img.style.display = 'none';
            const box = document.createElement('div');
            box.className = 'shop-thumb-fallback';
            box.setAttribute('aria-hidden', 'true');
            box.innerHTML =
                '<svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round">' +
                '<path d="M4 11V7a3 3 0 0 1 3-3h10a3 3 0 0 1 3 3v4"/>' +
                '<path d="M2 11a2 2 0 0 1 2 2v3h16v-3a2 2 0 1 1 4 0v5H2v-5a2 2 0 0 1 2-2Z"/>' +
                '<path d="M4 18v2"/><path d="M20 18v2"/>' +
                '</svg>' +
                '<span>Nội thất An Nhiên</span>';
            parent.appendChild(box);
        }

        img.addEventListener('error', replaceWithPlaceholder);
        if (img.complete && img.naturalWidth === 0) {
            replaceWithPlaceholder();
        }
    });

    // Quick price preset buttons in sidebar filter
    const minInput = document.getElementById('minPrice');
    const maxInput = document.getElementById('maxPrice');
    const filterForm = document.getElementById('catalog-filter-form');
    if (minInput && maxInput && filterForm) {
        document.querySelectorAll('.price-preset-btn').forEach(function (btn) {
            btn.addEventListener('click', function () {
                minInput.value = btn.getAttribute('data-min') || '';
                maxInput.value = btn.getAttribute('data-max') || '';
                filterForm.submit();
            });
        });
    }

    // Quantity stepper on product detail page
    const qtyInput = document.getElementById('quantity');
    if (qtyInput) {
        const minVal = parseInt(qtyInput.getAttribute('min') || '1', 10);
        const maxVal = parseInt(qtyInput.getAttribute('max') || '9999', 10);

        document.querySelectorAll('.qty-step-btn').forEach(function (btn) {
            btn.addEventListener('click', function () {
                const delta = parseInt(btn.getAttribute('data-step') || '0', 10);
                const current = parseInt(qtyInput.value || '1', 10);
                const next = Math.min(maxVal, Math.max(minVal, (isNaN(current) ? 1 : current) + delta));
                qtyInput.value = String(next);
            });
        });
    }
})();
