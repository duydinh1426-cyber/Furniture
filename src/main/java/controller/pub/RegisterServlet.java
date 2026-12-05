package controller.pub;

import java.io.IOException;
import java.util.Map;

import controller.BaseServlet;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.User;
import model.bo.UserBO;
import validator.UserValidator;

@WebServlet("/register")
public class RegisterServlet extends BaseServlet {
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
        User submittedForm = readForm(request);
        String confirmPassword = getString(request, "confirmPassword");
        Map<String, String> errors = UserValidator.validateRegister(submittedForm, confirmPassword);
        if (!errors.isEmpty()) {
            forwardWithErrors(request, response, safeForm(submittedForm), errors, null);
            return;
        }

        try {
            userBO.register(submittedForm);
            setFlashMessage(request, "Đăng ký thành công. Vui lòng đăng nhập.");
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
