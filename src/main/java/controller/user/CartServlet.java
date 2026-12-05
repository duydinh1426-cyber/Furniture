package controller.user;

import java.io.IOException;
import java.util.List;

import controller.BaseServlet;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bo.CartBO;
import model.dto.CartItemDTO;
import model.dto.SessionUser;
import util.SessionUtil;

@WebServlet(urlPatterns = {"/cart", "/cart/add", "/cart/update", "/cart/remove"})
public class CartServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private final CartBO cartBO = new CartBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"/cart".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        SessionUser user = SessionUtil.getCurrentUser(request.getSession(false));
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        List<CartItemDTO> items = cartBO.getCart(user.getUserId());
        prepareCommonAttributes(request);
        request.setAttribute("items", items);
        request.setAttribute("total", cartBO.calcTotal(items));
        forward(request, response, "/WEB-INF/views/user/cart.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        SessionUser user = SessionUtil.getCurrentUser(request.getSession(false));
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        int productId = getInt(request, "productId", 0);
        try {
            switch (request.getServletPath()) {
                case "/cart/add" ->
                    cartBO.addToCart(user.getUserId(), productId, getInt(request, "quantity", 0));
                case "/cart/update" ->
                    cartBO.updateQuantity(user.getUserId(), productId, getInt(request, "quantity", 0));
                case "/cart/remove" ->
                    cartBO.remove(user.getUserId(), productId);
                default -> {
                    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    return;
                }
            }
            setFlashMessage(request, "Đã cập nhật giỏ hàng.");
            redirect(request, response, "/cart");
        } catch (BusinessException e) {
            setFlashMessage(request, e.getMessage());
            redirect(request, response, "/cart");
        }
    }
}
