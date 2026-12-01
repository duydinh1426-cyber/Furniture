<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<section class="card" style="max-width:620px;margin:0 auto">
    <h1>Tạo tài khoản</h1>
    <c:if test="${not empty error}">
        <div class="alert error" role="alert"><c:out value="${error}"/></div>
    </c:if>
    <form method="post" action="<c:url value='/register'/>">
        <div class="field">
            <label for="fullName">Họ và tên</label>
            <input id="fullName" name="fullName" autocomplete="name" required value='<c:out value="${form.fullName}"/>'>
            <c:if test="${not empty errors.fullName}"><small class="field-error"><c:out value="${errors.fullName}"/></small></c:if>
        </div>
        <div class="field">
            <label for="email">Email</label>
            <input id="email" name="email" type="email" autocomplete="email" required value='<c:out value="${form.email}"/>'>
            <c:if test="${not empty errors.email}"><small class="field-error"><c:out value="${errors.email}"/></small></c:if>
        </div>
        <div class="field">
            <label for="password">Mật khẩu</label>
            <input id="password" name="password" type="password" autocomplete="new-password" required>
            <c:if test="${not empty errors.password}"><small class="field-error"><c:out value="${errors.password}"/></small></c:if>
        </div>
        <div class="field">
            <label for="confirmPassword">Nhập lại mật khẩu</label>
            <input id="confirmPassword" name="confirmPassword" type="password" autocomplete="new-password" required>
            <c:if test="${not empty errors.confirmPassword}"><small class="field-error"><c:out value="${errors.confirmPassword}"/></small></c:if>
        </div>
        <button type="submit">Đăng ký</button>
    </form>
    <p>Đã có tài khoản? <a href="<c:url value='/login'/>">Đăng nhập</a></p>
</section>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
