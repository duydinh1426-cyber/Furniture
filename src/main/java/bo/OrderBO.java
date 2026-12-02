package bo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import exception.BusinessException;
import exception.DataAccessException;
import model.bean.Cart;
import model.bean.Order;
import model.bean.OrderDetail;
import model.bean.Product;
import model.constraint.OrderStatus;
import model.dao.CartDAO;
import model.dao.OrderDAO;
import model.dao.ProductDAO;
import model.dto.CartItemDTO;
import model.dto.CheckoutForm;
import model.dto.DashboardStats;
import model.dto.PageResult;
import util.DBConnection;

public class OrderBO {
    private static final int ADMIN_PAGE_SIZE = 10;

    private final OrderDAO orderDAO;
    private final CartDAO cartDAO;
    private final ProductDAO productDAO;

    public OrderBO() {
        this(new OrderDAO(), new CartDAO(), new ProductDAO());
    }

    public OrderBO(OrderDAO orderDAO, CartDAO cartDAO, ProductDAO productDAO) {
        this.orderDAO = Objects.requireNonNull(orderDAO, "orderDAO must not be null");
        this.cartDAO = Objects.requireNonNull(cartDAO, "cartDAO must not be null");
        this.productDAO = Objects.requireNonNull(productDAO, "productDAO must not be null");
    }

    public int checkout(int userId, CheckoutForm form) throws BusinessException {
        if (form == null) {
            throw new BusinessException("form", "Thông tin thanh toán không hợp lệ.");
        }
        Cart cart = cartDAO.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Giỏ hàng trống."));
        List<CartItemDTO> items = cartDAO.findItems(cart.getCartId());
        if (items.isEmpty()) {
            throw new BusinessException("Giỏ hàng trống.");
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Order order = createOrder(userId, form, items, connection);
                int orderId = orderDAO.insert(connection, order);
                orderDAO.insertDetails(connection, orderId, order.getDetails());
                cartDAO.clear(connection, cart.getCartId());
                connection.commit();
                return orderId;
            } catch (BusinessException e) {
                rollbackQuietly(connection, e);
                throw e;
            } catch (DataAccessException e) {
                rollbackQuietly(connection, e);
                throw e;
            } catch (SQLException e) {
                rollbackQuietly(connection, e);
                throw new DataAccessException("Unable to complete checkout transaction.", e);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to open checkout transaction.", e);
        }
    }

    public List<Order> getMyOrders(int userId) {
        return orderDAO.findByUserId(userId);
    }

    public Order getMyOrderDetail(int userId, int orderId) throws BusinessException {
        Order order = requireOrder(orderId);
        if (order.getUserId() != userId) {
            throw new BusinessException("Không tìm thấy đơn hàng.");
        }
        order.setDetails(orderDAO.findDetails(orderId));
        return order;
    }

    public void cancelMyOrder(int userId, int orderId) throws BusinessException {
        Order order = orderDAO.findById(orderId)
                .filter(candidate -> candidate.getUserId() == userId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn hàng."));
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new BusinessException("Chỉ hủy được đơn hàng đang chờ xử lý.");
        }
        transitionOrder(
                order.getOrderId(),
                OrderStatus.PENDING,
                OrderStatus.CANCELLED,
                orderDAO.findDetails(orderId));
    }

    public PageResult<Order> getAllOrders(OrderStatus status, int page) throws BusinessException {
        validatePage(page);
        return orderDAO.findAll(status, page, ADMIN_PAGE_SIZE);
    }

    public Order getOrderForAdmin(int orderId) throws BusinessException {
        Order order = requireOrder(orderId);
        order.setDetails(orderDAO.findDetails(orderId));
        return order;
    }

    public void updateStatus(int orderId, OrderStatus next) throws BusinessException {
        if (next == null) {
            throw new BusinessException("orderStatus", "Trạng thái đơn hàng không hợp lệ.");
        }
        Order order = requireOrder(orderId);
        OrderStatus current = order.getOrderStatus();
        if (!isAllowedTransition(current, next)) {
            throw new BusinessException("Không thể chuyển trạng thái đơn hàng.");
        }
        List<OrderDetail> details = next == OrderStatus.CANCELLED
                ? orderDAO.findDetails(orderId)
                : List.of();
        transitionOrder(orderId, current, next, details);
    }

