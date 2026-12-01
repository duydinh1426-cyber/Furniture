<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<h1>Giỏ hàng</h1>
<c:choose>
    <c:when test="${empty items}">
        <div class="card empty-state">
            <p>Giỏ hàng của bạn đang trống.</p>
            <a class="btn" href="<c:url value='/products'/>">Tiếp tục mua sắm</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="table-wrap">
            <table>
                <thead>
                    <tr><th>Sản phẩm</th><th>Đơn giá</th><th>Số lượng</th><th>Tạm tính</th><th></th></tr>
                </thead>
                <tbody>
                    <c:forEach items="${items}" var="item">
                        <tr>
                            <td>
                                <div class="actions">
                                    <c:if test="${not empty item.imageUrl}">
                                        <c:url var="itemImageUrl" value="${item.imageUrl}"/>
                                        <img src="${itemImageUrl}" alt="" style="width:64px;height:52px;object-fit:cover;border-radius:6px">
                                    </c:if>
                                    <c:url var="detailUrl" value="/product"><c:param name="id" value="${item.productId}"/></c:url>
                                    <a href="${detailUrl}"><c:out value="${item.productName}"/></a>
                                </div>
                            </td>
                            <td><fmt:formatNumber value="${item.price}" pattern="#,##0"/> ₫</td>
                            <td>
                                <form class="inline-form" method="post" action="<c:url value='/cart/update'/>">
                                    <input type="hidden" name="productId" value="${item.productId}">
                                    <input aria-label="Số lượng" type="number" name="quantity" min="1" max="${item.stockQuantity}" value="${item.quantity}" style="width:86px">
                                    <button class="small" type="submit">Cập nhật</button>
                                </form>
                            </td>
                            <td><fmt:formatNumber value="${item.subtotal}" pattern="#,##0"/> ₫</td>
                            <td>
                                <form method="post" action="<c:url value='/cart/remove'/>">
                                    <input type="hidden" name="productId" value="${item.productId}">
                                    <button class="danger small" type="submit">Xóa</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
        <div class="card" style="margin-top:18px;text-align:right">
            <h2>Tổng cộng: <span class="price"><fmt:formatNumber value="${total}" pattern="#,##0"/> ₫</span></h2>
            <a class="btn" href="<c:url value='/checkout'/>">Tiến hành thanh toán</a>
        </div>
    </c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
