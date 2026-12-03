(function () {
    const heroEl = document.querySelector('.login-hero');
    if (heroEl && heroEl.parentElement && heroEl.parentElement.matches('main.container')) {
        heroEl.parentElement.classList.add('login-main-full');
    }

    const form = document.getElementById('register-form');
    if (!form) {
        return;
    }

    const fullNameInput = document.getElementById('fullName');
    const emailInput = document.getElementById('email');
    const passwordInput = document.getElementById('password');
    const confirmPasswordInput = document.getElementById('confirmPassword');
    const capsBadge = document.getElementById('caps-badge');
    const submitBtn = document.getElementById('submit-btn');
    const helperNotice = document.getElementById('helper-notice');
    const socialBtns = document.querySelectorAll('.social-btn');

    function showNotice(message) {
        helperNotice.textContent = message;
        helperNotice.classList.remove('hidden');
    }

    socialBtns.forEach(function (btn) {
        btn.addEventListener('click', function () {
            const provider = btn.getAttribute('data-provider');
            showNotice('Đăng ký nhanh qua ' + provider + ' hiện chưa được cấu hình. Vui lòng tạo tài khoản bằng Email.');
        });
    });

    // Support eye toggle for both password and confirmPassword
    document.querySelectorAll('.login-eye-btn[data-target]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const targetInput = document.getElementById(btn.getAttribute('data-target'));
            if (!targetInput) {
                return;
            }
            const eyeIcon = btn.querySelector('.icon-eye');
            const eyeOffIcon = btn.querySelector('.icon-eye-off');
            const isHidden = targetInput.type === 'password';
            targetInput.type = isHidden ? 'text' : 'password';
            btn.setAttribute('aria-pressed', String(isHidden));
            btn.setAttribute('aria-label', isHidden ? 'Ẩn mật khẩu' : 'Hiện mật khẩu');
            if (eyeIcon) {
                eyeIcon.style.display = isHidden ? 'none' : 'block';
            }
            if (eyeOffIcon) {
                eyeOffIcon.style.display = isHidden ? 'block' : 'none';
            }
            targetInput.focus();
        });
    });

    function updateCaps(event) {
        if (capsBadge && typeof event.getModifierState === 'function') {
            capsBadge.classList.toggle('is-visible', event.getModifierState('CapsLock'));
        }
    }

    [passwordInput, confirmPasswordInput].forEach(function (input) {
        input.addEventListener('keydown', updateCaps);
        input.addEventListener('keyup', updateCaps);
        input.addEventListener('blur', function () {
            if (capsBadge) {
                capsBadge.classList.remove('is-visible');
            }
        });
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

    [fullNameInput, emailInput, passwordInput, confirmPasswordInput].forEach(function (input) {
        input.addEventListener('input', function () {
            if (input.closest('.login-field').classList.contains('has-error')) {
                setFieldError(input, '');
            }
        });
    });

    form.addEventListener('submit', function (event) {
        const fullNameVal = fullNameInput.value.trim();
        const emailVal = emailInput.value.trim();
        const passwordVal = passwordInput.value;
        const confirmVal = confirmPasswordInput.value;
        let hasError = false;

        if (!fullNameVal) {
            setFieldError(fullNameInput, 'Vui lòng nhập họ tên.');
            hasError = true;
        } else if (fullNameVal.length > 100) {
            setFieldError(fullNameInput, 'Họ tên không được vượt quá 100 ký tự.');
            hasError = true;
        } else {
            setFieldError(fullNameInput, '');
        }

        if (!emailVal) {
            setFieldError(emailInput, 'Vui lòng nhập email.');
            hasError = true;
        } else if (emailVal.length > 150) {
            setFieldError(emailInput, 'Email không được vượt quá 150 ký tự.');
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
        } else if (passwordVal.length < 6) {
            setFieldError(passwordInput, 'Mật khẩu phải có ít nhất 6 ký tự.');
            hasError = true;
        } else {
            setFieldError(passwordInput, '');
        }

        if (!confirmVal.trim()) {
            setFieldError(confirmPasswordInput, 'Vui lòng xác nhận mật khẩu.');
            hasError = true;
        } else if (passwordVal !== confirmVal) {
            setFieldError(confirmPasswordInput, 'Mật khẩu xác nhận không khớp.');
            hasError = true;
        } else {
            setFieldError(confirmPasswordInput, '');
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
        submitBtn.textContent = 'ĐANG TẠO TÀI KHOẢN...';
    });

    window.addEventListener('pageshow', function (event) {
        if (event.persisted) {
            submitBtn.classList.remove('is-loading');
            submitBtn.textContent = 'ĐĂNG KÝ';
        }
    });
})();
