package validator;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

import model.bean.User;

public final class UserValidator {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private UserValidator() {
    }

    public static Map<String, String> validateRegister(User form, String confirmPassword) {
        Map<String, String> errors = new LinkedHashMap<>();

        String fullName = form.getFullName();
        if (isBlank(fullName)) {
            errors.put("fullName", "Vui lòng nhập họ tên.");
        } else if (fullName.length() > 100) {
            errors.put("fullName", "Họ tên không được vượt quá 100 ký tự.");
        }

        String email = form.getEmail();
        if (isBlank(email)) {
            errors.put("email", "Vui lòng nhập email.");
        } else if (email.length() > 150) {
            errors.put("email", "Email không được vượt quá 150 ký tự.");
        } else if (!EMAIL.matcher(email.trim()).matches()) {
            errors.put("email", "Email không đúng định dạng.");
        }

        String password = form.getPassword();
        if (isBlank(password)) {
            errors.put("password", "Vui lòng nhập mật khẩu.");
        } else if (password.length() < 6) {
            errors.put("password", "Mật khẩu phải có ít nhất 6 ký tự.");
        } else if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.put("password", "Mật khẩu không được vượt quá 72 byte UTF-8.");
        }

        if (isBlank(confirmPassword)) {
            errors.put("confirmPassword", "Vui lòng xác nhận mật khẩu.");
        } else if (!Objects.equals(password, confirmPassword)) {
            errors.put("confirmPassword", "Mật khẩu xác nhận không khớp.");
        }
        return errors;
    }

    public static Map<String, String> validateLogin(String email, String password) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (isBlank(email)) {
            errors.put("email", "Vui lòng nhập email.");
        }
        if (isBlank(password)) {
            errors.put("password", "Vui lòng nhập mật khẩu.");
        }
        return errors;
    }

    public static Map<String, String> validatePasswordReset(String password, String confirmPassword) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (isBlank(password)) {
            errors.put("password", "Vui lòng nhập mật khẩu mới.");
        } else if (password.length() < 6) {
            errors.put("password", "Mật khẩu phải có ít nhất 6 ký tự.");
        } else if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.put("password", "Mật khẩu không được vượt quá 72 byte UTF-8.");
        }

        if (isBlank(confirmPassword)) {
            errors.put("confirmPassword", "Vui lòng xác nhận mật khẩu.");
        } else if (!Objects.equals(password, confirmPassword)) {
            errors.put("confirmPassword", "Mật khẩu xác nhận không khớp.");
        }
        return errors;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
