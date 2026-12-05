package validator;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import model.bean.Order;

public final class CheckoutValidator {
    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");

    private CheckoutValidator() {
    }

    public static Map<String, String> validate(Order form) {
        Map<String, String> errors = new LinkedHashMap<>();

        String receiverName = form.getReceiverName();
        if (receiverName == null || receiverName.isBlank()) {
            errors.put("receiverName", "Vui lòng nhập tên người nhận.");
        } else if (receiverName.length() > 100) {
            errors.put("receiverName", "Tên người nhận không được vượt quá 100 ký tự.");
        }

        String receiverPhone = form.getReceiverPhone();
        if (receiverPhone == null || receiverPhone.isBlank()) {
            errors.put("receiverPhone", "Vui lòng nhập số điện thoại.");
        } else if (!PHONE.matcher(receiverPhone.trim()).matches()) {
            errors.put("receiverPhone", "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0.");
        }

        String shippingAddress = form.getShippingAddress();
        if (shippingAddress == null || shippingAddress.isBlank()) {
            errors.put("shippingAddress", "Vui lòng nhập địa chỉ giao hàng.");
        } else if (shippingAddress.length() > 255) {
            errors.put("shippingAddress", "Địa chỉ không được vượt quá 255 ký tự.");
        }
        return errors;
    }
}
