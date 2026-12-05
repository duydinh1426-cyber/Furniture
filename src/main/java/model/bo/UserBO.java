package model.bo;

import java.util.List;

import exception.BusinessException;
import model.bean.User;
import model.constraint.Role;
import model.constraint.UserStatus;
import model.dao.UserDAO;
import model.dto.SessionUser;
import util.PasswordUtil;

public class UserBO {
    private final UserDAO userDAO;

    public UserBO() {
        this(new UserDAO());
    }

    public UserBO(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(User user) throws BusinessException {
        String email = user.getEmail().trim();
        if (userDAO.existsByEmail(email)) {
            throw new BusinessException("email", "Email đã được sử dụng.");
        }

        user.setFullName(user.getFullName().trim());
        user.setEmail(email);
        try {
            user.setPassword(PasswordUtil.hash(user.getPassword()));
        } catch (IllegalArgumentException e) {
            throw new BusinessException("password", "Mật khẩu không hợp lệ.");
        }
        user.setRole(Role.USER);
        user.setStatus(UserStatus.ACTIVE);

        if (userDAO.insert(user) == 0) {
            throw new BusinessException("Không thể tạo tài khoản.");
        }
        user.setPassword(null);
        return user;
    }

    public boolean emailExists(String email) {
        return email != null && userDAO.existsByEmail(email.trim());
    }

    public void resetPassword(String email, String newPassword) throws BusinessException {
        if (email == null || email.isBlank() || newPassword == null || newPassword.isBlank()) {
            throw new BusinessException("Thông tin đặt lại mật khẩu không hợp lệ.");
        }

        String hashedPassword;
        try {
            hashedPassword = PasswordUtil.hash(newPassword);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("password", "Mật khẩu không hợp lệ.");
        }
        if (!userDAO.updatePassword(email.trim(), hashedPassword)) {
            throw new BusinessException("Không thể cập nhật mật khẩu.");
        }
    }

    public SessionUser login(String email, String rawPassword) throws BusinessException {
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new BusinessException("Sai email hoặc mật khẩu.");
        }
        User user = userDAO.findByEmail(email.trim());
        if (user == null) {
            throw new BusinessException("Sai email hoặc mật khẩu.");
        }
        if (!PasswordUtil.matches(rawPassword, user.getPassword())) {
            throw new BusinessException("Sai email hoặc mật khẩu.");
        }
        if (user.getStatus() == UserStatus.LOCKED) {
            throw new BusinessException("Tài khoản đã bị khóa.");
        }

        SessionUser sessionUser = new SessionUser();
        sessionUser.setUserId(user.getUserId());
        sessionUser.setFullName(user.getFullName());
        sessionUser.setEmail(user.getEmail());
        sessionUser.setRole(user.getRole());
        return sessionUser;
    }

    public List<User> getAllUsers() {
        List<User> users = userDAO.findAll();
        for (User user : users) {
            user.setPassword(null);
        }
        return users;
    }

    public User getProfile(int userId) throws BusinessException {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new BusinessException("Không tìm thấy tài khoản.");
        }
        user.setPassword(null);
        return user;
    }

    public void changeStatus(int userId, UserStatus status) throws BusinessException {
        if (status == null) {
            throw new BusinessException("status", "Trạng thái tài khoản không hợp lệ.");
        }
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new BusinessException("Không tìm thấy tài khoản.");
        }
        if (user.getStatus() == status) {
            return;
        }
        if (!userDAO.updateStatus(userId, status)) {
            throw new BusinessException("Không thể cập nhật trạng thái tài khoản.");
        }
    }

    public void updateProfile(int userId, String fullName) throws BusinessException {
        if (fullName == null || fullName.isBlank()) {
            throw new BusinessException("fullName", "Vui lòng nhập họ tên.");
        }
        String normalizedName = fullName.trim();
        if (normalizedName.length() > 100) {
            throw new BusinessException("fullName", "Họ tên không được vượt quá 100 ký tự.");
        }
        if (userDAO.findById(userId) == null) {
            throw new BusinessException("Không tìm thấy tài khoản.");
        }
        if (!userDAO.updateProfile(userId, normalizedName)) {
            throw new BusinessException("Không thể cập nhật thông tin tài khoản.");
        }
    }
}
