package bo;

import java.util.List;

import exception.BusinessException;
import model.bean.User;
import model.constraint.Role;
import model.constraint.UserStatus;
import model.dao.UserDAO;
import model.dto.RegisterForm;
import model.dto.SessionUser;
import util.PasswordUtil;
import util.ValidationUtil;

public class UserBO {
    private final UserDAO userDAO;

    public UserBO() {
        this(new UserDAO());
    }

    public UserBO(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(RegisterForm form) throws BusinessException {
        if (form == null) {
            throw new BusinessException("form", "Thông tin đăng ký không hợp lệ.");
        }
        String email = form.getEmail().trim();
        if (userDAO.existsByEmail(email)) {
            throw new BusinessException("email", "Email đã được sử dụng.");
        }

        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        try {
            user.setPassword(PasswordUtil.hash(form.getPassword()));
        } catch (IllegalArgumentException | NullPointerException e) {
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

    public SessionUser login(String email, String rawPassword) throws BusinessException {
        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(rawPassword)) {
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
        if (ValidationUtil.isBlank(fullName)) {
            throw new BusinessException("fullName", "Vui lòng nhập họ tên.");
        }
        String normalizedName = fullName.trim();
        if (!ValidationUtil.maxLength(normalizedName, 100)) {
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
