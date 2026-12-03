<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="${product.productName} — AN NHIEN"/>
    <jsp:param name="pageCss" value="/assets/css/pages/products.css"/>
</jsp:include>

<div class="product-detail-page">
    <div class="product-detail-wrap">
        <div class="container">
            <nav class="catalog-breadcrumb" aria-label="Breadcrumb">
                <a href="<c:url value='/home'/>">Trang chủ</a>
                <span aria-hidden="true">/</span>
                <a href="<c:url value='/products'/>">Sản phẩm</a>
                <c:if test="${not empty product.categoryName}">
                    <span aria-hidden="true">/</span>
                    <c:url var="catDetailUrl" value="/products">
                        <c:param name="categoryId" value="${product.categoryId}"/>
                    </c:url>
                    <a href="${catDetailUrl}"><c:out value="${product.categoryName}"/></a>
                </c:if>
                <span aria-hidden="true">/</span>
                <span aria-current="page"><c:out value="${product.productName}"/></span>
            </nav>

            <article class="detail-card">
                <div class="detail-media">
                    <c:choose>
                        <c:when test="${not empty product.imageUrl}">
                            <c:url var="productImageUrl" value="${product.imageUrl}"/>
                            <img src="${productImageUrl}"
                                 alt="<c:out value='${product.productName}'/>"
                                 data-fallback-img="true">
                        </c:when>
                        <c:otherwise>
                            <div class="shop-thumb-fallback" aria-hidden="true">
                                <svg width="44" height="44" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M4 11V7a3 3 0 0 1 3-3h10a3 3 0 0 1 3 3v4"/>
                                    <path d="M2 11a2 2 0 0 1 2 2v3h16v-3a2 2 0 1 1 4 0v5H2v-5a2 2 0 0 1 2-2Z"/>
                                    <path d="M4 18v2"/><path d="M20 18v2"/>
                                </svg>
                                <span>Nội thất An Nhiên</span>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="detail-info">
                    <div class="detail-meta-row">
                        <span class="detail-cat-pill"><c:out value="${product.categoryName}"/></span>
                        <c:choose>
                            <c:when test="${product.stockQuantity > 0}">
                                <span class="badge active">Còn <c:out value="${product.stockQuantity}"/> sản phẩm</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge inactive">Tạm hết hàng</span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <h1><c:out value="${product.productName}"/></h1>
                    <p class="detail-price"><fmt:formatNumber value="${product.price}" pattern="#,##0"/> ₫</p>
                    <p class="detail-desc"><c:out value="${product.description}"/></p>

                    <c:if test="${product.stockQuantity > 0}">
                        <form class="detail-cart-form" method="post" action="<c:url value='/cart/add'/>">
                            <input type="hidden" name="productId" value="${product.productId}">
                            <div class="qty-stepper" aria-label="Chọn số lượng">
                                <button type="button" class="qty-step-btn" data-step="-1" aria-label="Giảm số lượng">−</button>
                                <input id="quantity"
                                       name="quantity"
                                       type="number"
                                       min="1"
                                       max="${product.stockQuantity}"
                                       value="1"
                                       aria-label="Số lượng">
                                <button type="button" class="qty-step-btn" data-step="1" aria-label="Tăng số lượng">+</button>
                            </div>
                            <button class="detail-add-btn" type="submit">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                    <path d="M6 8h12l1 12H5L6 8Z"/>
                                    <path d="M9 8V6a3 3 0 0 1 6 0v2"/>
                                </svg>
                                Thêm vào giỏ hàng
                            </button>
                        </form>
                    </c:if>

                    <ul class="detail-assurances">
                        <li>
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                            </svg>
                            Bảo hành khung gỗ &amp; kết cấu 5 năm chính hãng
                        </li>
                        <li>
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <rect x="1" y="3" width="15" height="13" rx="2"/>
                                <path d="M16 8h4l3 3v5h-7V8z"/>
                                <circle cx="5.5" cy="18.5" r="2.5"/>
                                <circle cx="18.5" cy="18.5" r="2.5"/>
                            </svg>
                            Giao hàng hỏa tốc &amp; lắp đặt tận phòng tại TP.HCM
                        </li>
                        <li>
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <path d="M3 12a9 9 0 0 1 15.36-6.36L21 8"/>
                                <path d="M21 3v5h-5"/>
                            </svg>
                            Hỗ trợ đổi trả linh hoạt trong 7 ngày
                        </li>
                    </ul>
                </div>
            </article>
        </div>
    </div>
</div>

<script src="<c:url value='/assets/js/products.js'/>?v=20261203n"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
