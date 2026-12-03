<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Sản phẩm — AN NHIEN"/>
    <jsp:param name="pageCss" value="/assets/css/pages/products.css"/>
</jsp:include>

<c:set var="activeCategoryName" value=""/>
<c:forEach items="${requestScope.categories}" var="cat">
    <c:if test="${filter.categoryId == cat.categoryId}">
        <c:set var="activeCategoryName" value="${cat.categoryName}"/>
    </c:if>
</c:forEach>

<div class="catalog-page">
    <!-- 1. Catalog Header & Quick Category Pills -->
    <section class="catalog-hero" aria-label="Danh mục sản phẩm">
        <div class="container">
            <nav class="catalog-breadcrumb" aria-label="Breadcrumb">
                <a href="<c:url value='/home'/>">Trang chủ</a>
                <span aria-hidden="true">/</span>
                <c:choose>
                    <c:when test="${not empty activeCategoryName}">
                        <a href="<c:url value='/products'/>">Sản phẩm</a>
                        <span aria-hidden="true">/</span>
                        <span aria-current="page"><c:out value="${activeCategoryName}"/></span>
                    </c:when>
                    <c:otherwise>
                        <span aria-current="page">Sản phẩm</span>
                    </c:otherwise>
                </c:choose>
            </nav>

            <div class="catalog-hero-row">
                <div>
                    <h1>
                        <c:choose>
                            <c:when test="${not empty activeCategoryName}"><c:out value="${activeCategoryName}"/></c:when>
                            <c:otherwise>Bộ sưu tập nội thất</c:otherwise>
                        </c:choose>
                    </h1>
                    <p>Chọn lọc những thiết kế tinh giản, cân bằng giữa công năng hằng ngày và chất liệu gỗ tự nhiên bền vững.</p>
                </div>
                <span class="catalog-count-pill">
                    <c:out value="${result.totalItems}"/> sản phẩm
                </span>
            </div>

            <div class="catalog-category-bar" role="navigation" aria-label="Lọc nhanh theo danh mục">
                <a class="cat-pill ${empty filter.categoryId ? 'is-active' : ''}" href="<c:url value='/products'/>">Tất cả</a>
                <c:forEach items="${requestScope.categories}" var="category">
                    <c:url var="catPillUrl" value="/products">
                        <c:param name="categoryId" value="${category.categoryId}"/>
                        <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                        <c:if test="${not empty filter.minPrice}"><c:param name="minPrice" value="${filter.minPrice}"/></c:if>
                        <c:if test="${not empty filter.maxPrice}"><c:param name="maxPrice" value="${filter.maxPrice}"/></c:if>
                    </c:url>
                    <a class="cat-pill ${filter.categoryId == category.categoryId ? 'is-active' : ''}" href="${catPillUrl}">
                        <c:out value="${category.categoryName}"/>
                    </a>
                </c:forEach>
            </div>
        </div>
    </section>

    <!-- 2. Sidebar Filter & Product Grid -->
    <section class="catalog-body">
        <div class="container">
            <div class="catalog-layout">
                <aside class="filter-sidebar" aria-label="Bộ lọc sản phẩm">
                    <div class="filter-head">
                        <h2>
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"/>
                            </svg>
                            Bộ lọc
                        </h2>
                        <c:if test="${not empty filter.keyword or not empty filter.categoryId or not empty filter.minPrice or not empty filter.maxPrice}">
                            <a class="filter-reset-link" href="<c:url value='/products'/>">Đặt lại</a>
                        </c:if>
                    </div>

                    <form id="catalog-filter-form" method="get" action="<c:url value='/products'/>">
                        <div class="filter-group">
                            <label for="keyword">Từ khóa</label>
                            <div class="filter-search-wrap">
                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                    <circle cx="11" cy="11" r="7"/>
                                    <path d="m20 20-3.5-3.5"/>
                                </svg>
                                <input id="keyword"
                                       name="keyword"
                                       type="search"
                                       placeholder="Tên sản phẩm..."
                                       value="<c:out value='${filter.keyword}'/>">
                            </div>
                        </div>

                        <div class="filter-group">
                            <label for="categoryId">Danh mục</label>
                            <select id="categoryId" name="categoryId">
                                <option value="">Tất cả danh mục</option>
                                <c:forEach items="${requestScope.categories}" var="category">
                                    <option value="${category.categoryId}" ${filter.categoryId == category.categoryId ? 'selected' : ''}>
                                        <c:out value="${category.categoryName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="filter-group">
                            <label>Khoảng giá (₫)</label>
                            <div class="price-range-inputs">
                                <input id="minPrice"
                                       name="minPrice"
                                       type="number"
                                       min="0"
                                       step="1000"
                                       placeholder="Từ"
                                       aria-label="Giá tối thiểu"
                                       value="<c:out value='${filter.minPrice}'/>">
                                <input id="maxPrice"
                                       name="maxPrice"
                                       type="number"
                                       min="0"
                                       step="1000"
                                       placeholder="Đến"
                                       aria-label="Giá tối đa"
                                       value="<c:out value='${filter.maxPrice}'/>">
                            </div>
                            <div class="price-presets">
                                <button type="button" class="price-preset-btn" data-min="" data-max="5000000">Dưới 5tr</button>
                                <button type="button" class="price-preset-btn" data-min="5000000" data-max="15000000">5 – 15tr</button>
                                <button type="button" class="price-preset-btn" data-min="15000000" data-max="">Trên 15tr</button>
                            </div>
                        </div>

                        <button class="filter-submit-btn" type="submit">Áp dụng bộ lọc</button>
                    </form>
                </aside>

                <div>
                    <c:if test="${not empty filter.keyword or not empty activeCategoryName or not empty filter.minPrice or not empty filter.maxPrice}">
                        <div class="catalog-toolbar">
                            <div class="active-filters">
                                <span>Đang lọc:</span>
                                <c:if test="${not empty activeCategoryName}">
                                    <span class="filter-chip"><c:out value="${activeCategoryName}"/></span>
                                </c:if>
                                <c:if test="${not empty filter.keyword}">
                                    <span class="filter-chip">“<c:out value="${filter.keyword}"/>”</span>
                                </c:if>
                                <c:if test="${not empty filter.minPrice}">
                                    <span class="filter-chip">Từ <fmt:formatNumber value="${filter.minPrice}" pattern="#,##0"/> ₫</span>
                                </c:if>
                                <c:if test="${not empty filter.maxPrice}">
                                    <span class="filter-chip">Đến <fmt:formatNumber value="${filter.maxPrice}" pattern="#,##0"/> ₫</span>
                                </c:if>
                            </div>
                        </div>
                    </c:if>

                    <c:choose>
                        <c:when test="${empty result.items}">
                            <div class="catalog-empty">
                                <span class="catalog-empty-icon" aria-hidden="true">
                                    <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">
                                        <circle cx="11" cy="11" r="7"/>
                                        <path d="m20 20-3.5-3.5"/>
                                    </svg>
                                </span>
                                <h2>Không tìm thấy sản phẩm phù hợp</h2>
                                <p>Thử điều chỉnh từ khóa hoặc xóa bớt bộ lọc để xem toàn bộ sản phẩm của An Nhiên.</p>
                                <a class="btn" href="<c:url value='/products'/>">Xem tất cả sản phẩm</a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="catalog-grid">
                                <c:forEach items="${result.items}" var="product">
                                    <c:url var="detailUrl" value="/product">
                                        <c:param name="id" value="${product.productId}"/>
                                    </c:url>
                                    <a class="shop-card" href="${detailUrl}">
                                        <div class="shop-thumb">
                                            <c:choose>
                                                <c:when test="${not empty product.imageUrl}">
                                                    <c:url var="productImageUrl" value="${product.imageUrl}"/>
                                                    <img src="${productImageUrl}"
                                                         alt="<c:out value='${product.productName}'/>"
                                                         loading="lazy"
                                                         data-fallback-img="true">
                                                </c:when>
                                                <c:otherwise>
                                                    <div class="shop-thumb-fallback" aria-hidden="true">
                                                        <svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round">
                                                            <path d="M4 11V7a3 3 0 0 1 3-3h10a3 3 0 0 1 3 3v4"/>
                                                            <path d="M2 11a2 2 0 0 1 2 2v3h16v-3a2 2 0 1 1 4 0v5H2v-5a2 2 0 0 1 2-2Z"/>
                                                            <path d="M4 18v2"/><path d="M20 18v2"/>
                                                        </svg>
                                                        <span>Nội thất An Nhiên</span>
                                                    </div>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>

                                        <h3 class="shop-card-title"><c:out value="${product.productName}"/></h3>
                                        <p class="shop-price"><fmt:formatNumber value="${product.price}" pattern="#,##0"/> VND</p>
                                        <c:if test="${product.stockQuantity <= 0}">
                                            <span class="shop-sold-out">Tạm hết hàng</span>
                                        </c:if>
                                    </a>
                                </c:forEach>
                            </div>

                            <div class="catalog-pagination">
                                <jsp:include page="/WEB-INF/views/common/pagination.jsp">
                                    <jsp:param name="baseUrl" value="/products"/>
                                    <jsp:param name="page" value="${result.page}"/>
                                    <jsp:param name="totalPages" value="${result.totalPages}"/>
                                    <jsp:param name="keyword" value="${filter.keyword}"/>
                                    <jsp:param name="categoryId" value="${filter.categoryId}"/>
                                    <jsp:param name="minPrice" value="${filter.minPrice}"/>
                                    <jsp:param name="maxPrice" value="${filter.maxPrice}"/>
                                </jsp:include>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </section>
</div>

<script src="<c:url value='/assets/js/products.js'/>?v=20261203n"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
