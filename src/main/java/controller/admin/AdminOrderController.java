package controller.admin;

import java.io.IOException;
import java.util.Locale;

import bo.OrderBO;
import controller.BaseController;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.Order;
import model.constraint.OrderStatus;
import model.dto.PageResult;
import util.FlashUtil;
import util.RequestUtil;

@WebServlet(urlPatterns = {
        "/admin/orders",
        "/admin/orders/detail",
        "/admin/orders/status"
})
public class AdminOrderController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final OrderBO orderBO = new OrderBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/admin/orders".equals(request.getServletPath())) {
            showList(request, response);
        } else if ("/admin/orders/detail".equals(request.getServletPath())) {
            showDetail(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!"/admin/orders/status".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        int orderId = RequestUtil.getInt(request, "id", 0);
        OrderStatus nextStatus = parseStatus(request.getParameter("nextStatus"));
        if (orderId <= 0 || nextStatus == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            orderBO.updateStatus(orderId, nextStatus);
            FlashUtil.set(request.getSession(true), "Đã cập nhật trạng thái đơn hàng.");
        } catch (BusinessException e) {
            FlashUtil.set(request.getSession(true), e.getMessage());
        }
        redirect(request, response, "/admin/orders/detail?id=" + orderId);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        OrderStatus status = parseStatus(request.getParameter("status"));
        if (request.getParameter("status") != null
                && !request.getParameter("status").isBlank()
                && status == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        int page = RequestUtil.getPage(request);
        PageResult<Order> result;
        try {
            result = orderBO.getAllOrders(status, page);
        } catch (BusinessException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        prepareCommonAttributes(request);
        request.setAttribute("result", result);
        request.setAttribute("status", status);
        request.setAttribute("statusList", OrderStatus.values());
        forward(request, response, "/WEB-INF/views/admin/order-list.jsp");
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int orderId = RequestUtil.getInt(request, "id", 0);
        if (orderId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            Order order = orderBO.getOrderForAdmin(orderId);
            prepareCommonAttributes(request);
            request.setAttribute("order", order);
            request.setAttribute("nextStatuses", nextStatuses(order.getOrderStatus()));
            forward(request, response, "/WEB-INF/views/admin/order-detail.jsp");
        } catch (BusinessException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private OrderStatus[] nextStatuses(OrderStatus current) {
        if (current == OrderStatus.PENDING) {
            return new OrderStatus[] {OrderStatus.SHIPPING, OrderStatus.CANCELLED};
        }
        if (current == OrderStatus.SHIPPING) {
            return new OrderStatus[] {OrderStatus.COMPLETED, OrderStatus.CANCELLED};
        }
        return new OrderStatus[0];
    }

    private OrderStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return OrderStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
