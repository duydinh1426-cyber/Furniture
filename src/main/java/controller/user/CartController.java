package controller.user;

import java.io.IOException;
import java.util.List;

import bo.CartBO;
import controller.BaseController;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.dto.CartItemDTO;
import model.dto.SessionUser;
import util.FlashUtil;
import util.RequestUtil;
import util.SessionUtil;

@WebServlet(urlPatterns = {"/cart", "/cart/add", "/cart/update", "/cart/remove"})
public class CartController extends BaseController {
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

        int productId = RequestUtil.getInt(request, "productId", 0);
        try {
            switch (request.getServletPath()) {
                case "/cart/add" ->
                    cartBO.addToCart(user.getUserId(), productId, RequestUtil.getInt(request, "quantity", 0));
                case "/cart/update" ->
                    cartBO.updateQuantity(user.getUserId(), productId, RequestUtil.getInt(request, "quantity", 0));
                case "/cart/remove" ->
                    cartBO.remove(user.getUserId(), productId);
                default -> {
                    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    return;
                }
            }
            FlashUtil.set(request.getSession(true), "Đã cập nhật giỏ hàng.");
            redirect(request, response, "/cart");
        } catch (BusinessException e) {
            FlashUtil.set(request.getSession(true), e.getMessage());
            redirect(request, response, "/cart");
        }
    }
}
