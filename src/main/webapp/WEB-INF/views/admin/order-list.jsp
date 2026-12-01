<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="admin-layout">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp"/>
    <section class="admin-content">
        <h1>Đơn hàng</h1>
        <form class="card actions" method="get" action="<c:url value='/admin/orders'/>">
            <label for="status">Trạng thái</label>
            <select id="status" name="status" style="max-width:220px">
                <option value="">Tất cả</option>
                <c:forEach items="${statusList}" var="orderStatus">
                    <option value="${orderStatus}" ${status eq orderStatus ? 'selected' : ''}><c:out value="${orderStatus}"/></option>
                </c:forEach>
            </select>
            <button type="submit">Lọc</button>
        </form>
        <c:choose>
            <c:when test="${empty result.items}">
                <div class="card empty-state">Không có đơn hàng phù hợp.</div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap" style="margin-top:16px">
                    <table>
                        <thead><tr><th>Mã đơn</th><th>Ngày đặt</th><th>Người nhận</th><th>Tổng tiền</th><th>Trạng thái</th><th></th></tr></thead>
                        <tbody>
                            <c:forEach items="${result.items}" var="order">
                                <tr>
                                    <td>#<c:out value="${order.orderId}"/></td>
                                    <td><c:out value="${order.createdAt}"/></td>
                                    <td><c:out value="${order.receiverName}"/></td>
                                    <td><fmt:formatNumber value="${order.totalAmount}" pattern="#,##0"/> ₫</td>
                                    <td><span class="badge"><c:out value="${order.orderStatus}"/></span></td>
                                    <td>
                                        <c:url var="detailUrl" value="/admin/orders/detail"><c:param name="id" value="${order.orderId}"/></c:url>
                                        <a class="btn secondary small" href="${detailUrl}">Chi tiết</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <jsp:include page="/WEB-INF/views/common/pagination.jsp">
                    <jsp:param name="baseUrl" value="/admin/orders"/>
                    <jsp:param name="page" value="${result.page}"/>
                    <jsp:param name="totalPages" value="${result.totalPages}"/>
                    <jsp:param name="status" value="${status}"/>
                </jsp:include>
            </c:otherwise>
        </c:choose>
    </section>
</div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
