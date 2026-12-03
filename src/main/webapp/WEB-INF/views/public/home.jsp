<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="AN NHIEN — Nội Thất Tinh Tế Cho Không Gian Sống"/>
    <jsp:param name="pageCss" value="/assets/css/pages/home.css"/>
    <jsp:param name="headerVariant" value="transparent"/>
</jsp:include>

<div class="home-page">
    <!-- 1. Editorial Full-Bleed Video Hero (extends behind transparent header) -->
    <section class="home-hero" aria-label="Giới thiệu bộ sưu tập mới">
        <video class="hero-video"
               autoplay
               muted
               loop
               playsinline
               preload="auto"
               poster="<c:url value='/assets/images/herobanner/home-hero.jpg'/>">
            <source src="https://cdn.shopify.com/videos/c/o/v/d62cb1868dbf4a31a3d28e6d5ecac72b.mp4" type="video/mp4">
        </video>
        <div class="hero-scrim" aria-hidden="true"></div>
        <c:url var="sofaUrl" value="/products">
            <c:param name="keyword" value="Sofa"/>
        </c:url>
        <c:forEach items="${requestScope.categories}" var="cat">
            <c:if test="${cat.categoryName eq 'Sofa' or cat.categoryName eq 'SOFA' or cat.categoryName eq 'sofa'}">
                <c:url var="sofaUrl" value="/products">
                    <c:param name="categoryId" value="${cat.categoryId}"/>
                </c:url>
            </c:if>
        </c:forEach>
        <div class="home-hero-inner">
            <div class="hero-copy-block">
                <h1 class="hero-headline">
                    <span>Hoàn thiện không gian</span>
                    <span>phòng khách</span>
                    <em>ấm cúng và có gu</em>
                </h1>
                <div class="hero-actions">
                    <a class="hero-btn-solid" href="<c:url value='/products'/>">
                        <span>Mua sắm trọn bộ</span>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M5 12h14"/>
                            <path d="m13 6 6 6-6 6"/>
                        </svg>
                    </a>
                    <a class="hero-btn-outline" href="${sofaUrl}">
                        <span>Mua sắm sofa</span>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M5 12h14"/>
                            <path d="m13 6 6 6-6 6"/>
                        </svg>
                    </a>
                </div>
            </div>
        </div>
    </section>

    <!-- 2. Best Seller Tabbed Showcase (Sofa / Giường / Bàn) -->
    <c:url var="bedUrl" value="/products">
        <c:param name="keyword" value="Giường"/>
    </c:url>
    <c:url var="tableUrl" value="/products">
        <c:param name="keyword" value="Bàn"/>
    </c:url>
    <c:forEach items="${requestScope.categories}" var="cat">
        <c:if test="${cat.categoryName eq 'Giường' or cat.categoryName eq 'GIƯỜNG' or cat.categoryName eq 'giường'}">
            <c:url var="bedUrl" value="/products">
                <c:param name="categoryId" value="${cat.categoryId}"/>
            </c:url>
        </c:if>
        <c:if test="${cat.categoryName eq 'Bàn' or cat.categoryName eq 'BÀN' or cat.categoryName eq 'bàn'}">
            <c:url var="tableUrl" value="/products">
                <c:param name="categoryId" value="${cat.categoryId}"/>
            </c:url>
        </c:if>
    </c:forEach>

    <section class="bestseller-section" aria-labelledby="bestseller-heading">
        <div class="container">
            <div class="bestseller-header">
                <div class="bestseller-tabs" role="tablist" aria-label="Danh mục bán chạy">
                    <button type="button"
                            class="bestseller-tab is-active"
                            role="tab"
                            aria-selected="true"
                            aria-controls="bs-panel-sofa"
                            data-tab="sofa"
                            data-more-url="${sofaUrl}">Sofa</button>
                    <button type="button"
                            class="bestseller-tab"
                            role="tab"
                            aria-selected="false"
                            aria-controls="bs-panel-giuong"
                            data-tab="giuong"
                            data-more-url="${bedUrl}">Giường</button>
                    <button type="button"
                            class="bestseller-tab"
                            role="tab"
                            aria-selected="false"
                            aria-controls="bs-panel-ban"
                            data-tab="ban"
                            data-more-url="${tableUrl}">Bàn</button>
                </div>
                <h2 id="bestseller-heading" class="bestseller-heading">Best seller</h2>
            </div>

            <div class="bestseller-subrow">
                <p>Top những sản phẩm nội thất được khách hàng tin chọn</p>
            </div>

            <!-- Panel: Sofa -->
            <div id="bs-panel-sofa" class="bestseller-panel is-active" role="tabpanel">
                <div class="bestseller-grid">
                    <a class="bestseller-card" href="${sofaUrl}">
                        <div class="bestseller-thumb">
                            <span class="bestseller-ribbon">Best seller</span>
                            <img src="https://bizweb.dktcdn.net/thumb/grande/100/361/830/products/sofa-bed-sintra-53.jpg?v=1760088893157"
                                 alt="Ghế sofa giường Sintra tay rời"
                                 loading="lazy">
                        </div>
                        <h3 class="bestseller-name">Ghế sofa giường Sintra tay rời</h3>
                        <p class="bestseller-price">18.590.000 VND</p>
                    </a>
                    <a class="bestseller-card" href="${sofaUrl}">
                        <div class="bestseller-thumb">
                            <span class="bestseller-ribbon">Best seller</span>
                            <img src="https://bizweb.dktcdn.net/thumb/grande/100/361/830/products/ghe-chinh-dien-tencha-1.jpg?v=1760065971720"
                                 alt="Ghế sofa giường chỉnh điện Tencha 3 ghế"
                                 loading="lazy">
                        </div>
                        <h3 class="bestseller-name">Ghế sofa giường chỉnh điện Tencha 3 ghế</h3>
                        <p class="bestseller-price">46.520.000 VND</p>
                    </a>
                    <a class="bestseller-card" href="${sofaUrl}">
                        <div class="bestseller-thumb">
                            <span class="bestseller-ribbon">Best seller</span>
                            <img src="https://bizweb.dktcdn.net/thumb/grande/100/361/830/products/ghe-sofa-bed-lubben-32.jpg?v=1744361467383"
                                 alt="Ghế sofa giường Lubben tay rời"
                                 loading="lazy">
                        </div>
                        <h3 class="bestseller-name">Ghế sofa giường Lubben tay rời</h3>
                        <p class="bestseller-price">16.790.000 VND</p>
                    </a>
                </div>
            </div>

            <!-- Panel: Giường -->
            <div id="bs-panel-giuong" class="bestseller-panel" role="tabpanel" hidden>
                <div class="bestseller-grid">
                    <a class="bestseller-card" href="${bedUrl}">
                        <div class="bestseller-thumb">
                            <span class="bestseller-ribbon">Best seller</span>
                            <img src="https://bizweb.dktcdn.net/thumb/grande/100/361/830/products/giuong-laholm-1.jpg?v=1730453044447"
                                 alt="Giường ngủ bọc nỉ Laholm"
                                 loading="lazy">
                        </div>
                        <h3 class="bestseller-name">Giường ngủ bọc nỉ Laholm</h3>
                        <p class="bestseller-price">19.450.000 VND</p>
                    </a>
                    <a class="bestseller-card" href="${bedUrl}">
                        <div class="bestseller-thumb">
                            <span class="bestseller-ribbon">Best seller</span>
                            <img src="https://bizweb.dktcdn.net/thumb/grande/100/361/830/products/giuong-lauran-7.jpg?v=1725645970690"
                                 alt="Giường ngủ hiện đại Lauran"
                                 loading="lazy">
                        </div>
                        <h3 class="bestseller-name">Giường ngủ hiện đại Lauran</h3>
                        <p class="bestseller-price">22.890.000 VND</p>
                    </a>
                    <a class="bestseller-card" href="${bedUrl}">
                        <div class="bestseller-thumb">
                            <span class="bestseller-ribbon">Best seller</span>
                            <img src="https://bizweb.dktcdn.net/thumb/grande/100/361/830/products/giuong-waya-1.jpg?v=1776495962623"
                                 alt="Giường gỗ bọc vải Waya"
                                 loading="lazy">
                        </div>
                        <h3 class="bestseller-name">Giường gỗ bọc vải Waya</h3>
                        <p class="bestseller-price">24.600.000 VND</p>
                    </a>
                </div>
            </div>

            <!-- Panel: Bàn -->
            <div id="bs-panel-ban" class="bestseller-panel" role="tabpanel" hidden>
                <div class="bestseller-grid">
                    <a class="bestseller-card" href="${tableUrl}">
                        <div class="bestseller-thumb">
                            <span class="bestseller-ribbon">Best seller</span>
                            <img src="https://bizweb.dktcdn.net/thumb/grande/100/361/830/products/ban-an-thong-minh-holic-chan-den-22.jpg?v=1786505671440"
                                 alt="Bàn ăn thông minh Holic chân đen"
                                 loading="lazy">
                        </div>
                        <h3 class="bestseller-name">Bàn ăn thông minh Holic chân đen</h3>
                        <p class="bestseller-price">12.490.000 VND</p>
                    </a>
                    <a class="bestseller-card" href="${tableUrl}">
                        <div class="bestseller-thumb">
                            <span class="bestseller-ribbon">Best seller</span>
                            <img src="https://bizweb.dktcdn.net/thumb/grande/100/361/830/products/bo-ban-gabriola-11.jpg?v=1691033914363"
                                 alt="Bộ bàn trà tròn đôi Gabriola"
                                 loading="lazy">
                        </div>
                        <h3 class="bestseller-name">Bộ bàn trà tròn đôi Gabriola</h3>
                        <p class="bestseller-price">8.950.000 VND</p>
                    </a>
                    <a class="bestseller-card" href="${tableUrl}">
                        <div class="bestseller-thumb">
                            <span class="bestseller-ribbon">Best seller</span>
                            <img src="https://bizweb.dktcdn.net/thumb/grande/100/361/830/products/ban-tra-lyra-trang-11.jpg?v=1752085896823"
                                 alt="Bàn trà mặt đá Lyra trắng"
                                 loading="lazy">
                        </div>
                        <h3 class="bestseller-name">Bàn trà mặt đá Lyra trắng</h3>
                        <p class="bestseller-price">7.690.000 VND</p>
                    </a>
                </div>
            </div>

            <div class="bestseller-footer">
                <a id="bestseller-more-link" class="bestseller-more-link" href="${sofaUrl}">
                    <span>Xem thêm</span>
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M5 12h14"/>
                        <path d="m13 6 6 6-6 6"/>
                    </svg>
                </a>
            </div>
        </div>
    </section>

    <!-- 3. Curated Room Lookbook Table Grid -->
    <section class="lookbook-section" aria-labelledby="lookbook-heading">
        <div class="container">
            <div class="lookbook-head">
                <div>
                    <span class="section-eyebrow">Lookbook • AN NHIEN</span>
                    <h2 id="lookbook-heading">Gợi ý phối không gian sống</h2>
                </div>
            </div>

            <div class="lookbook-table-grid">
                <a class="lookbook-cell" href="${sofaUrl}" aria-label="Gợi ý phòng khách với sofa">
                    <img src="https://res.cloudinary.com/castlery/image/upload/w_840,f_auto,q_auto/v1793266349/marketing/US/Homepage/Tovi-Curve-3-Seter-Sofa-Set_1.jpg"
                         alt="Phòng khách đường nét uốn cong mềm mại"
                         loading="lazy">
                </a>

                <a class="lookbook-cell" href="${bedUrl}" aria-label="Gợi ý phòng ngủ hiện đại">
                    <img src="https://res.cloudinary.com/castlery/image/upload/w_840,f_auto,q_auto/v1793266359/marketing/US/Homepage/Dalton-Storage-Bed-With-Harper-Side-Table-Square-Set_1.jpg"
                         alt="Phòng ngủ tối giản kết hợp tủ đầu giường"
                         loading="lazy">
                </a>

                <a class="lookbook-cell" href="<c:url value='/products'/>" aria-label="Gợi ý góc thư giãn sofa chữ L">
                    <img src="https://res.cloudinary.com/castlery/image/upload/w_840,f_auto,q_auto/v1793266384/marketing/US/Homepage/Rio-Outdoor-L-Shape-Sectional-Sofa-Square-Set_1.jpg"
                         alt="Không gian sofa góc chữ L thư giãn"
                         loading="lazy">
                </a>

                <a class="lookbook-cell" href="${bedUrl}" aria-label="Gợi ý giường gỗ module">
                    <img src="https://floydhome.com/cdn/shop/files/F26-HP-MOD-BED-01.jpg?v=1790882976&amp;width=830"
                         alt="Giường gỗ thiết kế module tối giản"
                         loading="lazy">
                </a>

                <a class="lookbook-cell" href="${sofaUrl}" aria-label="Gợi ý sofa chaise phòng khách">
                    <img src="https://cdn.media.amplience.net/i/boconcept/HP%20product%20carousel%20chaise?locale=*&amp;w=3020&amp;fmt=auto&amp;upscale=false&amp;sm=c&amp;qlt=75&amp;%24auto-poi%24="
                         alt="Sofa chaise dài cho phòng khách rộng"
                         loading="lazy">
                </a>

                <a class="lookbook-cell" href="<c:url value='/products'/>" aria-label="Gợi ý không gian nội thất đương đại">
                    <img src="https://cdn.media.amplience.net/i/boconcept/e1520b61-ff13-488e-b377-b37e00c9d123?locale=*&amp;w=1024&amp;fmt=auto&amp;upscale=false&amp;sm=c&amp;qlt=75&amp;%24auto-poi%24="
                         alt="Phối cảnh không gian nội thất đương đại"
                         loading="lazy">
                </a>
            </div>
        </div>
    </section>

    <!-- 4. Popular Articles Bento Section -->
    <section class="articles-section" aria-labelledby="articles-heading">
        <div class="container">
            <h2 id="articles-heading" class="articles-heading">Các bài viết được quan tâm nhất</h2>

            <div class="articles-bento">
                <button type="button" class="article-card article-card--tall" data-article-idx="0">
                    <img src="<c:url value='/assets/images/articles/article-1.jpg'/>"
                         alt="Những điều cần biết khi mua thảm trải sàn"
                         loading="lazy">
                    <div class="article-overlay">
                        <h3>Những điều cần biết khi mua thảm trải sàn</h3>
                        <span class="article-more">
                            Xem thêm
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <path d="M5 12h14"/>
                                <path d="m13 6 6 6-6 6"/>
                            </svg>
                        </span>
                    </div>
                </button>

                <button type="button" class="article-card article-card--tall" data-article-idx="1">
                    <img src="<c:url value='/assets/images/articles/article-2.jpg'/>"
                         alt="Tips chọn sofa phòng khách Bạn đã biết?"
                         loading="lazy">
                    <div class="article-overlay">
                        <h3>Tips chọn sofa phòng khách Bạn đã biết?</h3>
                        <span class="article-more">
                            Xem thêm
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <path d="M5 12h14"/>
                                <path d="m13 6 6 6-6 6"/>
                            </svg>
                        </span>
                    </div>
                </button>

                <div class="articles-stack">
                    <button type="button" class="article-card article-card--half" data-article-idx="2">
                        <img src="<c:url value='/assets/images/articles/article-3.jpg'/>"
                             alt="6 cách vệ sinh thảm trải sàn tại nhà cực đơn giản"
                             loading="lazy">
                        <div class="article-overlay">
                            <h3>6 cách vệ sinh thảm trải sàn tại nhà cực đơn giản</h3>
                            <span class="article-more">
                                Xem thêm
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                    <path d="M5 12h14"/>
                                    <path d="m13 6 6 6-6 6"/>
                                </svg>
                            </span>
                        </div>
                    </button>

                    <button type="button" class="article-card article-card--half" data-article-idx="3">
                        <img src="<c:url value='/assets/images/articles/article-4.jpg'/>"
                             alt="Tips chọn thảm lót sàn phòng khách theo màu sofa cực đơn giản"
                             loading="lazy">
                        <div class="article-overlay">
                            <h3>Tips chọn thảm lót sàn phòng khách theo màu sofa cực đơn giản</h3>
                            <span class="article-more">
                                Xem thêm
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                    <path d="M5 12h14"/>
                                    <path d="m13 6 6 6-6 6"/>
                                </svg>
                            </span>
                        </div>
                    </button>
                </div>
            </div>
        </div>
    </section>

    <!-- Article Reader Modal -->
    <div id="article-modal" class="article-modal" role="dialog" aria-modal="true" aria-labelledby="article-modal-title" hidden>
        <div class="article-modal-backdrop" data-close-article="true"></div>
        <div class="article-modal-dialog">
            <button type="button" class="article-modal-close" data-close-article="true" aria-label="Đóng bài viết">×</button>
            <span class="section-eyebrow">Góc cảm hứng AN NHIEN</span>
            <h3 id="article-modal-title"></h3>
            <div id="article-modal-body" class="article-modal-body"></div>
            <div class="article-modal-foot">
                <a class="btn" href="<c:url value='/products'/>">Khám phá sản phẩm phù hợp</a>
            </div>
        </div>
    </div>
</div>

<script src="<c:url value='/assets/js/home.js'/>?v=20261203p"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
