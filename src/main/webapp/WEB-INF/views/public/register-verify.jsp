<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Xác nhận email — AN NHIEN"/>
    <jsp:param name="pageCss" value="/assets/css/pages/login.css"/>
</jsp:include>

<section class="login-hero" aria-label="Xác nhận email">
    <div class="login-hero-inner">
        <div class="login-card">
            <h1 class="login-title">Xác nhận email</h1>
            <p>Mã OTP đã được gửi đến <strong><c:out value="${email}"/></strong>.</p>

            <c:if test="${not empty error}">
                <div class="login-alert error" role="alert"><c:out value="${error}"/></div>
            </c:if>

            <form method="post" action="<c:url value='/register'/>">
                <input type="hidden" name="action" value="verify">
                <div class="login-field">
                    <label for="otp">Mã OTP</label>
                    <div class="login-input-wrap">
                        <input id="otp" name="otp" type="text" inputmode="numeric"
                               autocomplete="one-time-code" pattern="[0-9]{6}" maxlength="6" required>
                    </div>
                </div>
                <button class="login-submit-btn" type="submit">XÁC NHẬN</button>
            </form>

            <form method="post" action="<c:url value='/register'/>">
                <input type="hidden" name="action" value="resend">
                <button class="forgot-link" type="submit">Gửi lại mã OTP</button>
            </form>
            <p class="login-register-foot"><a href="<c:url value='/register'/>">Quay lại đăng ký</a></p>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
