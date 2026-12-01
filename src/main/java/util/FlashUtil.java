package util;

import jakarta.servlet.http.HttpSession;

/**
 * Thông báo hiện một lần: lưu vào session trước khi redirect.
 * Trong header.jsp: hiển thị ${sessionScope.flashMessage} rồi <c:remove var="flashMessage" scope="session"/>.
 */
public final class FlashUtil {

    public static final String FLASH_MESSAGE = "flashMessage";

    private FlashUtil() {
    }

    public static void set(HttpSession session, String message) {
        session.setAttribute(FLASH_MESSAGE, message);
    }

    /** Lấy và xoá thông báo; không có thì trả null. */
    public static String pop(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object o = session.getAttribute(FLASH_MESSAGE);
        session.removeAttribute(FLASH_MESSAGE);
        return (o instanceof String s) ? s : null;
    }
}