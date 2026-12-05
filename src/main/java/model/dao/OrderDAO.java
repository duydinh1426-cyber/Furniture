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
            statement.setString(7, order.getOrderStatus().name());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    return 0;
                }
                int id = keys.getInt(1);
                order.setOrderId(id);
                return id;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean insertDetails(Connection connection, int orderId, List<OrderDetail> details) {
        if (details.isEmpty()) {
            return true;
        }
        String sql = "INSERT INTO orderdetails "
                + "(order_id, product_id, product_name, unit_price, quantity, subtotal) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (OrderDetail detail : details) {
                statement.setInt(1, orderId);
                statement.setInt(2, detail.getProductId());
                statement.setString(3, detail.getProductName());
                statement.setBigDecimal(4, detail.getUnitPrice());
                statement.setInt(5, detail.getQuantity());
                statement.setBigDecimal(6, detail.getSubtotal());
                statement.addBatch();
            }
            statement.executeBatch();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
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
            e.printStackTrace();
            return orders;
        }
    }

    public Order findById(int orderId) {
        String sql = "SELECT " + ORDER_COLUMNS + " FROM orders WHERE order_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapOrder(resultSet) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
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
            e.printStackTrace();
            return details;
        }
    }

    public PageResult<Order> findAll(OrderStatus status, int page, int size) {
        String filter = status == null ? "" : " WHERE order_status = ?";
        String countSql = "SELECT COUNT(*) FROM orders" + filter;
        String selectSql = "SELECT " + ORDER_COLUMNS + " FROM orders" + filter
                + " ORDER BY created_at DESC, order_id DESC LIMIT ? OFFSET ?";
        PageResult<Order> pageResult = new PageResult<>();
        List<Order> orders = new ArrayList<>();
        pageResult.setItems(orders);
        pageResult.setPage(page);
        pageResult.setSize(size);
        try (Connection connection = DBConnection.getConnection()) {
            long totalItems = 0;
            try (PreparedStatement countStatement = connection.prepareStatement(countSql)) {
                if (status != null) {
                    countStatement.setString(1, status.name());
                }
                try (ResultSet resultSet = countStatement.executeQuery()) {
                    if (resultSet.next()) {
                        totalItems = resultSet.getLong(1);
                    }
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
            pageResult.setTotalItems(totalItems);
            return pageResult;
        } catch (SQLException e) {
            e.printStackTrace();
            return pageResult;
        }
    }

    public boolean updateStatus(Connection connection, int orderId, OrderStatus status) {
        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setInt(2, orderId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(
            Connection connection,
            int orderId,
            OrderStatus expectedStatus,
            OrderStatus newStatus) {
        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ? AND order_status = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newStatus.name());
            statement.setInt(2, orderId);
            statement.setString(3, expectedStatus.name());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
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
                DashboardStats stats = new DashboardStats();
                if (!resultSet.next()) {
                    return stats;
                }
                stats.setTotalUsers(resultSet.getLong("total_users"));
                stats.setTotalProducts(resultSet.getLong("total_products"));
                stats.setPendingOrders(resultSet.getLong("pending_orders"));
                BigDecimal revenue = resultSet.getBigDecimal("revenue");
                stats.setRevenue(revenue == null ? BigDecimal.ZERO : revenue);
                return stats;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new DashboardStats();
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
        order.setOrderStatus(OrderStatus.valueOf(resultSet.getString("order_status")));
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

    private long pageOffset(int page, int size) {
        return (long) (page - 1) * size;
    }
}
