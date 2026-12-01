<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<section class="card" style="max-width:620px">
    <h1>Thông tin cá nhân</h1>
    <c:if test="${not empty error}">
        <div class="alert error" role="alert"><c:out value="${error}"/></div>
    </c:if>
    <form method="post" action="<c:url value='/profile'/>">
        <div class="field">
            <label for="fullName">Họ và tên</label>
            <input id="fullName" name="fullName" required value='<c:out value="${user.fullName}"/>'>
        </div>
        <div class="field">
            <label for="email">Email</label>
            <input id="email" type="email" readonly value='<c:out value="${user.email}"/>'>
        </div>
        <div class="field">
            <label>Ngày tạo tài khoản</label>
            <p><c:out value="${user.createdAt}"/></p>
        </div>
        <button type="submit">Lưu thay đổi</button>
    </form>
</section>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
