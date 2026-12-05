package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import model.bean.Product;
import model.dto.ProductFilter;
import util.DBConnection;

public class ProductDAO {
    private static final String PRODUCT_SELECT =
            "SELECT p.product_id, p.category_id, p.product_name, p.description, p.image_url, "
                    + "p.price, p.stock_quantity, p.status, p.created_at, c.category_name "
                    + "FROM products p JOIN categories c ON c.category_id = p.category_id";

    public Product findById(int id) {
        String sql = PRODUCT_SELECT + " WHERE p.product_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapProduct(resultSet) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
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
            e.printStackTrace();
            return products;
        }
    }

    public List<Product> search(ProductFilter filter) {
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
            e.printStackTrace();
            return products;
        }
    }

    public long count(ProductFilter filter) {
        List<Object> parameters = new ArrayList<>();
        String whereClause = buildActiveFilterClause(filter, parameters);
        String sql = "SELECT COUNT(*) FROM products p" + whereClause;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return 0;
                }
                return resultSet.getLong(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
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
            e.printStackTrace();
            return products;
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
                    return 0;
                }
                return resultSet.getLong(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int insert(Product product) {
        validateProductStatus(product.getStatus());
        String sql = "INSERT INTO products "
                + "(category_id, product_name, description, image_url, price, stock_quantity, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindProduct(statement, product);
            if (statement.executeUpdate() != 1) {
                return 0;
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    return 0;
                }
                int id = keys.getInt(1);
                product.setProductId(id);
                return id;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean update(Product product) {
        validateProductStatus(product.getStatus());
        String sql = "UPDATE products SET category_id = ?, product_name = ?, description = ?, "
                + "image_url = ?, price = ?, stock_quantity = ?, status = ? WHERE product_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindProduct(statement, product);
            statement.setInt(8, product.getProductId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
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
            e.printStackTrace();
            return false;
        }
    }

    public boolean decreaseStock(Connection connection, int productId, int quantity) {
        requirePositive(quantity, "quantity");
        String sql = "UPDATE products SET stock_quantity = stock_quantity - ? "
                + "WHERE product_id = ? AND stock_quantity >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean increaseStock(Connection connection, int productId, int quantity) {
        requirePositive(quantity, "quantity");
        String sql = "UPDATE products SET stock_quantity = stock_quantity + ? WHERE product_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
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
        return (long) (page - 1) * size;
    }

    private void requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be greater than zero.");
        }
    }
}
