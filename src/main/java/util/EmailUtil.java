package util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import model.bean.Order;
import model.bean.OrderDetail;

public final class EmailUtil {
    private EmailUtil() {
    }

    public static void sendOtp(String recipient, String otp, String purpose) throws MessagingException {
        String html = """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>
                <body style="
                    margin: 0;
                    padding: 30px 15px;
                    background-color: #f3f4f6;
                    font-family: Arial, Helvetica, sans-serif;
                ">
                    <div style="
                        max-width: 520px;
                        margin: 0 auto;
                        background-color: #ffffff;
                        border-radius: 10px;
                        overflow: hidden;
                    ">
                        <!-- Header -->
                        <div style="
                            padding: 22px;
                            text-align: center;
                            background-color: #1f2937;
                            color: #ffffff;
                            font-size: 20px;
                            font-weight: bold;
                            letter-spacing: 1px;
                        ">
                            FURNITURE STORE
                        </div>

                        <!-- Content -->
                        <div style="padding: 35px 30px;">
                            <h2 style="
                                margin: 0 0 20px;
                                color: #111827;
                                text-align: center;
                            ">
                                Xác thực tài khoản
                            </h2>

                            <p style="
                                color: #4b5563;
                                font-size: 15px;
                                line-height: 1.6;
                            ">
                                Xin chào,
                            </p>

                            <p style="
                                color: #4b5563;
                                font-size: 15px;
                                line-height: 1.6;
                            ">
                                Bạn vừa yêu cầu xác thực tài khoản tại
                                <strong>Furniture Store</strong>.
                                Vui lòng sử dụng mã OTP bên dưới để tiếp tục.
                            </p>

                            <!-- OTP -->
                            <div style="
                                margin: 25px 0;
                                padding: 22px;
                                background-color: #f3f4f6;
                                border-radius: 8px;
                                text-align: center;
                            ">
                                <p style="
                                    margin: 0 0 12px;
                                    color: #6b7280;
                                    font-size: 12px;
                                    font-weight: bold;
                                    letter-spacing: 2px;
                                ">
                                    MÃ XÁC THỰC OTP
                                </p>

                                <div style="
                                    color: #111827;
                                    font-size: 34px;
                                    font-weight: bold;
                                    letter-spacing: 8px;
                                ">
                                    %s
                                </div>
                            </div>

                            <p style="
                                color: #dc2626;
                                font-size: 14px;
                                font-weight: bold;
                                text-align: center;
                            ">
                                Mã OTP có hiệu lực trong 5 phút.
                            </p>

                            <p style="
                                margin-top: 25px;
                                color: #6b7280;
                                font-size: 13px;
                                line-height: 1.6;
                            ">
                                Nếu bạn không thực hiện yêu cầu này,
                                vui lòng bỏ qua email.
                                Tuyệt đối không chia sẻ mã OTP với bất kỳ ai.
                            </p>
                        </div>

                        <!-- Footer -->
                        <div style="
                            padding: 18px;
                            background-color: #f9fafb;
                            border-top: 1px solid #e5e7eb;
                            color: #9ca3af;
                            font-size: 12px;
                            text-align: center;
                        ">
                            © 2026 Furniture Store. All rights reserved.
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(otp);

        send(recipient, "Mã OTP xác thực - Furniture Store", html, "text/html; charset=UTF-8");
    }

    public static void sendOrderConfirmation(String recipient, Order order) throws MessagingException {
        StringBuilder body = new StringBuilder()
                .append("Xin chào ").append(order.getReceiverName()).append(",\n\n")
                .append("Cảm ơn bạn đã đặt hàng tại Furniture Store.\n")
                .append("Mã đơn hàng: #").append(order.getOrderId()).append("\n\n")
                .append("Sản phẩm:\n");

        for (OrderDetail detail : order.getDetails()) {
            body.append("- ")
                    .append(detail.getProductName())
                    .append(" x ")
                    .append(detail.getQuantity())
                    .append(": ")
                    .append(formatMoney(detail.getSubtotal()))
                    .append('\n');
        }

        body.append("\nTổng tiền: ").append(formatMoney(order.getTotalAmount()))
                .append("\nNgười nhận: ").append(order.getReceiverName())
                .append("\nSố điện thoại: ").append(order.getReceiverPhone())
                .append("\nĐịa chỉ giao hàng: ").append(order.getShippingAddress())
                .append("\n\nĐơn hàng đang chờ xử lý. Cảm ơn bạn đã mua sắm!");

        send(
                recipient,
                "Xác nhận đơn hàng #" + order.getOrderId() + " - Furniture Store",
                body.toString(),
                "text/plain; charset=UTF-8");
    }

    private static void send(String recipient, String subject, String content, String contentType)
            throws MessagingException {
        Properties config = loadConfiguration();
        String host = required(config, "smtp.host");
        String username = required(config, "smtp.username");
        String password = required(config, "smtp.password");
        String from = config.getProperty("smtp.from");
        if (from == null || from.isBlank()) {
            from = username;
        }
        int port = smtpPort(config.getProperty("smtp.port", "587"));

        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", Integer.toString(port));
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.ssl.checkserveridentity", "true");
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
        message.setSubject(subject, StandardCharsets.UTF_8.name());
        message.setContent(content, contentType);
        Transport.send(message);
    }

    private static String formatMoney(BigDecimal amount) {
        return NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(amount) + " đ";
    }

    private static Properties loadConfiguration() {
        Properties config = new Properties();
        try (InputStream input = EmailUtil.class.getResourceAsStream("/smtp.properties")) {
            if (input == null) {
                throw new IllegalStateException(
                        "Thiếu src/main/resources/smtp.properties. Hãy sao chép file smtp.properties.example.");
            }
            config.load(new InputStreamReader(input, StandardCharsets.UTF_8));
            return config;
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc src/main/resources/smtp.properties.", e);
        }
    }

    private static String required(Properties config, String name) {
        String value = config.getProperty(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Thiếu cấu hình " + name + " trong smtp.properties.");
        }
        return value;
    }

    private static int smtpPort(String value) {
        try {
            int port = Integer.parseInt(value);
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("smtp.port phải nằm trong khoảng 1 đến 65535.", e);
        }
    }
}
