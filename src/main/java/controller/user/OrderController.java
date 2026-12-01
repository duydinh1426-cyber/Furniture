package controller.user;

import java.io.IOException;

import bo.OrderBO;
import controller.BaseController;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.Order;
import model.dto.SessionUser;
import util.FlashUtil;
import util.RequestUtil;
import util.SessionUtil;

@WebServlet(urlPatterns = {"/orders", "/orders/detail", "/orders/cancel"})
public class OrderController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final OrderBO orderBO = new OrderBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionUser user = SessionUtil.getCurrentUser(request.getSession(false));
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String path = request.getServletPath();
        if ("/orders".equals(path)) {
            prepareCommonAttributes(request);
            request.setAttribute("orders", orderBO.getMyOrders(user.getUserId()));
            forward(request, response, "/WEB-INF/views/user/order-list.jsp");
            return;
        }
        if (!"/orders/detail".equals(path)) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        int orderId = RequestUtil.getInt(request, "id", 0);
        if (orderId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            Order order = orderBO.getMyOrderDetail(user.getUserId(), orderId);
            prepareCommonAttributes(request);
            request.setAttribute("order", order);
            forward(request, response, "/WEB-INF/views/user/order-detail.jsp");
        } catch (BusinessException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!"/orders/cancel".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        SessionUser user = SessionUtil.getCurrentUser(request.getSession(false));
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        int orderId = RequestUtil.getInt(request, "id", 0);
        try {
            if (orderId <= 0) {
                throw new BusinessException("orderId", "Mã đơn hàng không hợp lệ.");
            }
            orderBO.cancelMyOrder(user.getUserId(), orderId);
            FlashUtil.set(request.getSession(true), "Đã hủy đơn hàng.");
        } catch (BusinessException e) {
            FlashUtil.set(request.getSession(true), e.getMessage());
        }
        redirect(request, response, "/orders");
    }
}
