package controller;

import java.io.IOException;

import bo.CategoryBO;
import bo.CartBO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.SessionUser;
import util.FlashUtil;
import util.SessionUtil;

public abstract class BaseController extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CategoryBO categoryBO = new CategoryBO();
    private final CartBO cartBO = new CartBO();

    protected void prepareCommonAttributes(HttpServletRequest request) {
        request.setAttribute("categories", categoryBO.getActive());
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }

        String flashMessage = FlashUtil.pop(session);
        if (flashMessage != null) {
            request.setAttribute("flashMessage", flashMessage);
        }
        SessionUser currentUser = SessionUtil.getCurrentUser(session);
        if (currentUser != null) {
            session.setAttribute("cartCount", cartBO.countItems(currentUser.getUserId()));
        }
    }

    protected void forward(
            HttpServletRequest request,
            HttpServletResponse response,
            String view) throws ServletException, IOException {
        request.getRequestDispatcher(view).forward(request, response);
    }

    protected void redirect(
            HttpServletRequest request,
            HttpServletResponse response,
            String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }
}
