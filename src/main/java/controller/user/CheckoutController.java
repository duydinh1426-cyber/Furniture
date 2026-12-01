package controller.user;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import bo.CartBO;
import bo.OrderBO;
import controller.BaseController;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.CartItemDTO;
import model.dto.CheckoutForm;
import model.dto.SessionUser;
import util.FlashUtil;
import util.RequestUtil;
import util.SessionUtil;
import validator.CheckoutValidator;

@WebServlet("/checkout")
public class CheckoutController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final CartBO cartBO = new CartBO();
    private final OrderBO orderBO = new OrderBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionUser user = SessionUtil.getCurrentUser(request.getSession(false));
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        CheckoutForm form = new CheckoutForm();
        form.setReceiverName(user.getFullName());
        showCheckout(request, response, user.getUserId(), form, Map.of(), null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionUser user = SessionUtil.getCurrentUser(request.getSession(false));
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        CheckoutForm form = readForm(request);
        Map<String, String> errors = CheckoutValidator.validate(form);
        if (!errors.isEmpty()) {
            showCheckout(request, response, user.getUserId(), form, errors, null);
            return;
        }

        try {
            int orderId = orderBO.checkout(user.getUserId(), form);
            HttpSession session = request.getSession();
            session.setAttribute("cartCount", 0);
            FlashUtil.set(session, "Đặt hàng thành công.");
            redirect(request, response, "/orders/detail?id=" + orderId);
        } catch (BusinessException e) {
            showCheckout(request, response, user.getUserId(), form, Map.of(), e.getMessage());
        }
    }

    private CheckoutForm readForm(HttpServletRequest request) {
        CheckoutForm form = new CheckoutForm();
        form.setReceiverName(RequestUtil.getString(request, "receiverName"));
        form.setReceiverPhone(RequestUtil.getString(request, "receiverPhone"));
        form.setShippingAddress(RequestUtil.getString(request, "shippingAddress"));
        form.setNote(RequestUtil.getString(request, "note"));
        return form;
    }

    private void showCheckout(
            HttpServletRequest request,
            HttpServletResponse response,
            int userId,
            CheckoutForm form,
            Map<String, String> errors,
            String error) throws ServletException, IOException {
        List<CartItemDTO> items = cartBO.getCart(userId);
        BigDecimal total = cartBO.calcTotal(items);
        prepareCommonAttributes(request);
        request.setAttribute("items", items);
        request.setAttribute("total", total);
        request.setAttribute("form", form);
        request.setAttribute("errors", errors);
        if (error != null) {
            request.setAttribute("error", error);
        }
        forward(request, response, "/WEB-INF/views/user/checkout.jsp");
    }
}
