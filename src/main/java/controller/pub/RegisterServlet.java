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
import model.bean.User;
import model.bo.UserBO;
import util.EmailUtil;
import util.OtpUtil;
import validator.UserValidator;

@WebServlet("/register")
public class RegisterServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private static final String PENDING_REGISTRATION = "pendingRegistration";
    private static final String OTP_PURPOSE = "registration";

    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User pendingRegistration = getPendingRegistration(request.getSession(false));
        if (pendingRegistration != null) {
            request.setAttribute("email", pendingRegistration.getEmail());
            prepareCommonAttributes(request);
            forward(request, response, "/WEB-INF/views/public/register-verify.jsp");
            return;
        }
        prepareCommonAttributes(request);
        forward(request, response, "/WEB-INF/views/public/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (getString(request, "action")) {
            case "verify" -> verifyRegistration(request, response);
            case "resend" -> resendOtp(request, response);
            default -> startRegistration(request, response);
        }
    }

    private void startRegistration(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User submittedForm = readForm(request);
        String confirmPassword = getString(request, "confirmPassword");
        Map<String, String> errors = UserValidator.validateRegister(submittedForm, confirmPassword);
        if (!errors.isEmpty()) {
            forwardWithErrors(request, response, safeForm(submittedForm), errors, null);
            return;
        }

        if (userBO.emailExists(submittedForm.getEmail())) {
            forwardWithErrors(
                    request,
                    response,
                    safeForm(submittedForm),
                    Map.of("email", "Email đã được sử dụng."),
                    null);
            return;
        }

        try {
            sendRegistrationOtp(submittedForm, request.getSession(true));
            redirect(request, response, "/register");
        } catch (MessagingException | IllegalStateException e) {
            forwardWithErrors(
                    request,
                    response,
                    safeForm(submittedForm),
                    Map.of(),
                    "Không gửi được OTP. " + e.getMessage());
        }
    }

    private void verifyRegistration(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User pendingRegistration = getPendingRegistration(session);
        if (pendingRegistration == null) {
            redirect(request, response, "/register");
            return;
        }

        if (!OtpUtil.verify(session, OTP_PURPOSE, getString(request, "otp"))) {
            showVerification(request, response, pendingRegistration,
                    "Mã OTP không đúng hoặc đã hết hạn. Bạn có thể gửi lại mã.");
            return;
        }

        try {
            userBO.register(pendingRegistration);
            clearPendingRegistration(session);
            setFlashMessage(request, "Đăng ký thành công. Vui lòng đăng nhập.");
            redirect(request, response, "/login");
        } catch (BusinessException e) {
            clearPendingRegistration(session);
            forwardWithErrors(
                    request,
                    response,
                    safeForm(pendingRegistration),
                    e.getField() == null ? Map.of() : Map.of(e.getField(), e.getMessage()),
                    e.getField() == null ? e.getMessage() : null);
        }
    }

    private void resendOtp(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User pendingRegistration = getPendingRegistration(session);
        if (pendingRegistration == null) {
            redirect(request, response, "/register");
            return;
        }

        try {
            sendRegistrationOtp(pendingRegistration, session);
            setFlashMessage(request, "Mã OTP mới đã được gửi.");
            redirect(request, response, "/register");
        } catch (MessagingException | IllegalStateException e) {
            showVerification(request, response, pendingRegistration,
                    "Không gửi được OTP. " + e.getMessage());
        }
    }

    private void sendRegistrationOtp(User user, HttpSession session) throws MessagingException {
        String otp = OtpUtil.generate();
        EmailUtil.sendOtp(user.getEmail(), otp, "xác nhận đăng ký tài khoản");
        session.setAttribute(PENDING_REGISTRATION, user);
        OtpUtil.store(session, OTP_PURPOSE, otp);
    }

    private User getPendingRegistration(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object pendingRegistration = session.getAttribute(PENDING_REGISTRATION);
        return pendingRegistration instanceof User user ? user : null;
    }

    private void clearPendingRegistration(HttpSession session) {
        session.removeAttribute(PENDING_REGISTRATION);
        OtpUtil.clear(session, OTP_PURPOSE);
    }

    private void showVerification(
            HttpServletRequest request,
            HttpServletResponse response,
            User pendingRegistration,
            String error) throws ServletException, IOException {
        request.setAttribute("email", pendingRegistration.getEmail());
        request.setAttribute("error", error);
        prepareCommonAttributes(request);
        forward(request, response, "/WEB-INF/views/public/register-verify.jsp");
    }

    private User readForm(HttpServletRequest request) {
        User form = new User();
        form.setFullName(getString(request, "fullName"));
        form.setEmail(getString(request, "email"));
        form.setPassword(getString(request, "password"));
        return form;
    }

    private User safeForm(User submittedForm) {
        User form = new User();
        form.setFullName(submittedForm.getFullName());
        form.setEmail(submittedForm.getEmail());
        return form;
    }

    private void forwardWithErrors(
            HttpServletRequest request,
            HttpServletResponse response,
            User form,
            Map<String, String> errors,
            String error) throws ServletException, IOException {
        request.setAttribute("form", form);
        request.setAttribute("errors", errors);
        if (error != null) {
            request.setAttribute("error", error);
        }
        prepareCommonAttributes(request);
        forward(request, response, "/WEB-INF/views/public/register.jsp");
    }
}
