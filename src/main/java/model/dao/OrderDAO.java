package model.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import exception.DataAccessException;
import model.bean.Order;
import model.bean.OrderDetail;
import model.constraint.OrderStatus;
import model.dto.DashboardStats;
import model.dto.PageResult;
import util.DBConnection;

public class OrderDAO {
    private static final String ORDER_COLUMNS =
            "order_id, user_id, receiver_name, receiver_phone, shipping_address, "
                    + "note, total_amount, order_status, created_at";

    public int insert(Connection connection, Order order) {
        Objects.requireNonNull(connection, "connection must not be null");
        Objects.requireNonNull(order, "order must not be null");
        OrderStatus status = requiredOrderStatus(order.getOrderStatus());
        String sql = "INSERT INTO orders "
                + "(user_id, receiver_name, receiver_phone, shipping_address, note, total_amount, order_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, order.getUserId());
            statement.setString(2, order.getReceiverName());
            statement.setString(3, order.getReceiverPhone());
            statement.setString(4, order.getShippingAddress());
            statement.setString(5, order.getNote());
            statement.setBigDecimal(6, order.getTotalAmount());
            statement.setString(7, status.name());
            if (statement.executeUpdate() != 1) {
                throw new DataAccessException("Inserting order did not create exactly one row.");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("Inserting order did not return a generated ID.");
                }
                int id = keys.getInt(1);
                order.setOrderId(id);
                return id;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to insert order.", e);
        }
    }

    public void insertDetails(Connection connection, int orderId, List<OrderDetail> details) {
        Objects.requireNonNull(connection, "connection must not be null");
        Objects.requireNonNull(details, "details must not be null");
        if (details.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO orderdetails "
                + "(order_id, product_id, product_name, unit_price, quantity, subtotal) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (OrderDetail detail : details) {
                Objects.requireNonNull(detail, "order detail must not be null");
                statement.setInt(1, orderId);
                statement.setInt(2, detail.getProductId());
                statement.setString(3, detail.getProductName());
                statement.setBigDecimal(4, detail.getUnitPrice());
                statement.setInt(5, detail.getQuantity());
                statement.setBigDecimal(6, detail.getSubtotal());
                statement.addBatch();
            }
            int[] updateCounts = statement.executeBatch();
            for (int updateCount : updateCounts) {
                if (updateCount == Statement.EXECUTE_FAILED) {
                    throw new DataAccessException("One or more order details could not be inserted.");
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to insert order details.", e);
        }
    }

    public List<Order> findByUserId(int userId) {
        String sql = "SELECT " + ORDER_COLUMNS
                + " FROM orders WHERE user_id = ? ORDER BY created_at DESC, order_id DESC";
        List<Order> orders = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(mapOrder(resultSet));
                }
            }
            return orders;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve orders for user.", e);
        }
    }

    public Optional<Order> findById(int orderId) {
        String sql = "SELECT " + ORDER_COLUMNS + " FROM orders WHERE order_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapOrder(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to find order by ID.", e);
        }
    }

    public List<OrderDetail> findDetails(int orderId) {
        String sql = "SELECT order_detail_id, order_id, product_id, product_name, "
                + "unit_price, quantity, subtotal "
                + "FROM orderdetails WHERE order_id = ? ORDER BY order_detail_id";
        List<OrderDetail> details = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    details.add(mapOrderDetail(resultSet));
                }
            }
            return details;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve order details.", e);
        }
    }

    public PageResult<Order> findAll(OrderStatus status, int page, int size) {
        validatePage(page, size);
        String filter = status == null ? "" : " WHERE order_status = ?";
        String countSql = "SELECT COUNT(*) FROM orders" + filter;
        String selectSql = "SELECT " + ORDER_COLUMNS + " FROM orders" + filter
                + " ORDER BY created_at DESC, order_id DESC LIMIT ? OFFSET ?";
        PageResult<Order> pageResult = new PageResult<>();
        List<Order> orders = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection()) {
            long totalItems;
            try (PreparedStatement countStatement = connection.prepareStatement(countSql)) {
                if (status != null) {
                    countStatement.setString(1, status.name());
                }
                try (ResultSet resultSet = countStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new DataAccessException("Counting orders returned no result.");
                    }
                    totalItems = resultSet.getLong(1);
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(selectSql)) {
                int parameterIndex = 1;
                if (status != null) {
                    statement.setString(parameterIndex++, status.name());
                }
                statement.setInt(parameterIndex++, size);
                statement.setLong(parameterIndex, pageOffset(page, size));
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        orders.add(mapOrder(resultSet));
                    }
                }
            }
            pageResult.setItems(orders);
            pageResult.setPage(page);
            pageResult.setSize(size);
            pageResult.setTotalItems(totalItems);
            return pageResult;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve orders for administration.", e);
        }
    }

    public boolean updateStatus(Connection connection, int orderId, OrderStatus status) {
        Objects.requireNonNull(connection, "connection must not be null");
        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, requiredOrderStatus(status).name());
            statement.setInt(2, orderId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update order status.", e);
        }
    }

    public boolean updateStatus(
            Connection connection,
            int orderId,
            OrderStatus expectedStatus,
            OrderStatus newStatus) {
        Objects.requireNonNull(connection, "connection must not be null");
        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ? AND order_status = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, requiredOrderStatus(newStatus).name());
            statement.setInt(2, orderId);
            statement.setString(3, requiredOrderStatus(expectedStatus).name());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to transition order status.", e);
        }
    }

    public DashboardStats getStats() {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM users) AS total_users, "
                + "(SELECT COUNT(*) FROM products) AS total_products, "
                + "(SELECT COUNT(*) FROM orders WHERE order_status = ?) AS pending_orders, "
                + "(SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE order_status = ?) AS revenue";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, OrderStatus.PENDING.name());
            statement.setString(2, OrderStatus.COMPLETED.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new DataAccessException("Retrieving dashboard statistics returned no result.");
                }
                DashboardStats stats = new DashboardStats();
                stats.setTotalUsers(resultSet.getLong("total_users"));
                stats.setTotalProducts(resultSet.getLong("total_products"));
                stats.setPendingOrders(resultSet.getLong("pending_orders"));
                BigDecimal revenue = resultSet.getBigDecimal("revenue");
                stats.setRevenue(revenue == null ? BigDecimal.ZERO : revenue);
                return stats;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve dashboard statistics.", e);
        }
    }

    private Order mapOrder(ResultSet resultSet) throws SQLException {
        Order order = new Order();
        order.setOrderId(resultSet.getInt("order_id"));
        order.setUserId(resultSet.getInt("user_id"));
        order.setReceiverName(resultSet.getString("receiver_name"));
        order.setReceiverPhone(resultSet.getString("receiver_phone"));
        order.setShippingAddress(resultSet.getString("shipping_address"));
        order.setNote(resultSet.getString("note"));
        order.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        try {
            String status = resultSet.getString("order_status");
            order.setOrderStatus(status == null ? null : OrderStatus.valueOf(status));
        } catch (IllegalArgumentException e) {
            throw new DataAccessException("Database contains an unknown order status.", e);
        }
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        order.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return order;
    }

    private OrderDetail mapOrderDetail(ResultSet resultSet) throws SQLException {
        OrderDetail detail = new OrderDetail();
        detail.setOrderDetailId(resultSet.getInt("order_detail_id"));
        detail.setOrderId(resultSet.getInt("order_id"));
        detail.setProductId(resultSet.getInt("product_id"));
        detail.setProductName(resultSet.getString("product_name"));
        detail.setUnitPrice(resultSet.getBigDecimal("unit_price"));
        detail.setQuantity(resultSet.getInt("quantity"));
        detail.setSubtotal(resultSet.getBigDecimal("subtotal"));
        return detail;
    }

    private OrderStatus requiredOrderStatus(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Order status must not be null.");
        }
        return status;
    }

    private void validatePage(int page, int size) {
        if (page < 1) {
            throw new IllegalArgumentException("Page must be greater than or equal to 1.");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Size must be greater than zero.");
        }
    }

    private long pageOffset(int page, int size) {
        try {
            return Math.multiplyExact((long) page - 1, size);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Page offset is too large.", e);
        }
    }
}
