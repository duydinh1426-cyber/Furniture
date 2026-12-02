package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import exception.DataAccessException;

import java.util.Objects;

import model.bean.Category;
import util.DBConnection;

public class CategoryDAO {
    public List<Category> findAll() {
        String sql = "SELECT category_id, category_name, status "
                + "FROM categories ORDER BY category_id";
        List<Category> categories = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                categories.add(mapCategory(resultSet));
            }
            return categories;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve categories.", e);
        }
    }

    public List<Category> findActive() {
        String sql = "SELECT category_id, category_name, status "
                + "FROM categories WHERE status = TRUE ORDER BY category_id";
        List<Category> categories = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                categories.add(mapCategory(resultSet));
            }
            return categories;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve active categories.", e);
        }
    }

    public Optional<Category> findById(int id) {
        String sql = "SELECT category_id, category_name, status FROM categories WHERE category_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapCategory(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to find category by ID.", e);
        }
    }

    public boolean existsByName(String name) {
        String sql = "SELECT 1 FROM categories WHERE category_name = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to check whether category name exists.", e);
        }
    }

    public int insert(Category category) {
        Objects.requireNonNull(category, "category must not be null");
        String sql = "INSERT INTO categories (category_name, status) VALUES (?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, category.getCategoryName());
            statement.setBoolean(2, category.isStatus());
            if (statement.executeUpdate() != 1) {
                throw new DataAccessException("Inserting category did not create exactly one row.");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("Inserting category did not return a generated ID.");
                }
                int id = keys.getInt(1);
                category.setCategoryId(id);
                return id;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to insert category.", e);
        }
    }

    public boolean update(Category category) {
        Objects.requireNonNull(category, "category must not be null");
        String sql = "UPDATE categories SET category_name = ?, status = ? WHERE category_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getCategoryName());
            statement.setBoolean(2, category.isStatus());
            statement.setInt(3, category.getCategoryId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update category.", e);
        }
    }

    public boolean updateStatus(int id, boolean status) {
        String sql = "UPDATE categories SET status = ? WHERE category_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, status);
            statement.setInt(2, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update category status.", e);
        }
    }

    public boolean hasProducts(int categoryId) {
        String sql = "SELECT 1 FROM products WHERE category_id = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, categoryId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to check whether category has products.", e);
        }
    }

    private Category mapCategory(ResultSet resultSet) throws SQLException {
        Category category = new Category();
        category.setCategoryId(resultSet.getInt("category_id"));
        category.setCategoryName(resultSet.getString("category_name"));
        category.setStatus(resultSet.getBoolean("status"));
        return category;
    }
}
