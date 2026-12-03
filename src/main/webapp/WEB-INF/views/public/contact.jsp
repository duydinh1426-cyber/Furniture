<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Liên Hệ — AN NHIEN"/>
    <jsp:param name="pageCss" value="/assets/css/pages/contact.css"/>
</jsp:include>

<div class="contact-page">
    <section class="contact-header" aria-labelledby="contact-heading">
        <div class="container">
            <span class="contact-eyebrow">Kết nối cùng AN NHIEN</span>
            <h1 id="contact-heading">Chúng tôi luôn sẵn sàng lắng nghe bạn</h1>
            <p>Cần tư vấn chọn sofa, phối đồ phòng ngủ hay hỗ trợ đơn hàng? Gửi lời nhắn cho đội ngũ An Nhiên hoặc ghé thăm showroom gần nhất.</p>
        </div>
    </section>

    <section class="contact-body">
        <div class="container">
            <div class="contact-grid">
                <!-- Left Column: Contact Info & Showroom -->
                <div class="contact-info-stack">
                    <div class="contact-info-card">
                        <span class="contact-info-icon" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/>
                                <circle cx="12" cy="10" r="3"/>
                            </svg>
                        </span>
                        <div>
                            <h2>Showroom chính</h2>
                            <p>128 Nguyễn Thị Minh Khai, Phường 6, Quận 3, TP. Hồ Chí Minh</p>
                        </div>
                    </div>

                    <div class="contact-info-card">
                        <span class="contact-info-icon" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.127.96.361 1.903.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.907.339 1.85.573 2.81.7A2 2 0 0 1 22 16.92z"/>
                            </svg>
                        </span>
                        <div>
                            <h2>Hotline tư vấn</h2>
                            <p><a href="tel:19006868">1900 6868</a> • Hỗ trợ 08:30 – 21:00 hằng ngày</p>
                        </div>
                    </div>

                    <div class="contact-info-card">
                        <span class="contact-info-icon" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="2" y="4" width="20" height="16" rx="2"/>
                                <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"/>
                            </svg>
                        </span>
                        <div>
                            <h2>Email hỗ trợ</h2>
                            <p><a href="mailto:hello@annhien.vn">hello@annhien.vn</a> • Phản hồi trong vòng 24h</p>
                        </div>
                    </div>

                    <div class="showroom-map-card">
                        <div class="showroom-map-inner">
                            <span class="showroom-map-badge">Giờ mở cửa: 08:30 – 21:00</span>
                            <h3>Trải nghiệm trực tiếp tại Showroom Quận 3</h3>
                            <p>Đỗ xe ô tô miễn phí, có chuyên viên đo đạc mặt bằng và phối màu vật liệu mẫu trực tiếp.</p>
                            <a class="showroom-map-link"
                               href="https://maps.google.com/?q=128+Nguyen+Thi+Minh+Khai+Quan+3+TP+HCM"
                               target="_blank"
                               rel="noopener noreferrer">
                                Xem chỉ đường trên Google Maps
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                    <path d="M5 12h14"/>
                                    <path d="m12 5 7 7-7 7"/>
                                </svg>
                            </a>
                        </div>
                    </div>
                </div>

                <!-- Right Column: UI Contact Form -->
                <div class="contact-form-card">
                    <h2>Gửi lời nhắn cho chúng tôi</h2>
                    <p class="contact-form-sub">Điền thông tin bên dưới để đặt lịch tư vấn hoặc gửi câu hỏi về sản phẩm.</p>

                    <div id="contact-feedback" class="contact-feedback" role="status" aria-live="polite"></div>

                    <form id="contact-form" novalidate>
                        <div class="contact-row">
                            <div class="field">
                                <label for="contact-name">Họ và tên</label>
                                <input id="contact-name" type="text" placeholder="Nguyễn Văn A" required>
                            </div>
                            <div class="field">
                                <label for="contact-phone">Số điện thoại</label>
                                <input id="contact-phone" type="tel" placeholder="0901 234 567">
                            </div>
                        </div>

                        <div class="contact-row">
                            <div class="field">
                                <label for="contact-email">Email</label>
                                <input id="contact-email" type="email" placeholder="ten@example.com" required>
                            </div>
                            <div class="field">
                                <label for="contact-topic">Chủ đề</label>
                                <select id="contact-topic">
                                    <option value="Tư vấn sản phẩm">Tư vấn sản phẩm</option>
                                    <option value="Thiết kế không gian">Thiết kế không gian phòng</option>
                                    <option value="Hỗ trợ đơn hàng">Hỗ trợ đơn hàng</option>
                                    <option value="Bảo hành & Đổi trả">Bảo hành &amp; Đổi trả</option>
                                </select>
                            </div>
                        </div>

                        <div class="field">
                            <label for="contact-message">Nội dung lời nhắn</label>
                            <textarea id="contact-message" placeholder="Chia sẻ nhu cầu về kích thước, chất liệu hoặc sản phẩm bạn quan tâm..." required></textarea>
                        </div>

                        <button class="contact-submit-btn" type="submit">Gửi lời nhắn</button>
                    </form>
                </div>
            </div>
        </div>
    </section>
</div>

<script src="<c:url value='/assets/js/contact.js'/>?v=20261203j"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
