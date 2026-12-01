package validator;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import model.bean.Product;
import util.ValidationUtil;

public final class ProductValidator {
    private static final int MAX_TEXT_BYTES = 65_535;

    private ProductValidator() {
    }

    public static Map<String, String> validate(Product product) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (product == null) {
            errors.put("product", "Thông tin sản phẩm không hợp lệ.");
            return errors;
        }

        String productName = product.getProductName();
        if (ValidationUtil.isBlank(productName)) {
            errors.put("productName", "Vui lòng nhập tên sản phẩm.");
        } else if (!ValidationUtil.maxLength(productName, 150)) {
            errors.put("productName", "Tên sản phẩm không được vượt quá 150 ký tự.");
        }

        if (product.getCategoryId() <= 0) {
            errors.put("categoryId", "Vui lòng chọn danh mục.");
        }

        BigDecimal price = product.getPrice();
        if (price == null) {
            errors.put("price", "Vui lòng nhập giá sản phẩm.");
        } else if (price.compareTo(BigDecimal.ZERO) < 0) {
            errors.put("price", "Giá sản phẩm không được nhỏ hơn 0.");
        }

        if (product.getStockQuantity() < 0) {
            errors.put("stockQuantity", "Tồn kho không được nhỏ hơn 0.");
        }

        String description = product.getDescription();
        if (description != null && description.getBytes(StandardCharsets.UTF_8).length > MAX_TEXT_BYTES) {
            errors.put("description", "Mô tả vượt quá dung lượng cho phép.");
        }

        String imageUrl = product.getImageUrl();
        if (!ValidationUtil.maxLength(imageUrl, 500)) {
            errors.put("imageUrl", "Đường dẫn hình ảnh không được vượt quá 500 ký tự.");
        }
        return errors;
    }
}
