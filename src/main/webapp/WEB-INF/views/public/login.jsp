<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<section class="card" style="max-width:520px;margin:0 auto">
    <h1>Đăng nhập</h1>
    <c:if test="${not empty error}">
        <div class="alert error" role="alert"><c:out value="${error}"/></div>
    </c:if>
    <form method="post" action="<c:url value='/login'/>">
        <div class="field">
            <label for="email">Email</label>
            <input id="email" name="email" type="email" autocomplete="email" required value='<c:out value="${email}"/>'>
            <c:if test="${not empty errors.email}"><small class="field-error"><c:out value="${errors.email}"/></small></c:if>
        </div>
        <div class="field">
            <label for="password">Mật khẩu</label>
            <input id="password" name="password" type="password" autocomplete="current-password" required>
            <c:if test="${not empty errors.password}"><small class="field-error"><c:out value="${errors.password}"/></small></c:if>
        </div>
        <button type="submit">Đăng nhập</button>
    </form>
    <p>Chưa có tài khoản? <a href="<c:url value='/register'/>">Đăng ký</a></p>
</section>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
