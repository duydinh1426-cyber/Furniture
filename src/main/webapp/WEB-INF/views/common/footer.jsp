<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
</main>
<section class="footer-service-strip" aria-label="Cam kết dịch vụ">
    <div class="footer-container">
        <div class="footer-highlights">
            <div class="footer-highlight-item">
                <span class="footer-highlight-icon" aria-hidden="true">
                    <svg width="26" height="26" viewBox="0 0 24 24" fill="currentColor">
                        <path d="M2 7h11v9H2V7zm12 2h3.6l3.4 3.6V16h-7V9zM5.5 17a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm12 0a2 2 0 1 0 0 4 2 2 0 0 0 0-4zM0 9.5h2v1.5H0V9.5zm0 3h2V14H0v-1.5z"/>
                    </svg>
                </span>
                <strong>GIAO HÀNG HỎA TỐC</strong>
                <span>Nhận hàng trong vòng 2h tại TP.HCM</span>
            </div>
            <div class="footer-highlight-item">
                <span class="footer-highlight-icon" aria-hidden="true">
                    <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M3 12a9 9 0 0 1 15.36-6.36L21 8"/>
                        <path d="M21 3v5h-5"/>
                        <path d="M21 12a9 9 0 0 1-15.36 6.36L3 16"/>
                        <path d="M3 21v-5h5"/>
                    </svg>
                </span>
                <strong>7 NGÀY ĐỔI TRẢ</strong>
                <span>Đổi trả dễ dàng, không cần lý do</span>
            </div>
            <div class="footer-highlight-item">
                <span class="footer-highlight-icon" aria-hidden="true">
                    <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                        <path d="M12 2v20c0 0 8-4 8-10V5l-8-3z" fill="currentColor"/>
                    </svg>
                </span>
                <strong>THANH TOÁN AN TOÀN</strong>
                <span>Bảo mật thông tin 100%</span>
            </div>
            <div class="footer-highlight-item">
                <span class="footer-highlight-icon" aria-hidden="true">
                    <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M3 18v-6a9 9 0 0 1 18 0v6"/>
                        <path d="M21 19a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3zM3 19a2 2 0 0 0 2 2h1a2 2 0 0 0 2-2v-3a2 2 0 0 0-2-2H3z"/>
                    </svg>
                </span>
                <strong>HỖ TRỢ 24/7</strong>
                <span>Luôn lắng nghe và giải đáp mọi lúc</span>
            </div>
        </div>
    </div>
</section>
<footer id="lien-he" class="site-footer">
    <div class="footer-container">
        <div class="footer-main">
            <div>
                <a class="footer-brand" href="<c:url value='/home'/>">AN NHIEN</a>
                <p class="footer-desc">
                    Không gian đẹp bắt đầu từ những lựa chọn bền vững. An Nhiên mang đến thiết kế nội thất tinh giản, ấm áp và tiện nghi cho tổ ấm hiện đại.
                </p>
                <span class="footer-hours">
                    <span class="footer-hours-dot" aria-hidden="true"></span>
                    Mở cửa: 08:30 – 21:00 hằng ngày
                </span>
            </div>

            <div class="footer-col">
                <h3>Danh mục</h3>
                <ul class="footer-links">
                    <li><a href="<c:url value='/products'/>">Tất cả sản phẩm</a></li>
                    <c:forEach items="${requestScope.categories}" var="category" end="5">
                        <c:url var="footerCategoryUrl" value="/products">
                            <c:param name="categoryId" value="${category.categoryId}"/>
                        </c:url>
                        <li><a href="${footerCategoryUrl}"><c:out value="${category.categoryName}"/></a></li>
                    </c:forEach>
                </ul>
            </div>

            <div class="footer-col">
                <h3>Khách hàng</h3>
                <ul class="footer-links">
                    <li><a href="<c:url value='/home'/>">Trang chủ</a></li>
                    <li><a href="<c:url value='/about'/>">Về chúng tôi</a></li>
                    <li><a href="<c:url value='/contact'/>">Liên hệ</a></li>
                    <li><a href="<c:url value='/cart'/>">Giỏ hàng</a></li>
                    <li><a href="<c:url value='/orders'/>">Đơn hàng của tôi</a></li>
                    <c:choose>
                        <c:when test="${not empty sessionScope.currentUser}">
                            <li><a href="<c:url value='/profile'/>">Hồ sơ cá nhân</a></li>
                            <c:if test="${sessionScope.currentUser.role eq 'ADMIN'}">
                                <li><a href="<c:url value='/admin/dashboard'/>">Quản trị hệ thống</a></li>
                            </c:if>
                        </c:when>
                        <c:otherwise>
                            <li><a href="<c:url value='/login'/>">Đăng nhập</a></li>
                            <li><a href="<c:url value='/register'/>">Đăng ký tài khoản</a></li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </div>

            <div class="footer-col">
                <h3>Showroom & Liên hệ</h3>
                <ul class="footer-contact-list">
                    <li>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/>
                            <circle cx="12" cy="10" r="3"/>
                        </svg>
                        <span>128 Nguyễn Thị Minh Khai, Quận 3, TP. Hồ Chí Minh</span>
                    </li>
                    <li>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.127.96.361 1.903.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.907.339 1.85.573 2.81.7A2 2 0 0 1 22 16.92z"/>
                        </svg>
                        <a href="tel:19006868">1900 6868</a>
                    </li>
                    <li>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <rect x="2" y="4" width="20" height="16" rx="2"/>
                            <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"/>
                        </svg>
                        <a href="mailto:hello@annhien.vn">hello@annhien.vn</a>
                    </li>
                </ul>
            </div>
        </div>

        <div class="footer-bottom">
            <span>© 2026 AN NHIEN — Nội Thất An Nhiên. Bảo lưu mọi quyền.</span>
            <div class="footer-bottom-right">
                <span>Thiết kế bền vững cho mọi không gian sống</span>
                <button type="button" class="back-top-btn" onclick="window.scrollTo({top:0,behavior:'smooth'})">
                    Lên đầu trang
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="m18 15-6-6-6 6"/>
                    </svg>
                </button>
            </div>
        </div>
    </div>
</footer>
</body>
</html>
