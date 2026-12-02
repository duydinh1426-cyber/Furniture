package model.dao;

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
import model.bean.Product;
import model.dto.ProductFilter;
import util.DBConnection;

public class ProductDAO {
    private static final String PRODUCT_SELECT =
            "SELECT p.product_id, p.category_id, p.product_name, p.description, p.image_url, "
                    + "p.price, p.stock_quantity, p.status, p.created_at, c.category_name "
                    + "FROM products p JOIN categories c ON c.category_id = p.category_id";

    public Optional<Product> findById(int id) {
        String sql = PRODUCT_SELECT + " WHERE p.product_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapProduct(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to find product by ID.", e);
        }
    }

    public List<Product> findLatest(int limit) {
        requirePositive(limit, "limit");
        String sql = PRODUCT_SELECT
                + " WHERE p.status = 'ACTIVE' ORDER BY p.created_at DESC, p.product_id DESC LIMIT ?";
        List<Product> products = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(mapProduct(resultSet));
                }
            }
            return products;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve latest products.", e);
        }
    }

    public List<Product> search(ProductFilter filter) {
        Objects.requireNonNull(filter, "filter must not be null");
        validatePage(filter.getPage(), filter.getSize());
        List<Object> parameters = new ArrayList<>();
        String whereClause = buildActiveFilterClause(filter, parameters);
        String sql = PRODUCT_SELECT + whereClause
                + " ORDER BY p.created_at DESC, p.product_id DESC LIMIT ? OFFSET ?";
        List<Product> products = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement, parameters);
            statement.setInt(parameters.size() + 1, filter.getSize());
            statement.setLong(parameters.size() + 2, pageOffset(filter.getPage(), filter.getSize()));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(mapProduct(resultSet));
                }
            }
            return products;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to search active products.", e);
        }
    }

    public long count(ProductFilter filter) {
        Objects.requireNonNull(filter, "filter must not be null");
        List<Object> parameters = new ArrayList<>();
        String whereClause = buildActiveFilterClause(filter, parameters);
        String sql = "SELECT COUNT(*) FROM products p" + whereClause;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new DataAccessException("Counting active products returned no result.");
                }
                return resultSet.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to count active products.", e);
        }
    }

    public List<Product> findAllForAdmin(String keyword, int page, int size) {
        validatePage(page, size);
        List<Object> parameters = new ArrayList<>();
        String whereClause = buildKeywordClause(keyword, parameters);
        String sql = PRODUCT_SELECT + whereClause
                + " ORDER BY p.created_at DESC, p.product_id DESC LIMIT ? OFFSET ?";
        List<Product> products = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement, parameters);
            statement.setInt(parameters.size() + 1, size);
            statement.setLong(parameters.size() + 2, pageOffset(page, size));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(mapProduct(resultSet));
                }
            }
            return products;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve products for administration.", e);
        }
    }

    public long countForAdmin(String keyword) {
        List<Object> parameters = new ArrayList<>();
        String whereClause = buildKeywordClause(keyword, parameters);
        String sql = "SELECT COUNT(*) FROM products p" + whereClause;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new DataAccessException("Counting products returned no result.");
                }
                return resultSet.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to count products for administration.", e);
        }
    }

    public int insert(Product product) {
        Objects.requireNonNull(product, "product must not be null");
        validateProductStatus(product.getStatus());
        String sql = "INSERT INTO products "
                + "(category_id, product_name, description, image_url, price, stock_quantity, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindProduct(statement, product);
            if (statement.executeUpdate() != 1) {
                throw new DataAccessException("Inserting product did not create exactly one row.");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("Inserting product did not return a generated ID.");
                }
                int id = keys.getInt(1);
                product.setProductId(id);
                return id;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to insert product.", e);
        }
    }

    public boolean update(Product product) {
        Objects.requireNonNull(product, "product must not be null");
        validateProductStatus(product.getStatus());
        String sql = "UPDATE products SET category_id = ?, product_name = ?, description = ?, "
                + "image_url = ?, price = ?, stock_quantity = ?, status = ? WHERE product_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindProduct(statement, product);
            statement.setInt(8, product.getProductId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update product.", e);
        }
    }

    public boolean updateStatus(int id, String status) {
        validateProductStatus(status);
        String sql = "UPDATE products SET status = ? WHERE product_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update product status.", e);
        }
    }

    public boolean decreaseStock(Connection connection, int productId, int quantity) {
        Objects.requireNonNull(connection, "connection must not be null");
        requirePositive(quantity, "quantity");
        String sql = "UPDATE products SET stock_quantity = stock_quantity - ? "
                + "WHERE product_id = ? AND stock_quantity >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to decrease product stock.", e);
        }
    }

    public boolean increaseStock(Connection connection, int productId, int quantity) {
        Objects.requireNonNull(connection, "connection must not be null");
        requirePositive(quantity, "quantity");
        String sql = "UPDATE products SET stock_quantity = stock_quantity + ? WHERE product_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to increase product stock.", e);
        }
    }

    private String buildActiveFilterClause(ProductFilter filter, List<Object> parameters) {
        StringBuilder clause = new StringBuilder(" WHERE p.status = 'ACTIVE'");
        String keyword = normalizedKeyword(filter.getKeyword());
        if (keyword != null) {
            clause.append(" AND (p.product_name LIKE ? OR p.description LIKE ?)");
            String pattern = "%" + keyword + "%";
            parameters.add(pattern);
            parameters.add(pattern);
        }
        if (filter.getCategoryId() != null) {
            clause.append(" AND p.category_id = ?");
            parameters.add(filter.getCategoryId());
        }
        if (filter.getMinPrice() != null) {
            clause.append(" AND p.price >= ?");
            parameters.add(filter.getMinPrice());
        }
        if (filter.getMaxPrice() != null) {
            clause.append(" AND p.price <= ?");
            parameters.add(filter.getMaxPrice());
        }
        return clause.toString();
    }

    private String buildKeywordClause(String keyword, List<Object> parameters) {
        String normalized = normalizedKeyword(keyword);
        if (normalized == null) {
            return "";
        }
        String pattern = "%" + normalized + "%";
        parameters.add(pattern);
        parameters.add(pattern);
        return " WHERE (p.product_name LIKE ? OR p.description LIKE ?)";
    }

    private String normalizedKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }

    private void bindParameters(PreparedStatement statement, List<Object> parameters) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            statement.setObject(i + 1, parameters.get(i));
        }
    }

    private void bindProduct(PreparedStatement statement, Product product) throws SQLException {
        statement.setInt(1, product.getCategoryId());
        statement.setString(2, product.getProductName());
        statement.setString(3, product.getDescription());
        statement.setString(4, product.getImageUrl());
        statement.setBigDecimal(5, product.getPrice());
        statement.setInt(6, product.getStockQuantity());
        statement.setString(7, product.getStatus());
    }

    private Product mapProduct(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setProductId(resultSet.getInt("product_id"));
        product.setCategoryId(resultSet.getInt("category_id"));
        product.setProductName(resultSet.getString("product_name"));
        product.setDescription(resultSet.getString("description"));
        product.setImageUrl(resultSet.getString("image_url"));
        product.setPrice(resultSet.getBigDecimal("price"));
        product.setStockQuantity(resultSet.getInt("stock_quantity"));
        product.setStatus(resultSet.getString("status"));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        product.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        product.setCategoryName(resultSet.getString("category_name"));
        return product;
    }

    private void validateProductStatus(String status) {
        if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            throw new IllegalArgumentException("Product status must be ACTIVE or INACTIVE.");
        }
    }

    private void validatePage(int page, int size) {
        if (page < 1) {
            throw new IllegalArgumentException("Page must be greater than or equal to 1.");
        }
        requirePositive(size, "size");
    }

    private long pageOffset(int page, int size) {
        try {
            return Math.multiplyExact((long) page - 1, size);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Page offset is too large.", e);
        }
    }

    private void requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be greater than zero.");
        }
    }
}
