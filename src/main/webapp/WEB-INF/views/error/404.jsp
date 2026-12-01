<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<section class="card empty-state">
    <h1>404 — Không tìm thấy trang</h1>
    <p>Đường dẫn bạn yêu cầu không tồn tại hoặc nội dung đã được chuyển đi.</p>
    <a class="btn" href="<c:url value='/home'/>">Về trang chủ</a>
</section>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
