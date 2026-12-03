<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đăng ký — AN NHIEN"/>
    <jsp:param name="pageCss" value="/assets/css/pages/login.css"/>
</jsp:include>

<section class="login-hero" aria-label="Đăng ký tài khoản">
    <div class="login-hero-inner">
        <div class="login-card login-card--register">
            <h1 class="login-title">Đăng ký</h1>

            <c:if test="${not empty error}">
                <div class="login-alert error" role="alert">
                    <span><c:out value="${error}"/></span>
                </div>
            </c:if>

            <div id="helper-notice" class="login-alert info hidden" role="status" aria-live="polite"></div>

            <form id="register-form" method="post" action="<c:url value='/register'/>" novalidate>
                <div class="login-field ${not empty errors.fullName ? 'has-error' : ''}">
                    <label for="fullName">Họ và tên</label>
                    <div class="login-input-wrap">
                        <input id="fullName"
                               name="fullName"
                               type="text"
                               autocomplete="name"
                               placeholder="Nguyễn Văn A"
                               required
                               aria-invalid="${not empty errors.fullName ? 'true' : 'false'}"
                               value="<c:out value='${form.fullName}'/>">
                    </div>
                    <small id="fullName-error" class="login-field-error"><c:out value="${errors.fullName}"/></small>
                </div>

                <div class="login-field ${not empty errors.email ? 'has-error' : ''}">
                    <label for="email">Email</label>
                    <div class="login-input-wrap">
                        <input id="email"
                               name="email"
                               type="email"
                               inputmode="email"
                               autocomplete="email"
                               placeholder="abc@gmail.com"
                               required
                               aria-invalid="${not empty errors.email ? 'true' : 'false'}"
                               value="<c:out value='${form.email}'/>">
                    </div>
                    <small id="email-error" class="login-field-error"><c:out value="${errors.email}"/></small>
                </div>

                <div class="login-field ${not empty errors.password ? 'has-error' : ''}">
                    <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;">
                        <label for="password">Mật khẩu</label>
                        <span id="caps-badge" class="caps-badge" aria-live="polite">Caps Lock đang bật</span>
                    </div>
                    <div class="login-input-wrap">
                        <input id="password"
                               name="password"
                               type="password"
                               class="has-eye"
                               autocomplete="new-password"
                               placeholder="Ít nhất 6 ký tự"
                               required
                               aria-invalid="${not empty errors.password ? 'true' : 'false'}">
                        <button type="button"
                                class="login-eye-btn"
                                data-target="password"
                                aria-label="Hiện mật khẩu"
                                aria-pressed="false"
                                title="Hiện / Ẩn mật khẩu">
                            <svg class="icon-eye" width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                <path d="M12 5C6.5 5 2 9.5 1 12c1 2.5 5.5 7 11 7s10-4.5 11-7c-1-2.5-5.5-7-11-7zm0 11.5A4.5 4.5 0 1 1 12 7.5a4.5 4.5 0 0 1 0 9zm0-7a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5z"/>
                            </svg>
                            <svg class="icon-eye-off" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" style="display:none">
                                <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24"/>
                                <path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68"/>
                                <path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3.5 7 10 7a9.74 9.74 0 0 0 5.39-1.61"/>
                                <line x1="2" y1="2" x2="22" y2="22"/>
                            </svg>
                        </button>
                    </div>
                    <small id="password-error" class="login-field-error"><c:out value="${errors.password}"/></small>
                </div>

                <div class="login-field ${not empty errors.confirmPassword ? 'has-error' : ''}">
                    <label for="confirmPassword">Nhập lại mật khẩu</label>
                    <div class="login-input-wrap">
                        <input id="confirmPassword"
                               name="confirmPassword"
                               type="password"
                               class="has-eye"
                               autocomplete="new-password"
                               placeholder="Nhập lại mật khẩu"
                               required
                               aria-invalid="${not empty errors.confirmPassword ? 'true' : 'false'}">
                        <button type="button"
                                class="login-eye-btn"
                                data-target="confirmPassword"
                                aria-label="Hiện mật khẩu"
                                aria-pressed="false"
                                title="Hiện / Ẩn mật khẩu">
                            <svg class="icon-eye" width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                <path d="M12 5C6.5 5 2 9.5 1 12c1 2.5 5.5 7 11 7s10-4.5 11-7c-1-2.5-5.5-7-11-7zm0 11.5A4.5 4.5 0 1 1 12 7.5a4.5 4.5 0 0 1 0 9zm0-7a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5z"/>
                            </svg>
                            <svg class="icon-eye-off" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" style="display:none">
                                <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24"/>
                                <path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68"/>
                                <path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3.5 7 10 7a9.74 9.74 0 0 0 5.39-1.61"/>
                                <line x1="2" y1="2" x2="22" y2="22"/>
                            </svg>
                        </button>
                    </div>
                    <small id="confirmPassword-error" class="login-field-error"><c:out value="${errors.confirmPassword}"/></small>
                </div>

                <button id="submit-btn" class="login-submit-btn" type="submit">ĐĂNG KÝ</button>
            </form>

            <div class="login-or">hoặc</div>

            <div class="social-login-list">
                <button type="button" class="social-btn" data-provider="Facebook">
                    <span class="social-icon" aria-hidden="true">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="#1877F2">
                            <path d="M24 12.073C24 5.405 18.627 0 12 0S0 5.405 0 12.073C0 18.1 4.388 23.094 10.125 24v-8.437H7.078v-3.49h3.047V9.412c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.268h3.328l-.532 3.49h-2.796V24C19.612 23.094 24 18.1 24 12.073z"/>
                        </svg>
                    </span>
                    Đăng ký qua Facebook
                </button>
                <button type="button" class="social-btn" data-provider="Google">
                    <span class="social-icon" aria-hidden="true">
                        <svg width="19" height="19" viewBox="0 0 24 24">
                            <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
                            <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
                            <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"/>
                            <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
                        </svg>
                    </span>
                    Đăng ký qua Google
                </button>
            </div>

            <p class="login-register-foot">
                Đã có tài khoản? <a href="<c:url value='/login'/>">Đăng nhập tại đây!</a>
            </p>
        </div>
    </div>
</section>

<script src="<c:url value='/assets/js/register.js'/>?v=20261203g"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
