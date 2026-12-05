package util;

import java.security.SecureRandom;
import java.util.Locale;

import jakarta.servlet.http.HttpSession;

public final class OtpUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long OTP_VALIDITY_MILLIS = 5 * 60 * 1000L;
    private static final int MAX_ATTEMPTS = 5;

    private OtpUtil() {
    }

    public static String generate() {
        return String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
    }

    public static void store(HttpSession session, String purpose, String otp) {
        session.setAttribute(codeKey(purpose), otp);
        session.setAttribute(expiryKey(purpose), System.currentTimeMillis() + OTP_VALIDITY_MILLIS);
        session.setAttribute(attemptKey(purpose), 0);
    }

    public static boolean verify(HttpSession session, String purpose, String submittedOtp) {
        String savedOtp = (String) session.getAttribute(codeKey(purpose));
        Long expiresAt = (Long) session.getAttribute(expiryKey(purpose));
        Integer attempts = (Integer) session.getAttribute(attemptKey(purpose));
        if (savedOtp == null
                || expiresAt == null
                || attempts == null
                || System.currentTimeMillis() > expiresAt
                || attempts >= MAX_ATTEMPTS) {
            return false;
        }
        if (savedOtp.equals(submittedOtp)) {
            return true;
        }
        session.setAttribute(attemptKey(purpose), attempts + 1);
        return false;
    }

    public static void clear(HttpSession session, String purpose) {
        session.removeAttribute(codeKey(purpose));
        session.removeAttribute(expiryKey(purpose));
        session.removeAttribute(attemptKey(purpose));
    }

    private static String codeKey(String purpose) {
        return "otp." + purpose;
    }

    private static String expiryKey(String purpose) {
        return "otp." + purpose + ".expiresAt";
    }

    private static String attemptKey(String purpose) {
        return "otp." + purpose + ".attempts";
    }
}
