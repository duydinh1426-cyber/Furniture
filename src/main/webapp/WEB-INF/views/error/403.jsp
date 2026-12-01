<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<section class="card empty-state">
    <h1>403 — Không có quyền truy cập</h1>
    <p>Bạn không được phép xem nội dung này.</p>
    <a class="btn" href="<c:url value='/home'/>">Về trang chủ</a>
</section>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
