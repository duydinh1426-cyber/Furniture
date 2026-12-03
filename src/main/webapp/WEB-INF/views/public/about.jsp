<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Về Chúng Tôi — AN NHIEN"/>
    <jsp:param name="pageCss" value="/assets/css/pages/about.css"/>
</jsp:include>

<div class="about-page">
    <!-- 1. Brand Story Split Section -->
    <section class="about-section story-split-section" aria-labelledby="story-split-heading">
        <div class="container">
            <div class="brand-story-grid">
                <div class="brand-story-copy">
                    <h1 id="story-split-heading" class="brand-story-title">CÂU CHUYỆN THƯƠNG HIỆU</h1>
                    <span class="brand-story-rule" aria-hidden="true"></span>
                    <p class="brand-story-lead">
                        Chào mừng bạn đến với <strong>AN NHIEN</strong> – Biểu tượng không gian sống tinh giản và hiện đại.
                    </p>
                    <p class="brand-story-text">
                        Ra đời từ niềm đam mê kiến tạo tổ ấm, AN NHIEN không chỉ mang đến những món đồ nội thất, mà còn đồng hành cùng bạn trong hành trình xây dựng phong cách sống riêng. Chúng tôi tin rằng mỗi chi tiết nhỏ trong căn phòng đều phản ánh sự trân trọng dành cho chính bản thân và gia đình bạn.
                    </p>
                    <p class="brand-story-text">
                        Mọi sản phẩm tại hệ thống đều trải qua quy trình tuyển chọn khắt khe, từ chất liệu gỗ tự nhiên cao cấp, vải dệt thoáng khí đến kỹ thuật gia công tinh xảo, nhằm đảm bảo sự thoải mái tối đa mà vẫn giữ được phom dáng thanh lịch theo năm tháng.
                    </p>
                </div>

                <div class="brand-story-media-wrap">
                    <div class="brand-story-media-card">
                        <img src="https://zerofurniture.vn/images/about/image.jpg?w=1000"
                             alt="Câu chuyện thương hiệu AN NHIEN">
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- 3. Founders (3 Members) -->
    <section class="about-section founders-section" aria-labelledby="founders-heading">
        <div class="container">
            <div class="about-section-head">
                <span class="about-eyebrow">Người sáng lập</span>
                <h2 id="founders-heading">Ba người bạn đồng hành tạo nên AN NHIEN</h2>
            </div>

            <div class="founders-grid">
                <article class="founder-card">
                    <div class="founder-avatar" aria-hidden="true">DQ</div>
                    <span class="founder-role">Co-Founder • Thiết kế &amp; Sản phẩm</span>
                    <h3>Dương Danh Quốc</h3>
                    <p>Phụ trách định hướng thẩm mỹ và phát triển dòng sản phẩm chủ lực, tập trung vào tỷ lệ hài hòa và cảm giác ấm cúng cho phòng khách Việt.</p>
                </article>

                <article class="founder-card">
                    <div class="founder-avatar" aria-hidden="true">KD</div>
                    <span class="founder-role">Co-Founder • Vật liệu &amp; Sản xuất</span>
                    <h3>Đinh Khánh Duy</h3>
                    <p>Giám sát quy trình tuyển chọn gỗ tự nhiên, hoàn thiện bề mặt và kiểm định độ bền kết cấu trước khi mỗi sản phẩm rời xưởng.</p>
                </article>

                <article class="founder-card">
                    <div class="founder-avatar" aria-hidden="true">YT</div>
                    <span class="founder-role">Co-Founder • Trải nghiệm &amp; Vận hành</span>
                    <h3>Lê Ý Thiên</h3>
                    <p>Xây dựng nền tảng mua sắm trực tuyến tinh gọn, quy trình giao lắp tận nơi và chính sách chăm sóc hậu mãi minh bạch.</p>
                </article>
            </div>
        </div>
    </section>

    <!-- 4. CTA -->
    <section class="about-section" aria-label="Khám phá thêm">
        <div class="container">
            <div class="about-cta-box">
                <div>
                    <h2>Sẵn sàng làm mới không gian của bạn?</h2>
                    <p>Ghé xem bộ sưu tập nội thất mới nhất hoặc trò chuyện cùng đội ngũ tư vấn của An Nhiên.</p>
                </div>
                <div class="about-cta-actions">
                    <a class="btn" href="<c:url value='/products'/>">Khám phá sản phẩm</a>
                    <a class="about-btn-outline" href="<c:url value='/contact'/>">Liên hệ tư vấn</a>
                </div>
            </div>
        </div>
    </section>
</div>

<script src="<c:url value='/assets/js/about.js'/>?v=20261203j"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
