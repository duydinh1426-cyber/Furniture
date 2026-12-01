package validator;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import model.dto.CheckoutForm;
import util.ValidationUtil;

public final class CheckoutValidator {
    private CheckoutValidator() {
    }

    public static Map<String, String> validate(CheckoutForm form) {
        Objects.requireNonNull(form, "form must not be null");
        Map<String, String> errors = new LinkedHashMap<>();

        String receiverName = form.getReceiverName();
        if (ValidationUtil.isBlank(receiverName)) {
            errors.put("receiverName", "Vui lòng nhập tên người nhận.");
        } else if (!ValidationUtil.maxLength(receiverName, 100)) {
            errors.put("receiverName", "Tên người nhận không được vượt quá 100 ký tự.");
        }

        String receiverPhone = form.getReceiverPhone();
        if (ValidationUtil.isBlank(receiverPhone)) {
            errors.put("receiverPhone", "Vui lòng nhập số điện thoại.");
        } else if (!ValidationUtil.isPhone(receiverPhone)) {
            errors.put("receiverPhone", "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0.");
        }

        String shippingAddress = form.getShippingAddress();
        if (ValidationUtil.isBlank(shippingAddress)) {
            errors.put("shippingAddress", "Vui lòng nhập địa chỉ giao hàng.");
        } else if (!ValidationUtil.maxLength(shippingAddress, 255)) {
            errors.put("shippingAddress", "Địa chỉ không được vượt quá 255 ký tự.");
        }
        return errors;
    }
}
