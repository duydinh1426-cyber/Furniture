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
        String html = buildOrderConfirmationHtml(order);

        send(
                recipient,
                "Xác nhận đơn hàng #" + order.getOrderId() + " - Furniture Store",
                html,
                "text/html; charset=UTF-8");
    }

    private static String buildOrderConfirmationHtml(Order order) {
        String orderId = escapeHtml(String.valueOf(order.getOrderId()));

        StringBuilder rows = new StringBuilder();
        for (OrderDetail detail : order.getDetails()) {
            rows.append("""
                    <tr>
                        <td style="padding: 12px 10px; border-bottom: 1px solid #e5e7eb; color: #111827; font-size: 14px;">
                            """)
                    .append(escapeHtml(detail.getProductName()))
                    .append("""
                        </td>
                        <td style="padding: 12px 10px; border-bottom: 1px solid #e5e7eb; color: #4b5563; font-size: 14px; text-align: center;">
                            """)
                    .append(detail.getQuantity())
                    .append("""
                        </td>
                        <td style="padding: 12px 10px; border-bottom: 1px solid #e5e7eb; color: #111827; font-size: 14px; font-weight: bold; text-align: right; white-space: nowrap;">
                            """)
                    .append(escapeHtml(formatMoney(detail.getSubtotal())))
                    .append("""
                        </td>
                    </tr>
                    """);
        }

        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>
                <body style="margin: 0; padding: 30px 15px; background-color: #f3f4f6; font-family: Arial, Helvetica, sans-serif;">
                    <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 10px; overflow: hidden;">

                        <!-- Header -->
                        <div style="padding: 22px; text-align: center; background-color: #1f2937; color: #ffffff; font-size: 20px; font-weight: bold; letter-spacing: 1px;">
                            FURNITURE STORE
                        </div>

                        <!-- Content -->
                        <div style="padding: 35px 30px;">
                            <h2 style="margin: 0 0 8px; color: #111827; text-align: center;">
                                Đặt hàng thành công
                            </h2>
                            <p style="margin: 0 0 25px; color: #6b7280; font-size: 14px; text-align: center;">
                                Cảm ơn bạn đã mua sắm tại Furniture Store
                            </p>

                            <p style="margin: 0 0 12px; color: #4b5563; font-size: 15px; line-height: 1.6;">
                                Xin chào <strong>""")
                .append(escapeHtml(order.getReceiverName()))
                .append("""
                </strong>,
                            </p>
                            <p style="margin: 0 0 25px; color: #4b5563; font-size: 15px; line-height: 1.6;">
                                Chúng tôi đã nhận được đơn hàng của bạn và sẽ xử lý trong thời gian sớm nhất.
                            </p>

                            <!-- Order code -->
                            <div style="margin: 0 0 25px; padding: 18px; background-color: #f3f4f6; border-radius: 8px; text-align: center;">
                                <p style="margin: 0 0 8px; color: #6b7280; font-size: 12px; font-weight: bold; letter-spacing: 2px;">
                                    MÃ ĐƠN HÀNG
                                </p>
                                <div style="color: #111827; font-size: 26px; font-weight: bold; letter-spacing: 2px;">
                                    #""")
                .append(orderId)
                .append("""
                </div>
                            </div>

                            <!-- Products -->
                            <h3 style="margin: 0 0 10px; color: #111827; font-size: 16px;">
                                Chi tiết đơn hàng
                            </h3>
                            <table role="presentation" cellpadding="0" cellspacing="0" border="0" style="width: 100%; border-collapse: collapse;">
                                <thead>
                                    <tr style="background-color: #f9fafb;">
                                        <th style="padding: 10px; border-bottom: 2px solid #e5e7eb; color: #6b7280; font-size: 12px; text-align: left; letter-spacing: 1px;">SẢN PHẨM</th>
                                        <th style="padding: 10px; border-bottom: 2px solid #e5e7eb; color: #6b7280; font-size: 12px; text-align: center; letter-spacing: 1px;">SL</th>
                                        <th style="padding: 10px; border-bottom: 2px solid #e5e7eb; color: #6b7280; font-size: 12px; text-align: right; letter-spacing: 1px;">THÀNH TIỀN</th>
                                    </tr>
                                </thead>
                                <tbody>
                """)
                .append(rows)
                .append("""
                                </tbody>
                                <tfoot>
                                    <tr>
                                        <td colspan="2" style="padding: 16px 10px 0; color: #111827; font-size: 16px; font-weight: bold; text-align: right;">
                                            Tổng tiền
                                        </td>
                                        <td style="padding: 16px 10px 0; color: #dc2626; font-size: 18px; font-weight: bold; text-align: right; white-space: nowrap;">
                                            """)
                .append(escapeHtml(formatMoney(order.getTotalAmount())))
                .append("""
                                        </td>
                                    </tr>
                                </tfoot>
                            </table>

                            <!-- Shipping info -->
                            <h3 style="margin: 30px 0 10px; color: #111827; font-size: 16px;">
                                Thông tin giao hàng
                            </h3>
                            <table role="presentation" cellpadding="0" cellspacing="0" border="0" style="width: 100%; border-collapse: collapse; background-color: #f9fafb; border-radius: 8px;">
                                <tr>
                                    <td style="padding: 12px 16px 6px; width: 120px; color: #6b7280; font-size: 14px; vertical-align: top;">Người nhận</td>
                                    <td style="padding: 12px 16px 6px; color: #111827; font-size: 14px; font-weight: bold;">""")
                .append(escapeHtml(order.getReceiverName()))
                .append("""
                </td>
                                </tr>
                                <tr>
                                    <td style="padding: 6px 16px; color: #6b7280; font-size: 14px; vertical-align: top;">Điện thoại</td>
                                    <td style="padding: 6px 16px; color: #111827; font-size: 14px;">""")
                .append(escapeHtml(order.getReceiverPhone()))
                .append("""
                </td>
                                </tr>
                                <tr>
                                    <td style="padding: 6px 16px 12px; color: #6b7280; font-size: 14px; vertical-align: top;">Địa chỉ</td>
                                    <td style="padding: 6px 16px 12px; color: #111827; font-size: 14px; line-height: 1.5;">""")
                .append(escapeHtml(order.getShippingAddress()))
                .append("""
                </td>
                                </tr>
                            </table>

                            <!-- Status -->
                            <div style="margin: 25px 0 0; padding: 14px; background-color: #fffbeb; border-left: 4px solid #f59e0b; border-radius: 4px; color: #92400e; font-size: 14px; line-height: 1.6;">
                                Trạng thái: <strong>Đang chờ xử lý</strong>. Chúng tôi sẽ liên hệ với bạn khi đơn hàng được xác nhận.
                            </div>

                            <p style="margin: 25px 0 0; color: #6b7280; font-size: 13px; line-height: 1.6;">
                                Nếu bạn có bất kỳ thắc mắc nào về đơn hàng, vui lòng phản hồi email này.
                            </p>
                        </div>

                        <!-- Footer -->
                        <div style="padding: 18px; background-color: #f9fafb; border-top: 1px solid #e5e7eb; color: #9ca3af; font-size: 12px; text-align: center;">
                            © 2026 Furniture Store. All rights reserved.
                        </div>
                    </div>
                </body>
                </html>
                """);

        return html.toString();
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&' -> escaped.append("&amp;");
                case '<' -> escaped.append("&lt;");
                case '>' -> escaped.append("&gt;");
                case '"' -> escaped.append("&quot;");
                case '\'' -> escaped.append("&#39;");
                default -> escaped.append(c);
            }
        }
        return escaped.toString();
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