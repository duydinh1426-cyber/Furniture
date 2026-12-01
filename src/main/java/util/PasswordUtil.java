package util;

import org.mindrot.jbcrypt.BCrypt;

/** Bọc thư viện BCrypt (org.mindrot:jbcrypt) để nơi khác không phụ thuộc trực tiếp. */
public final class PasswordUtil {

    private static final int LOG_ROUNDS = 12;

    private PasswordUtil() {
    }

    public static String hash(String raw) {
        return BCrypt.hashpw(raw, BCrypt.gensalt(LOG_ROUNDS));
    }

    /** Trả false nếu raw/hash null hoặc hash sai định dạng (không ném lỗi). */
    public static boolean matches(String raw, String hash) {
        if (raw == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(raw, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}