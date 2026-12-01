package validator;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import model.dto.RegisterForm;
import util.ValidationUtil;

public final class UserValidator {
    private UserValidator() {
    }

    public static Map<String, String> validateRegister(RegisterForm form) {
        Objects.requireNonNull(form, "form must not be null");
        Map<String, String> errors = new LinkedHashMap<>();

        String fullName = form.getFullName();
        if (ValidationUtil.isBlank(fullName)) {
            errors.put("fullName", "Vui lòng nhập họ tên.");
        } else if (!ValidationUtil.maxLength(fullName, 100)) {
            errors.put("fullName", "Họ tên không được vượt quá 100 ký tự.");
        }

        String email = form.getEmail();
        if (ValidationUtil.isBlank(email)) {
            errors.put("email", "Vui lòng nhập email.");
        } else if (!ValidationUtil.maxLength(email, 150)) {
            errors.put("email", "Email không được vượt quá 150 ký tự.");
        } else if (!ValidationUtil.isEmail(email)) {
            errors.put("email", "Email không đúng định dạng.");
        }

        String password = form.getPassword();
        if (ValidationUtil.isBlank(password)) {
            errors.put("password", "Vui lòng nhập mật khẩu.");
        } else if (password.length() < 6) {
            errors.put("password", "Mật khẩu phải có ít nhất 6 ký tự.");
        } else if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.put("password", "Mật khẩu không được vượt quá 72 byte UTF-8.");
        }

        String confirmPassword = form.getConfirmPassword();
        if (ValidationUtil.isBlank(confirmPassword)) {
            errors.put("confirmPassword", "Vui lòng xác nhận mật khẩu.");
        } else if (!Objects.equals(password, confirmPassword)) {
            errors.put("confirmPassword", "Mật khẩu xác nhận không khớp.");
        }
        return errors;
    }

    public static Map<String, String> validateLogin(String email, String password) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (ValidationUtil.isBlank(email)) {
            errors.put("email", "Vui lòng nhập email.");
        }
        if (ValidationUtil.isBlank(password)) {
            errors.put("password", "Vui lòng nhập mật khẩu.");
        }
        return errors;
    }
}
