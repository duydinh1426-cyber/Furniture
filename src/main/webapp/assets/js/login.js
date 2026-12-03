(function () {
    const heroEl = document.querySelector('.login-hero');
    if (heroEl && heroEl.parentElement && heroEl.parentElement.matches('main.container')) {
        heroEl.parentElement.classList.add('login-main-full');
    }

    const form = document.getElementById('login-form');
    if (!form) {
        return;
    }

    const emailInput = document.getElementById('email');
    const passwordInput = document.getElementById('password');
    const toggleBtn = document.getElementById('toggle-password');
    const eyeIcon = toggleBtn.querySelector('.icon-eye');
    const eyeOffIcon = toggleBtn.querySelector('.icon-eye-off');
    const capsBadge = document.getElementById('caps-badge');
    const submitBtn = document.getElementById('submit-btn');
    const helperNotice = document.getElementById('helper-notice');
    const forgotBtn = document.getElementById('forgot-btn');
    const socialBtns = document.querySelectorAll('.social-btn');

    function showNotice(message) {
        helperNotice.textContent = message;
        helperNotice.classList.remove('hidden');
    }

    if (forgotBtn) {
        forgotBtn.addEventListener('click', function () {
            showNotice('Tính năng khôi phục mật khẩu hiện chưa được kích hoạt. Vui lòng liên hệ quản trị viên để được hỗ trợ đặt lại mật khẩu.');
        });
    }

    socialBtns.forEach(function (btn) {
        btn.addEventListener('click', function () {
            const provider = btn.getAttribute('data-provider');
            showNotice('Đăng nhập qua ' + provider + ' hiện chưa được cấu hình. Vui lòng đăng nhập bằng Email và Mật khẩu.');
        });
    });

    toggleBtn.addEventListener('click', function () {
        const isHidden = passwordInput.type === 'password';
        passwordInput.type = isHidden ? 'text' : 'password';
        toggleBtn.setAttribute('aria-pressed', String(isHidden));
        toggleBtn.setAttribute('aria-label', isHidden ? 'Ẩn mật khẩu' : 'Hiện mật khẩu');
        eyeIcon.style.display = isHidden ? 'none' : 'block';
        eyeOffIcon.style.display = isHidden ? 'block' : 'none';
        passwordInput.focus();
    });

    function updateCaps(event) {
        if (typeof event.getModifierState === 'function') {
            capsBadge.classList.toggle('is-visible', event.getModifierState('CapsLock'));
        }
    }
    passwordInput.addEventListener('keydown', updateCaps);
    passwordInput.addEventListener('keyup', updateCaps);
    passwordInput.addEventListener('blur', function () {
        capsBadge.classList.remove('is-visible');
    });

    function setFieldError(input, message) {
        const field = input.closest('.login-field');
        const errorEl = field.querySelector('.login-field-error');
        if (message) {
            field.classList.add('has-error');
            input.setAttribute('aria-invalid', 'true');
            errorEl.textContent = message;
        } else {
            field.classList.remove('has-error');
            input.setAttribute('aria-invalid', 'false');
            errorEl.textContent = '';
        }
    }

    emailInput.addEventListener('input', function () {
        if (emailInput.closest('.login-field').classList.contains('has-error')) {
            setFieldError(emailInput, '');
        }
    });

    passwordInput.addEventListener('input', function () {
        if (passwordInput.closest('.login-field').classList.contains('has-error')) {
            setFieldError(passwordInput, '');
        }
    });

    form.addEventListener('submit', function (event) {
        const emailVal = emailInput.value.trim();
        const passwordVal = passwordInput.value;
        let hasError = false;

        if (!emailVal) {
            setFieldError(emailInput, 'Vui lòng nhập email.');
            hasError = true;
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(emailVal)) {
            setFieldError(emailInput, 'Email không đúng định dạng.');
            hasError = true;
        } else {
            setFieldError(emailInput, '');
        }

        if (!passwordVal.trim()) {
            setFieldError(passwordInput, 'Vui lòng nhập mật khẩu.');
            hasError = true;
        } else {
            setFieldError(passwordInput, '');
        }

        if (hasError) {
            event.preventDefault();
            const firstInvalid = form.querySelector('.has-error input');
            if (firstInvalid) {
                firstInvalid.focus();
            }
            return;
        }

        submitBtn.classList.add('is-loading');
        submitBtn.textContent = 'ĐANG ĐĂNG NHẬP...';
    });

    window.addEventListener('pageshow', function (event) {
        if (event.persisted) {
            submitBtn.classList.remove('is-loading');
            submitBtn.textContent = 'ĐĂNG NHẬP';
        }
    });
})();
