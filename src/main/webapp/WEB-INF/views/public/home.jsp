<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<section class="hero">
    <p class="muted">Nội thất tinh tế cho cuộc sống mỗi ngày</p>
    <h1>Tạo nên không gian bạn luôn muốn trở về</h1>
    <p>Khám phá những món đồ nội thất được lựa chọn để mang lại sự tiện nghi và ấm áp cho ngôi nhà.</p>
    <a class="btn" href="<c:url value='/products'/>">Khám phá sản phẩm</a>
</section>
<section>
    <h2>Sản phẩm mới</h2>
    <c:choose>
        <c:when test="${empty requestScope.latestProducts}">
            <div class="card empty-state">Hiện chưa có sản phẩm để giới thiệu.</div>
        </c:when>
        <c:otherwise>
            <div class="grid">
                <c:forEach items="${requestScope.latestProducts}" var="product">
                    <article class="card product-card">
                        <c:choose>
                            <c:when test="${not empty product.imageUrl}">
                                <c:url var="productImageUrl" value="${product.imageUrl}"/>
                                <img src="${productImageUrl}" alt="<c:out value='${product.productName}'/>">
                            </c:when>
                            <c:otherwise><div class="product-hero-image" aria-hidden="true"></div></c:otherwise>
                        </c:choose>
                        <h3><c:out value="${product.productName}"/></h3>
                        <p class="price"><fmt:formatNumber value="${product.price}" pattern="#,##0"/> ₫</p>
                        <c:url var="detailUrl" value="/product">
                            <c:param name="id" value="${product.productId}"/>
                        </c:url>
                        <a class="btn secondary" href="${detailUrl}">Xem chi tiết</a>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
