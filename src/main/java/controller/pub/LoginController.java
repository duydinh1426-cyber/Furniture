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
import jakarta.servlet.http.HttpSession;
import model.constraint.Role;
import model.dto.SessionUser;
import util.RequestUtil;
import util.SessionUtil;
import validator.UserValidator;

@WebServlet("/login")
public class LoginController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        prepareCommonAttributes(request);
        forward(request, response, "/WEB-INF/views/public/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = RequestUtil.getString(request, "email");
        String password = RequestUtil.getString(request, "password");
        Map<String, String> errors = UserValidator.validateLogin(email, password);
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("email", email);
            prepareCommonAttributes(request);
            forward(request, response, "/WEB-INF/views/public/login.jsp");
            return;
        }

        try {
            SessionUser user = userBO.login(email, password);
            SessionUtil.login(request, user);
            redirectAfterLogin(request, response, user);
        } catch (BusinessException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("email", email);
            prepareCommonAttributes(request);
            forward(request, response, "/WEB-INF/views/public/login.jsp");
        }
    }

    private void redirectAfterLogin(
            HttpServletRequest request,
            HttpServletResponse response,
            SessionUser user) throws IOException {
        HttpSession session = request.getSession(false);
        Object redirectAfterLogin = session.getAttribute("redirectAfterLogin");
        session.removeAttribute("redirectAfterLogin");

        if (redirectAfterLogin instanceof String path
                && path.startsWith("/")
                && !path.startsWith("//")
                && !path.contains("\r")
                && !path.contains("\n")) {
            response.sendRedirect(request.getContextPath() + path);
            return;
        }

        String defaultPath = user.getRole() == Role.ADMIN ? "/admin/dashboard" : "/home";
        redirect(request, response, defaultPath);
    }
}
