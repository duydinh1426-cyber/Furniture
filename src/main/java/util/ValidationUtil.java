package util;

import java.util.regex.Pattern;

/** Các hàm kiểm tra nhỏ cho Validator dùng, gom regex một chỗ. */
public final class ValidationUtil {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_VN = Pattern.compile("^0\\d{9}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isEmail(String s) {
        return s != null && EMAIL.matcher(s.trim()).matches();
    }

    /** SĐT Việt Nam: 10 chữ số, bắt đầu bằng 0. */
    public static boolean isPhone(String s) {
        return s != null && PHONE_VN.matcher(s.trim()).matches();
    }

    public static boolean minLength(String s, int min) {
        return s != null && s.length() >= min;
    }

    /** true nếu null hoặc độ dài <= max. */
    public static boolean maxLength(String s, int max) {
        return s == null || s.length() <= max;
    }
}