(function () {
    const contactEl = document.querySelector('.contact-page');
    if (contactEl && contactEl.parentElement && contactEl.parentElement.matches('main.container')) {
        contactEl.parentElement.classList.add('contact-main-full');
    }

    const form = document.getElementById('contact-form');
    const feedback = document.getElementById('contact-feedback');
    if (!form || !feedback) {
        return;
    }

    form.addEventListener('submit', function (event) {
        event.preventDefault();

        const name = document.getElementById('contact-name').value.trim();
        const email = document.getElementById('contact-email').value.trim();
        const message = document.getElementById('contact-message').value.trim();

        feedback.className = 'contact-feedback';
        if (!name || !email || !message) {
            feedback.textContent = 'Vui lòng điền đầy đủ Họ tên, Email và Nội dung cần hỗ trợ.';
            feedback.classList.add('is-error');
            return;
        }

        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            feedback.textContent = 'Địa chỉ email chưa đúng định dạng.';
            feedback.classList.add('is-error');
            return;
        }

        feedback.textContent = 'Cảm ơn ' + name + '! Lời nhắn của bạn đã được ghi nhận. Đội ngũ AN NHIEN sẽ liên hệ lại qua email hoặc hotline trong thời gian sớm nhất.';
        feedback.classList.add('is-success');
        form.reset();
    });
})();
