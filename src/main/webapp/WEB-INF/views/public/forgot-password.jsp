<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Quên mật khẩu — AN NHIEN"/>
    <jsp:param name="pageCss" value="/assets/css/pages/login.css"/>
</jsp:include>

<section class="login-hero" aria-label="Khôi phục mật khẩu">
    <div class="login-hero-inner">
        <div class="login-card">
            <h1 class="login-title">Quên mật khẩu</h1>

            <c:if test="${not empty error}">
                <div class="login-alert error" role="alert"><c:out value="${error}"/></div>
            </c:if>

            <c:choose>
                <c:when test="${resetStep}">
                    <p>Nhập OTP đã gửi đến <strong><c:out value="${email}"/></strong> và đặt mật khẩu mới.</p>
                    <form method="post" action="<c:url value='/forgot-password'/>">
                        <input type="hidden" name="action" value="verify">
                        <div class="login-field">
                            <label for="otp">Mã OTP</label>
                            <div class="login-input-wrap">
                                <input id="otp" name="otp" type="text" inputmode="numeric"
                                       autocomplete="one-time-code" pattern="[0-9]{6}" maxlength="6" required>
                            </div>
                        </div>
                        <div class="login-field ${not empty errors.password ? 'has-error' : ''}">
                            <label for="password">Mật khẩu mới</label>
                            <div class="login-input-wrap">
                                <input id="password" name="password" type="password"
                                       autocomplete="new-password" minlength="6" required>
                            </div>
                            <small class="login-field-error"><c:out value="${errors.password}"/></small>
                        </div>
                        <div class="login-field ${not empty errors.confirmPassword ? 'has-error' : ''}">
                            <label for="confirmPassword">Nhập lại mật khẩu</label>
                            <div class="login-input-wrap">
                                <input id="confirmPassword" name="confirmPassword" type="password"
                                       autocomplete="new-password" minlength="6" required>
                            </div>
                            <small class="login-field-error"><c:out value="${errors.confirmPassword}"/></small>
                        </div>
                        <button class="login-submit-btn" type="submit">ĐỔI MẬT KHẨU</button>
                    </form>
                    <form method="post" action="<c:url value='/forgot-password'/>">
                        <input type="hidden" name="action" value="resend">
                        <button class="forgot-link" type="submit">Gửi lại mã OTP</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <form method="post" action="<c:url value='/forgot-password'/>">
                        <input type="hidden" name="action" value="send">
                        <div class="login-field ${not empty errors.email ? 'has-error' : ''}">
                            <label for="email">Email tài khoản</label>
                            <div class="login-input-wrap">
                                <input id="email" name="email" type="email" autocomplete="email"
                                       value="<c:out value='${email}'/>" required>
                            </div>
                            <small class="login-field-error"><c:out value="${errors.email}"/></small>
                        </div>
                        <button class="login-submit-btn" type="submit">GỬI MÃ OTP</button>
                    </form>
                </c:otherwise>
            </c:choose>

            <p class="login-register-foot"><a href="<c:url value='/login'/>">Quay lại đăng nhập</a></p>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
