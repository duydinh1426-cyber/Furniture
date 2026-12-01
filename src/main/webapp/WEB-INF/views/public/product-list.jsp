<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<h1>Sản phẩm</h1>
<form class="card" method="get" action="<c:url value='/products'/>">
    <div class="form-grid">
        <div class="field">
            <label for="keyword">Từ khóa</label>
            <input id="keyword" name="keyword" value='<c:out value="${filter.keyword}"/>'>
        </div>
        <div class="field">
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
        <div class="field">
            <label for="minPrice">Giá từ</label>
            <input id="minPrice" name="minPrice" type="number" min="0" step="1000" value='<c:out value="${filter.minPrice}"/>'>
        </div>
        <div class="field">
            <label for="maxPrice">Đến giá</label>
            <input id="maxPrice" name="maxPrice" type="number" min="0" step="1000" value='<c:out value="${filter.maxPrice}"/>'>
        </div>
    </div>
    <button type="submit">Lọc sản phẩm</button>
</form>
<c:choose>
    <c:when test="${empty result.items}">
        <div class="card empty-state">Không tìm thấy sản phẩm phù hợp.</div>
    </c:when>
    <c:otherwise>
        <div class="grid" style="margin-top:20px">
            <c:forEach items="${result.items}" var="product">
                <article class="card product-card">
                    <c:choose>
                        <c:when test="${not empty product.imageUrl}">
                            <c:url var="productImageUrl" value="${product.imageUrl}"/>
                            <img src="${productImageUrl}" alt="<c:out value='${product.productName}'/>">
                        </c:when>
                        <c:otherwise><div class="product-hero-image" aria-hidden="true"></div></c:otherwise>
                    </c:choose>
                    <p class="muted"><c:out value="${product.categoryName}"/></p>
                    <h3><c:out value="${product.productName}"/></h3>
                    <p class="price"><fmt:formatNumber value="${product.price}" pattern="#,##0"/> ₫</p>
                    <c:url var="detailUrl" value="/product">
                        <c:param name="id" value="${product.productId}"/>
                    </c:url>
                    <a class="btn secondary" href="${detailUrl}">Xem chi tiết</a>
                </article>
            </c:forEach>
        </div>
        <jsp:include page="/WEB-INF/views/common/pagination.jsp">
            <jsp:param name="baseUrl" value="/products"/>
            <jsp:param name="page" value="${result.page}"/>
            <jsp:param name="totalPages" value="${result.totalPages}"/>
            <jsp:param name="keyword" value="${filter.keyword}"/>
            <jsp:param name="categoryId" value="${filter.categoryId}"/>
            <jsp:param name="minPrice" value="${filter.minPrice}"/>
            <jsp:param name="maxPrice" value="${filter.maxPrice}"/>
        </jsp:include>
    </c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
