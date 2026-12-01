package controller.user;

import java.io.IOException;

import bo.UserBO;
import controller.BaseController;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.User;
import model.dto.SessionUser;
import util.FlashUtil;
import util.RequestUtil;
import util.SessionUtil;

@WebServlet("/profile")
public class ProfileController extends BaseController {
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
            String fullName = RequestUtil.getString(request, "fullName");
            userBO.updateProfile(currentUser.getUserId(), fullName);
            currentUser.setFullName(fullName.trim());
            FlashUtil.set(request.getSession(true), "Đã cập nhật thông tin cá nhân.");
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
