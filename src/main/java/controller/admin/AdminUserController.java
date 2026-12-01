package controller.admin;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import bo.UserBO;
import controller.BaseController;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.User;
import model.constraint.UserStatus;
import model.dto.SessionUser;
import util.FlashUtil;
import util.RequestUtil;
import util.SessionUtil;

@WebServlet(urlPatterns = {"/admin/users", "/admin/users/status"})
public class AdminUserController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"/admin/users".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        List<User> users = userBO.getAllUsers();
        prepareCommonAttributes(request);
        request.setAttribute("users", users);
        request.setAttribute("statusList", UserStatus.values());
        forward(request, response, "/WEB-INF/views/admin/user-list.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!"/admin/users/status".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        SessionUser actor = SessionUtil.getCurrentUser(request.getSession(false));
        int targetUserId = RequestUtil.getInt(request, "userId", 0);
        UserStatus status = parseStatus(request.getParameter("status"));
        if (actor == null || targetUserId <= 0 || status == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            if (actor.getUserId() == targetUserId && status == UserStatus.LOCKED) {
                throw new BusinessException("Không thể khóa tài khoản đang đăng nhập.");
            }
            userBO.changeStatus(targetUserId, status);
            FlashUtil.set(request.getSession(true), "Đã cập nhật trạng thái tài khoản.");
        } catch (BusinessException e) {
            FlashUtil.set(request.getSession(true), e.getMessage());
        }
        redirect(request, response, "/admin/users");
    }

    private UserStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return UserStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
