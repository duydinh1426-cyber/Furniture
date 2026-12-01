<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<h1>Thanh toán</h1>
<c:if test="${not empty error}">
    <div class="alert error" role="alert"><c:out value="${error}"/></div>
</c:if>
<c:choose>
    <c:when test="${empty items}">
        <div class="card empty-state">
            <p>Giỏ hàng đang trống, bạn chưa thể đặt hàng.</p>
            <a class="btn" href="<c:url value='/products'/>">Xem sản phẩm</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="form-grid">
            <section class="card">
                <h2>Thông tin giao hàng</h2>
                <form method="post" action="<c:url value='/checkout'/>">
                    <div class="field">
                        <label for="receiverName">Tên người nhận</label>
                        <input id="receiverName" name="receiverName" required value='<c:out value="${form.receiverName}"/>'>
                        <c:if test="${not empty errors.receiverName}"><small class="field-error"><c:out value="${errors.receiverName}"/></small></c:if>
                    </div>
                    <div class="field">
                        <label for="receiverPhone">Số điện thoại</label>
                        <input id="receiverPhone" name="receiverPhone" type="tel" autocomplete="tel" required value='<c:out value="${form.receiverPhone}"/>'>
                        <c:if test="${not empty errors.receiverPhone}"><small class="field-error"><c:out value="${errors.receiverPhone}"/></small></c:if>
                    </div>
                    <div class="field">
                        <label for="shippingAddress">Địa chỉ giao hàng</label>
                        <textarea id="shippingAddress" name="shippingAddress" required><c:out value="${form.shippingAddress}"/></textarea>
                        <c:if test="${not empty errors.shippingAddress}"><small class="field-error"><c:out value="${errors.shippingAddress}"/></small></c:if>
                    </div>
                    <div class="field">
                        <label for="note">Ghi chú</label>
                        <textarea id="note" name="note"><c:out value="${form.note}"/></textarea>
                    </div>
                    <button type="submit">Xác nhận đặt hàng</button>
                </form>
            </section>
            <section class="card">
                <h2>Đơn hàng của bạn</h2>
                <c:forEach items="${items}" var="item">
                    <div style="display:flex;justify-content:space-between;gap:12px;border-bottom:1px solid #e9eeea;padding:10px 0">
                        <span><c:out value="${item.productName}"/> × <c:out value="${item.quantity}"/></span>
                        <strong><fmt:formatNumber value="${item.subtotal}" pattern="#,##0"/> ₫</strong>
                    </div>
                </c:forEach>
                <h3>Tổng thanh toán: <span class="price"><fmt:formatNumber value="${total}" pattern="#,##0"/> ₫</span></h3>
            </section>
        </div>
    </c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
