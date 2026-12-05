package controller.user;

import java.io.IOException;

import controller.BaseServlet;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.User;
import model.bo.UserBO;
import model.dto.SessionUser;
import util.SessionUtil;

@WebServlet("/profile")
public class ProfileServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionUser currentUser = SessionUtil.getCurrentUser(request.getSession(false));
        if (currentUser == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        try {
            showProfile(request, response, userBO.getProfile(currentUser.getUserId()), null);
        } catch (BusinessException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionUser currentUser = SessionUtil.getCurrentUser(request.getSession(false));
        if (currentUser == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        try {
            String fullName = getString(request, "fullName");
            userBO.updateProfile(currentUser.getUserId(), fullName);
            currentUser.setFullName(fullName.trim());
            setFlashMessage(request, "Đã cập nhật thông tin cá nhân.");
            redirect(request, response, "/profile");
        } catch (BusinessException e) {
            try {
                showProfile(request, response, userBO.getProfile(currentUser.getUserId()), e.getMessage());
            } catch (BusinessException missingUser) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        }
    }

    private void showProfile(
            HttpServletRequest request,
            HttpServletResponse response,
            User user,
            String error) throws ServletException, IOException {
        prepareCommonAttributes(request);
        request.setAttribute("user", user);
        if (error != null) {
            request.setAttribute("error", error);
        }
        forward(request, response, "/WEB-INF/views/user/profile.jsp");
    }
}
