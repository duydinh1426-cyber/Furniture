<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<h1>Chi tiết đơn hàng #<c:out value="${order.orderId}"/></h1>
<section class="card">
    <div class="form-grid">
        <div>
            <h2>Thông tin nhận hàng</h2>
            <p><strong>Người nhận:</strong> <c:out value="${order.receiverName}"/></p>
            <p><strong>Điện thoại:</strong> <c:out value="${order.receiverPhone}"/></p>
            <p><strong>Địa chỉ:</strong> <c:out value="${order.shippingAddress}"/></p>
            <c:if test="${not empty order.note}"><p><strong>Ghi chú:</strong> <c:out value="${order.note}"/></p></c:if>
        </div>
        <div>
            <p><strong>Ngày đặt:</strong> <c:out value="${order.createdAt}"/></p>
            <p><strong>Trạng thái:</strong> <span class="badge"><c:out value="${order.orderStatus}"/></span></p>
            <p><strong>Tổng tiền:</strong> <span class="price"><fmt:formatNumber value="${order.totalAmount}" pattern="#,##0"/> ₫</span></p>
            <c:if test="${order.orderStatus eq 'PENDING'}">
                <form method="post" action="<c:url value='/orders/cancel'/>" onsubmit="return confirm('Bạn có chắc muốn hủy đơn hàng này?');">
                    <input type="hidden" name="id" value="${order.orderId}">
                    <button class="danger" type="submit">Hủy đơn hàng</button>
                </form>
            </c:if>
        </div>
    </div>
</section>
<h2>Sản phẩm trong đơn</h2>
<div class="table-wrap">
    <table>
        <thead><tr><th>Sản phẩm</th><th>Đơn giá</th><th>Số lượng</th><th>Thành tiền</th></tr></thead>
        <tbody>
            <c:forEach items="${order.details}" var="detail">
                <tr>
                    <td><c:out value="${detail.productName}"/></td>
                    <td><fmt:formatNumber value="${detail.unitPrice}" pattern="#,##0"/> ₫</td>
                    <td><c:out value="${detail.quantity}"/></td>
                    <td><fmt:formatNumber value="${detail.subtotal}" pattern="#,##0"/> ₫</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
<p><a class="btn secondary" href="<c:url value='/orders'/>">Quay lại đơn hàng</a></p>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
