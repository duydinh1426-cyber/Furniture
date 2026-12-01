<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<section class="card empty-state">
    <h1>500 — Đã xảy ra lỗi</h1>
    <p>Hệ thống chưa thể xử lý yêu cầu. Vui lòng thử lại sau.</p>
    <a class="btn" href="<c:url value='/home'/>">Về trang chủ</a>
</section>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
