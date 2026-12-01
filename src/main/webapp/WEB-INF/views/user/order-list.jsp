<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<h1>Đơn hàng của tôi</h1>
<c:choose>
    <c:when test="${empty orders}">
        <div class="card empty-state">
            <p>Bạn chưa có đơn hàng nào.</p>
            <a class="btn" href="<c:url value='/products'/>">Mua sắm ngay</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Mã đơn</th><th>Ngày đặt</th><th>Người nhận</th><th>Tổng tiền</th><th>Trạng thái</th><th></th></tr></thead>
                <tbody>
                    <c:forEach items="${orders}" var="order">
                        <tr>
                            <td>#<c:out value="${order.orderId}"/></td>
                            <td><c:out value="${order.createdAt}"/></td>
                            <td><c:out value="${order.receiverName}"/></td>
                            <td><fmt:formatNumber value="${order.totalAmount}" pattern="#,##0"/> ₫</td>
                            <td><span class="badge"><c:out value="${order.orderStatus}"/></span></td>
                            <td>
                                <c:url var="detailUrl" value="/orders/detail"><c:param name="id" value="${order.orderId}"/></c:url>
                                <a class="btn secondary small" href="${detailUrl}">Chi tiết</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
