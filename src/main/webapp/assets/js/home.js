(function () {
    const homeEl = document.querySelector('.home-page');
    if (homeEl && homeEl.parentElement && homeEl.parentElement.matches('main.container')) {
        homeEl.parentElement.classList.add('home-main-full');
    }

    const header = document.querySelector('.site-header--transparent');
    if (header) {
        function updateHeaderOnScroll() {
            header.classList.toggle('is-scrolled', window.scrollY > 8);
        }

        updateHeaderOnScroll();
        window.addEventListener('scroll', updateHeaderOnScroll, { passive: true });
    }

    const tabs = document.querySelectorAll('.bestseller-tab');
    const panels = document.querySelectorAll('.bestseller-panel');
    const moreLink = document.getElementById('bestseller-more-link');

    tabs.forEach(function (tab) {
        tab.addEventListener('click', function () {
            const targetKey = tab.getAttribute('data-tab');
            const targetPanelId = 'bs-panel-' + targetKey;

            tabs.forEach(function (item) {
                const isSelected = item === tab;
                item.classList.toggle('is-active', isSelected);
                item.setAttribute('aria-selected', String(isSelected));
            });

            panels.forEach(function (panel) {
                const isMatch = panel.id === targetPanelId;
                panel.classList.toggle('is-active', isMatch);
                panel.hidden = !isMatch;
            });

            if (moreLink) {
                const nextUrl = tab.getAttribute('data-more-url');
                if (nextUrl) {
                    moreLink.setAttribute('href', nextUrl);
                }
            }
        });
    });

    // Editorial Articles Reader Modal
    const ARTICLES = [
        {
            title: 'Những điều cần biết khi mua thảm trải sàn',
            paragraphs: [
                'Để phòng khách cân đối, chiều rộng thảm nên lớn hơn chiều dài sofa ít nhất 20–30 cm ở mỗi bên hoặc đặt vừa hai chân trước của bộ ghế.',
                'Với khí hậu nóng ẩm, bạn nên ưu tiên thảm sợi len dệt, cotton pha hoặc sợi tổng hợp mật độ cao giúp thoáng khí, ít bám bụi và dễ vệ sinh định kỳ.'
            ]
        },
        {
            title: 'Tips chọn sofa phòng khách Bạn đã biết?',
            paragraphs: [
                'Trước khi chọn sofa, hãy đo kỹ chiều dài mảng tường và chừa lối đi tối thiểu 75 cm để không gian sinh hoạt luôn thông thoáng.',
                'Khung gỗ tự nhiên đã qua xử lý kết hợp đệm mút đàn hồi cao và vải bọc nỉ dệt hoặc boucle màu kem, be hay nâu ấm sẽ giúp phòng khách bền đẹp nhiều năm.'
            ]
        },
        {
            title: '6 cách vệ sinh thảm trải sàn tại nhà cực đơn giản',
            paragraphs: [
                '1. Hút bụi đều đặn 2 lần mỗi tuần theo hai chiều sợi thảm. 2. Xử lý ngay vết đổ bằng khăn giấy thấm nhẹ, tránh chà xát mạnh.',
                '3. Rắc baking soda khử mùi tự nhiên 30 phút rồi hút sạch. 4. Dùng dung dịch giấm trắng pha loãng cho vết bẩn nhẹ và phơi thảm ở nơi thoáng gió, tránh nắng gắt trực tiếp.'
            ]
        },
        {
            title: 'Tips chọn thảm lót sàn phòng khách theo màu sofa cực đơn giản',
            paragraphs: [
                'Nguyên tắc an toàn và sang trọng nhất là chọn thảm sáng hơn hoặc đậm hơn sofa 1–2 tông màu (ví dụ sofa nâu ấm đi cùng thảm kem/be nhạt).',
                'Nếu sofa mang sắc trung tính tối giản, bạn có thể chọn thảm dệt nổi họa tiết hình học nhẹ để tạo chiều sâu thị giác mà vẫn giữ vẻ thanh lịch.'
            ]
        }
    ];

    const modal = document.getElementById('article-modal');
    const modalTitle = document.getElementById('article-modal-title');
    const modalBody = document.getElementById('article-modal-body');

    function closeModal() {
        if (modal) {
            modal.hidden = true;
        }
    }

    if (modal && modalTitle && modalBody) {
        document.querySelectorAll('.article-card[data-article-idx]').forEach(function (card) {
            card.addEventListener('click', function () {
                const idx = parseInt(card.getAttribute('data-article-idx') || '0', 10);
                const article = ARTICLES[idx];
                if (!article) {
                    return;
                }
                modalTitle.textContent = article.title;
                modalBody.innerHTML = article.paragraphs
                    .map(function (p) { return '<p>' + p + '</p>'; })
                    .join('');
                modal.hidden = false;
            });
        });

        modal.querySelectorAll('[data-close-article]').forEach(function (el) {
            el.addEventListener('click', closeModal);
        });

        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape' && !modal.hidden) {
                closeModal();
            }
        });
    }
})();
