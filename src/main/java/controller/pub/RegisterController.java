package controller.pub;

import java.io.IOException;
import java.util.Map;

import bo.UserBO;
import controller.BaseController;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.dto.RegisterForm;
import util.FlashUtil;
import util.RequestUtil;
import validator.UserValidator;

@WebServlet("/register")
public class RegisterController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        prepareCommonAttributes(request);
        forward(request, response, "/WEB-INF/views/public/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RegisterForm submittedForm = readForm(request);
        Map<String, String> errors = UserValidator.validateRegister(submittedForm);
        if (!errors.isEmpty()) {
            forwardWithErrors(request, response, safeForm(submittedForm), errors, null);
            return;
        }

        try {
            userBO.register(submittedForm);
            FlashUtil.set(request.getSession(true), "Đăng ký thành công. Vui lòng đăng nhập.");
            redirect(request, response, "/login");
        } catch (BusinessException e) {
            forwardWithErrors(
                    request,
                    response,
                    safeForm(submittedForm),
                    e.getField() == null ? Map.of() : Map.of(e.getField(), e.getMessage()),
                    e.getField() == null ? e.getMessage() : null);
        }
    }

    private RegisterForm readForm(HttpServletRequest request) {
        RegisterForm form = new RegisterForm();
        form.setFullName(RequestUtil.getString(request, "fullName"));
        form.setEmail(RequestUtil.getString(request, "email"));
        form.setPassword(RequestUtil.getString(request, "password"));
        form.setConfirmPassword(RequestUtil.getString(request, "confirmPassword"));
        return form;
    }

    private RegisterForm safeForm(RegisterForm submittedForm) {
        RegisterForm form = new RegisterForm();
        form.setFullName(submittedForm.getFullName());
        form.setEmail(submittedForm.getEmail());
        return form;
    }

    private void forwardWithErrors(
            HttpServletRequest request,
            HttpServletResponse response,
            RegisterForm form,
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
