package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import exception.DataAccessException;

import java.util.Objects;

import model.bean.User;
import model.constraint.Role;
import model.constraint.UserStatus;
import util.DBConnection;

public class UserDAO {
    private static final String SELECT_COLUMNS =
            "user_id, full_name, email, password, role, status, created_at";

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM users WHERE email = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapUser(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to find user by email.", e);
        }
    }

    public Optional<User> findById(int id) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM users WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapUser(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to find user by ID.", e);
        }
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to check whether email exists.", e);
        }
    }

    public int insert(User user) {
        Objects.requireNonNull(user, "user must not be null");
        String sql = "INSERT INTO users (full_name, email, password, role, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, requiredRole(user.getRole()).name());
            statement.setString(5, requiredUserStatus(user.getStatus()).name());
            if (statement.executeUpdate() != 1) {
                throw new DataAccessException("Inserting user did not create exactly one row.");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("Inserting user did not return a generated ID.");
                }
                int id = keys.getInt(1);
                user.setUserId(id);
                return id;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to insert user.", e);
        }
    }

    public List<User> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM users ORDER BY user_id";
        List<User> users = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }
            return users;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to retrieve users.", e);
        }
    }

    public boolean updateStatus(int userId, UserStatus status) {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, requiredUserStatus(status).name());
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update user status.", e);
        }
    }

    public boolean updateProfile(int userId, String fullName) {
        String sql = "UPDATE users SET full_name = ? WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Unable to update user profile.", e);
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setUserId(resultSet.getInt("user_id"));
        user.setFullName(resultSet.getString("full_name"));
        user.setEmail(resultSet.getString("email"));
        user.setPassword(resultSet.getString("password"));
        try {
            user.setRole(Role.valueOf(resultSet.getString("role")));
            user.setStatus(UserStatus.valueOf(resultSet.getString("status")));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new DataAccessException("Database contains an unknown user role or status.", e);
        }
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        user.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return user;
    }

    private Role requiredRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("User role must not be null.");
        }
        return role;
    }

    private UserStatus requiredUserStatus(UserStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("User status must not be null.");
        }
        return status;
    }
}
