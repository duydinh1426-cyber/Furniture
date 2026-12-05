package controller.pub;

import java.io.IOException;
import java.util.Map;

import controller.BaseServlet;
import exception.BusinessException;
import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.bo.UserBO;
import util.EmailUtil;
import util.OtpUtil;
import validator.UserValidator;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private static final String PENDING_EMAIL = "pendingPasswordResetEmail";
    private static final String OTP_PURPOSE = "password-reset";

    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String email = session == null ? null : (String) session.getAttribute(PENDING_EMAIL);
        showForm(request, response, email, Map.of(), null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (getString(request, "action")) {
            case "verify" -> resetPassword(request, response);
            case "resend" -> resendOtp(request, response);
            default -> sendOtp(request, response, getString(request, "email"));
        }
    }

    private void sendOtp(HttpServletRequest request, HttpServletResponse response, String email)
            throws ServletException, IOException {
        if (email.isBlank()) {
            showForm(request, response, email, Map.of("email", "Vui lòng nhập email."), null);
            return;
        }
        if (!userBO.emailExists(email)) {
            showForm(request, response, email, Map.of("email", "Email chưa được đăng ký."), null);
            return;
        }

        HttpSession session = request.getSession(true);
        try {
            sendResetOtp(email, session);
            setFlashMessage(request, "Mã OTP đã được gửi đến email của bạn.");
            redirect(request, response, "/forgot-password");
        } catch (MessagingException | IllegalStateException e) {
            showForm(request, response, email, Map.of(), "Không gửi được OTP. " + e.getMessage());
        }
    }

    private void resendOtp(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String email = session == null ? null : (String) session.getAttribute(PENDING_EMAIL);
        if (email == null) {
            redirect(request, response, "/forgot-password");
            return;
        }
        sendOtp(request, response, email);
    }

    private void sendResetOtp(String email, HttpSession session) throws MessagingException {
        String otp = OtpUtil.generate();
        EmailUtil.sendOtp(email, otp, "khôi phục mật khẩu");
        session.setAttribute(PENDING_EMAIL, email);
        OtpUtil.store(session, OTP_PURPOSE, otp);
    }

    private void resetPassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String email = session == null ? null : (String) session.getAttribute(PENDING_EMAIL);
        if (session == null || email == null) {
            redirect(request, response, "/forgot-password");
            return;
        }

        if (!OtpUtil.verify(session, OTP_PURPOSE, getString(request, "otp"))) {
            showForm(request, response, email, Map.of(),
                    "Mã OTP không đúng hoặc đã hết hạn. Bạn có thể gửi lại mã.");
            return;
        }

        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        Map<String, String> errors = UserValidator.validatePasswordReset(password, confirmPassword);
        if (!errors.isEmpty()) {
            showForm(request, response, email, errors, null);
            return;
        }

        try {
            userBO.resetPassword(email, password);
            session.removeAttribute(PENDING_EMAIL);
            OtpUtil.clear(session, OTP_PURPOSE);
            setFlashMessage(request, "Mật khẩu đã được đổi. Vui lòng đăng nhập.");
            redirect(request, response, "/login");
        } catch (BusinessException e) {
            showForm(
                    request,
                    response,
                    email,
                    e.getField() == null ? Map.of() : Map.of(e.getField(), e.getMessage()),
                    e.getField() == null ? e.getMessage() : null);
        }
    }

    private void showForm(
            HttpServletRequest request,
            HttpServletResponse response,
            String email,
            Map<String, String> errors,
            String error) throws ServletException, IOException {
        request.setAttribute("email", email);
        request.setAttribute("resetStep", email != null);
        request.setAttribute("errors", errors);
        if (error != null) {
            request.setAttribute("error", error);
        }
        prepareCommonAttributes(request);
        forward(request, response, "/WEB-INF/views/public/forgot-password.jsp");
    }
}
