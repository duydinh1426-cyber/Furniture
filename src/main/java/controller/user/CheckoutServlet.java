package controller.user;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import controller.BaseServlet;
import exception.BusinessException;
import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.bean.Order;
import model.bo.CartBO;
import model.bo.OrderBO;
import model.dto.CartItemDTO;
import model.dto.SessionUser;
import util.EmailUtil;
import util.SessionUtil;
import validator.CheckoutValidator;

@WebServlet("/checkout")
public class CheckoutServlet extends BaseServlet {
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
        Order form = new Order();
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

        Order form = readForm(request);
        Map<String, String> errors = CheckoutValidator.validate(form);
        if (!errors.isEmpty()) {
            showCheckout(request, response, user.getUserId(), form, errors, null);
            return;
        }

        try {
            Order order = orderBO.checkout(user.getUserId(), form);
            HttpSession session = request.getSession();
            session.setAttribute("cartCount", 0);
            String flashMessage = "Đặt hàng thành công.";
            try {
                EmailUtil.sendOrderConfirmation(user.getEmail(), order);
                flashMessage += " Email xác nhận đã được gửi.";
            } catch (MessagingException | IllegalStateException e) {
                e.printStackTrace();
                flashMessage += " Tuy nhiên, chưa gửi được email xác nhận.";
            }
            session.setAttribute("flashMessage", flashMessage);
            redirect(request, response, "/orders/detail?id=" + order.getOrderId());
        } catch (BusinessException e) {
            showCheckout(request, response, user.getUserId(), form, Map.of(), e.getMessage());
        }
    }

    private Order readForm(HttpServletRequest request) {
        Order form = new Order();
        form.setReceiverName(getString(request, "receiverName"));
        form.setReceiverPhone(getString(request, "receiverPhone"));
        form.setShippingAddress(getString(request, "shippingAddress"));
        form.setNote(getString(request, "note"));
        return form;
    }

    private void showCheckout(
            HttpServletRequest request,
            HttpServletResponse response,
            int userId,
            Order form,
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