    public DashboardStats getStats() {
        return orderDAO.getStats();
    }

    private Order createOrder(
            int userId,
            CheckoutForm form,
            List<CartItemDTO> items,
            Connection connection) throws BusinessException {
        BigDecimal total = BigDecimal.ZERO;
        List<OrderDetail> details = new ArrayList<>(items.size());

        for (CartItemDTO item : items) {
            Product product = productDAO.findById(item.getProductId())
                    .orElseThrow(() -> new BusinessException(
                            "Sản phẩm " + item.getProductName() + " không còn kinh doanh."));
            if (!"ACTIVE".equals(product.getStatus())) {
                throw new BusinessException("Sản phẩm " + product.getProductName() + " không còn kinh doanh.");
            }
            if (item.getQuantity() <= 0) {
                throw new BusinessException("Giỏ hàng có số lượng sản phẩm không hợp lệ.");
            }
            if (!productDAO.decreaseStock(connection, product.getProductId(), item.getQuantity())) {
                throw new BusinessException(
                        "Sản phẩm " + product.getProductName() + " chỉ còn "
                                + product.getStockQuantity() + " sản phẩm.");
            }

            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            OrderDetail detail = new OrderDetail();
            detail.setProductId(product.getProductId());
            detail.setProductName(product.getProductName());
            detail.setUnitPrice(product.getPrice());
            detail.setQuantity(item.getQuantity());
            detail.setSubtotal(subtotal);
            details.add(detail);
            total = total.add(subtotal);
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setReceiverName(form.getReceiverName());
        order.setReceiverPhone(form.getReceiverPhone());
        order.setShippingAddress(form.getShippingAddress());
        order.setNote(form.getNote());
        order.setTotalAmount(total);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setDetails(details);
        return order;
    }

    private void transitionOrder(
            int orderId,
            OrderStatus expectedStatus,
            OrderStatus nextStatus,
            List<OrderDetail> details) throws BusinessException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!orderDAO.updateStatus(connection, orderId, expectedStatus, nextStatus)) {
                    throw new BusinessException("Trạng thái đơn hàng đã thay đổi, vui lòng tải lại trang.");
                }
                if (nextStatus == OrderStatus.CANCELLED) {
                    restoreStock(connection, details);
                }
                connection.commit();
            } catch (BusinessException e) {
                rollbackQuietly(connection, e);
                throw e;
            } catch (DataAccessException e) {
                rollbackQuietly(connection, e);
                throw e;
            } catch (SQLException e) {
                rollbackQuietly(connection, e);
                throw new DataAccessException("Unable to update order transaction.", e);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to open order transaction.", e);
        }
    }

    private void restoreStock(Connection connection, List<OrderDetail> details) {
        for (OrderDetail detail : details) {
            if (!productDAO.increaseStock(connection, detail.getProductId(), detail.getQuantity())) {
                throw new DataAccessException(
                        "Unable to restore stock for product ID " + detail.getProductId() + ".");
            }
        }
    }

    private Order requireOrder(int orderId) throws BusinessException {
        return orderDAO.findById(orderId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn hàng."));
    }

    private boolean isAllowedTransition(OrderStatus current, OrderStatus next) {
        if (current == OrderStatus.PENDING) {
            return next == OrderStatus.SHIPPING || next == OrderStatus.CANCELLED;
        }
        return current == OrderStatus.SHIPPING
                && (next == OrderStatus.COMPLETED || next == OrderStatus.CANCELLED);
    }

    private void validatePage(int page) throws BusinessException {
        if (page < 1) {
            throw new BusinessException("page", "Số trang phải lớn hơn hoặc bằng 1.");
        }
    }

    private void rollbackQuietly(Connection connection, Exception originalError) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            originalError.addSuppressed(rollbackError);
        }
    }
}
