package bo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import exception.BusinessException;
import model.bean.Cart;
import model.bean.CartDetail;
import model.bean.Product;
import model.dao.CartDAO;
import model.dao.ProductDAO;
import model.dto.CartItemDTO;

public class CartBO {
    private final CartDAO cartDAO;
    private final ProductDAO productDAO;

    public CartBO() {
        this(new CartDAO(), new ProductDAO());
    }

    public CartBO(CartDAO cartDAO, ProductDAO productDAO) {
        this.cartDAO = Objects.requireNonNull(cartDAO, "cartDAO must not be null");
        this.productDAO = Objects.requireNonNull(productDAO, "productDAO must not be null");
    }

    public List<CartItemDTO> getCart(int userId) {
        return cartDAO.findByUserId(userId)
                .map(cart -> cartDAO.findItems(cart.getCartId()))
                .orElseGet(List::of);
    }

    public void addToCart(int userId, int productId, int quantity) throws BusinessException {
        requirePositiveQuantity(quantity);
        Product product = getActiveProduct(productId);
        Optional<Cart> cart = cartDAO.findByUserId(userId);
        CartDetail current = cart
                .flatMap(existing -> cartDAO.findItem(existing.getCartId(), productId))
                .orElse(null);
        int newQuantity = quantity;
        if (current != null) {
            try {
                newQuantity = Math.addExact(current.getQuantity(), quantity);
            } catch (ArithmeticException e) {
                throw new BusinessException("quantity", "Số lượng sản phẩm vượt quá giới hạn.");
            }
        }
        ensureAvailable(product, newQuantity);
        int cartId = cart.map(Cart::getCartId).orElseGet(() -> cartDAO.create(userId));

        if (current == null) {
            if (!cartDAO.insertItem(cartId, productId, quantity)) {
                throw new BusinessException("Không thể thêm sản phẩm vào giỏ hàng.");
            }
        } else if (!cartDAO.updateQuantity(cartId, productId, newQuantity)) {
            throw new BusinessException("Không thể cập nhật số lượng sản phẩm trong giỏ hàng.");
        }
    }

    public void updateQuantity(int userId, int productId, int quantity) throws BusinessException {
        requirePositiveQuantity(quantity);
        Cart cart = cartDAO.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Giỏ hàng không tồn tại."));
        if (cartDAO.findItem(cart.getCartId(), productId).isEmpty()) {
            throw new BusinessException("Sản phẩm không có trong giỏ hàng.");
        }
        Product product = getActiveProduct(productId);
        ensureAvailable(product, quantity);
        if (!cartDAO.updateQuantity(cart.getCartId(), productId, quantity)) {
            throw new BusinessException("Không thể cập nhật số lượng sản phẩm trong giỏ hàng.");
        }
    }

    public void remove(int userId, int productId) throws BusinessException {
        Cart cart = cartDAO.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Giỏ hàng không tồn tại."));
        if (!cartDAO.deleteItem(cart.getCartId(), productId)) {
            throw new BusinessException("Sản phẩm không có trong giỏ hàng.");
        }
    }

    public BigDecimal calcTotal(List<CartItemDTO> items) {
        Objects.requireNonNull(items, "items must not be null");
        BigDecimal total = BigDecimal.ZERO;
        for (CartItemDTO item : items) {
            Objects.requireNonNull(item, "cart item must not be null");
            if (item.getPrice() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Cart item price and quantity must be valid.");
            }
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public int countItems(int userId) {
        return cartDAO.findByUserId(userId)
                .map(cart -> cartDAO.countItems(cart.getCartId()))
                .orElse(0);
    }

    private Product getActiveProduct(int productId) throws BusinessException {
        Product product = productDAO.findById(productId)
                .orElseThrow(() -> new BusinessException("Sản phẩm không tồn tại hoặc không còn kinh doanh."));
        if (!"ACTIVE".equals(product.getStatus())) {
            throw new BusinessException("Sản phẩm không tồn tại hoặc không còn kinh doanh.");
        }
        return product;
    }

    private void ensureAvailable(Product product, int quantity) throws BusinessException {
        if (quantity > product.getStockQuantity()) {
            throw new BusinessException(
                    "quantity",
                    "Sản phẩm " + product.getProductName() + " chỉ còn "
                            + product.getStockQuantity() + " sản phẩm.");
        }
    }

    private void requirePositiveQuantity(int quantity) throws BusinessException {
        if (quantity <= 0) {
            throw new BusinessException("quantity", "Số lượng phải lớn hơn 0.");
        }
    }
}
