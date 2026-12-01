<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="admin-layout">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp"/>
    <section class="admin-content">
        <h1>Tổng quan cửa hàng</h1>
        <div class="grid">
            <article class="card"><p class="muted">Người dùng</p><h2><c:out value="${stats.totalUsers}"/></h2></article>
            <article class="card"><p class="muted">Sản phẩm</p><h2><c:out value="${stats.totalProducts}"/></h2></article>
            <article class="card"><p class="muted">Đơn chờ xử lý</p><h2><c:out value="${stats.pendingOrders}"/></h2></article>
            <article class="card"><p class="muted">Doanh thu</p><h2 class="price"><fmt:formatNumber value="${stats.revenue}" pattern="#,##0"/> ₫</h2></article>
        </div>
    </section>
</div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
