package util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import model.constraint.Role;
import model.dto.SessionUser;

/** Đọc/ghi thông tin đăng nhập trong session; gom tên key về một chỗ. */
public final class SessionUtil {

    public static final String CURRENT_USER = "currentUser";
    public static final String CART_COUNT = "cartCount";
    public static final String REDIRECT_AFTER_LOGIN = "redirectAfterLogin";

    private static final int TIMEOUT_SECONDS = 30 * 60;

    private SessionUtil() {
    }

    /** Trả null nếu là guest (hoặc session null). */
    public static SessionUser getCurrentUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object o = session.getAttribute(CURRENT_USER);
        return (o instanceof SessionUser u) ? u : null;
    }

    public static boolean isLoggedIn(HttpSession session) {
        return getCurrentUser(session) != null;
    }

    public static boolean hasRole(HttpSession session, Role role) {
        SessionUser u = getCurrentUser(session);
        return u != null && u.getRole() == role;
    }

    /** Đăng nhập: đổi session id (chống session fixation) rồi lưu user. */
    public static void login(HttpServletRequest req, SessionUser user) {
        HttpSession session = req.getSession(true);
        if (!session.isNew()) {
            req.changeSessionId();
        }
        session.setAttribute(CURRENT_USER, user);
        session.setMaxInactiveInterval(TIMEOUT_SECONDS);
    }

    /** Đăng xuất: huỷ toàn bộ session. */
    public static void logout(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static void setCartCount(HttpSession session, int count) {
        session.setAttribute(CART_COUNT, count);
    }

    /** Lưu URL (đường dẫn + query, không gồm context path) để quay lại sau khi đăng nhập. Chỉ lưu với GET. */
    public static void saveRedirectUrl(HttpServletRequest req) {
        if (!"GET".equalsIgnoreCase(req.getMethod())) {
            return;
        }
        String path = req.getRequestURI().substring(req.getContextPath().length());
        String query = req.getQueryString();
        req.getSession(true).setAttribute(REDIRECT_AFTER_LOGIN, query == null ? path : path + "?" + query);
    }

    /** Lấy và xoá URL đã lưu; chỉ chấp nhận đường dẫn nội bộ (chống open redirect). Không có thì trả null. */
    public static String popRedirectUrl(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object o = session.getAttribute(REDIRECT_AFTER_LOGIN);
        session.removeAttribute(REDIRECT_AFTER_LOGIN);
        if (o instanceof String url && url.startsWith("/") && !url.startsWith("//")) {
            return url;
        }
        return null;
    }
}