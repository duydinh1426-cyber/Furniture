package controller;

import java.io.IOException;
import java.math.BigDecimal;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.bo.CartBO;
import model.bo.CategoryBO;
import model.dto.SessionUser;
import util.SessionUtil;

public abstract class BaseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CategoryBO categoryBO = new CategoryBO();
    private final CartBO cartBO = new CartBO();

    protected void prepareCommonAttributes(HttpServletRequest request) {
        request.setAttribute("categories", categoryBO.getActive());
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }

        String flashMessage = (String) session.getAttribute("flashMessage");
        session.removeAttribute("flashMessage");
        if (flashMessage != null) {
            request.setAttribute("flashMessage", flashMessage);
        }
        SessionUser currentUser = SessionUtil.getCurrentUser(session);
        if (currentUser != null) {
            session.setAttribute("cartCount", cartBO.countItems(currentUser.getUserId()));
        }
    }

    protected String getString(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    protected int getInt(HttpServletRequest request, String name, int defaultValue) {
        try {
            return Integer.parseInt(getString(request, name));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    protected BigDecimal getBigDecimal(HttpServletRequest request, String name) {
        try {
            return new BigDecimal(getString(request, name));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected int getPage(HttpServletRequest request) {
        return Math.max(1, getInt(request, "page", 1));
    }

    protected void setFlashMessage(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute("flashMessage", message);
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
