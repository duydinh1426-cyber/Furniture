package util;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;

/** Đọc tham số request an toàn, tránh null và NumberFormatException. */
public final class RequestUtil {

    private RequestUtil() {
    }

    /** Chuỗi đã trim; không có tham số thì trả "". */
    public static String getString(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static int getInt(HttpServletRequest req, String name, int defaultValue) {
        try {
            return Integer.parseInt(getString(req, name));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Trả null nếu thiếu hoặc không phải số (dùng cho ô lọc tuỳ chọn như categoryId). */
    public static Integer getInteger(HttpServletRequest req, String name) {
        try {
            return Integer.valueOf(getString(req, name));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Trả null nếu thiếu hoặc không phải số. */
    public static BigDecimal getBigDecimal(HttpServletRequest req, String name) {
        try {
            return new BigDecimal(getString(req, name));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Số trang >= 1; sai hoặc thiếu thì trả 1. */
    public static int getPage(HttpServletRequest req) {
        return Math.max(1, getInt(req, "page", 1));
    }
}