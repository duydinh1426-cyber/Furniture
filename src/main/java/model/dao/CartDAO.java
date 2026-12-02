package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import exception.DataAccessException;
import model.bean.Cart;
import model.bean.CartDetail;
import model.dto.CartItemDTO;
import util.DBConnection;

public class CartDAO {
    public Optional<Cart> findByUserId(int userId) {
        String sql = "SELECT cart_id, user_id, created_at, updated_at FROM carts WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapCart(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to find cart by user ID.", e);
        }
    }

    public int create(int userId) {
        String sql = "INSERT INTO carts (user_id) VALUES (?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            if (statement.executeUpdate() != 1) {
                throw new DataAccessException("Creating cart did not create exactly one row.");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("Creating cart did not return a generated ID.");
                }
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to create cart.", e);
        }
    }

    public List<CartItemDTO> findItems(int cartId) {
        String sql = "SELECT p.product_id, p.product_name, p.image_url, p.price, "
                + "cd.quantity, p.stock_quantity "
                + "FROM cartdetails cd JOIN products p ON p.product_id = cd.product_id "
                + "WHERE cd.cart_id = ? ORDER BY cd.cart_detail_id";
        List<CartItemDTO> items = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    CartItemDTO item = new CartItemDTO();
                    item.setProductId(resultSet.getInt("product_id"));
                    item.setProductName(resultSet.getString("product_name"));
                    item.setImageUrl(resultSet.getString("image_url"));
                    item.setPrice(resultSet.getBigDecimal("price"));
                    item.setQuantity(resultSet.getInt("quantity"));
                    item.setStockQuantity(resultSet.getInt("stock_quantity"));
                    items.add(item);
                }
            }
            return items;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve cart items.", e);
        }
    }

    public Optional<CartDetail> findItem(int cartId, int productId) {
        String sql = "SELECT cart_detail_id, cart_id, product_id, quantity "
                + "FROM cartdetails WHERE cart_id = ? AND product_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartId);
            statement.setInt(2, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapCartDetail(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to find cart item.", e);
        }
    }

    public boolean insertItem(int cartId, int productId, int quantity) {
        requirePositive(quantity, "quantity");
        String sql = "INSERT INTO cartdetails (cart_id, product_id, quantity) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartId);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to insert cart item.", e);
        }
    }

    public boolean updateQuantity(int cartId, int productId, int quantity) {
        requirePositive(quantity, "quantity");
        String sql = "UPDATE cartdetails SET quantity = ? WHERE cart_id = ? AND product_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, cartId);
            statement.setInt(3, productId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update cart item quantity.", e);
        }
    }

    public boolean deleteItem(int cartId, int productId) {
        String sql = "DELETE FROM cartdetails WHERE cart_id = ? AND product_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartId);
            statement.setInt(2, productId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to delete cart item.", e);
        }
    }

    public boolean clear(Connection connection, int cartId) {
        Objects.requireNonNull(connection, "connection must not be null");
        String sql = "DELETE FROM cartdetails WHERE cart_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartId);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to clear cart.", e);
        }
    }

    public int countItems(int cartId) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM cartdetails WHERE cart_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new DataAccessException("Counting cart items returned no result.");
                }
                try {
                    return Math.toIntExact(resultSet.getLong(1));
                } catch (ArithmeticException e) {
                    throw new DataAccessException("Cart item quantity exceeds the supported integer range.", e);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to count cart items.", e);
        }
    }

    private Cart mapCart(ResultSet resultSet) throws SQLException {
        Cart cart = new Cart();
        cart.setCartId(resultSet.getInt("cart_id"));
        cart.setUserId(resultSet.getInt("user_id"));
        if (resultSet.getTimestamp("created_at") != null) {
            cart.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
        }
        if (resultSet.getTimestamp("updated_at") != null) {
            cart.setUpdatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime());
        }
        return cart;
    }

    private CartDetail mapCartDetail(ResultSet resultSet) throws SQLException {
        CartDetail detail = new CartDetail();
        detail.setCartDetailId(resultSet.getInt("cart_detail_id"));
        detail.setCartId(resultSet.getInt("cart_id"));
        detail.setProductId(resultSet.getInt("product_id"));
        detail.setQuantity(resultSet.getInt("quantity"));
        return detail;
    }

    private void requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be greater than zero.");
        }
    }
}
