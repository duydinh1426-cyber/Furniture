(function () {
    const aboutEl = document.querySelector('.about-page');
    if (aboutEl && aboutEl.parentElement && aboutEl.parentElement.matches('main.container')) {
        aboutEl.parentElement.classList.add('about-main-full');
    }
})();
