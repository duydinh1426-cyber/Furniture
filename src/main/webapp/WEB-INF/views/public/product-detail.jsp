<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<article class="card">
    <div class="form-grid">
        <div>
            <c:choose>
                <c:when test="${not empty product.imageUrl}">
                    <c:url var="productImageUrl" value="${product.imageUrl}"/>
                    <img class="product-hero-image" src="${productImageUrl}" alt="<c:out value='${product.productName}'/>">
                </c:when>
                <c:otherwise><div class="product-hero-image" aria-hidden="true"></div></c:otherwise>
            </c:choose>
        </div>
        <div>
            <p class="muted"><c:out value="${product.categoryName}"/></p>
            <h1><c:out value="${product.productName}"/></h1>
            <p class="price"><fmt:formatNumber value="${product.price}" pattern="#,##0"/> ₫</p>
            <p><c:out value="${product.description}"/></p>
            <p>Còn lại: <c:out value="${product.stockQuantity}"/></p>
            <c:choose>
                <c:when test="${product.stockQuantity > 0}">
                    <form class="actions" method="post" action="<c:url value='/cart/add'/>">
                        <input type="hidden" name="productId" value="${product.productId}">
                        <label for="quantity">Số lượng</label>
                        <input id="quantity" name="quantity" type="number" min="1" max="${product.stockQuantity}" value="1" style="width:100px">
                        <button type="submit">Thêm vào giỏ</button>
                    </form>
                </c:when>
                <c:otherwise><p class="badge inactive">Tạm hết hàng</p></c:otherwise>
            </c:choose>
        </div>
    </div>
</article>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
