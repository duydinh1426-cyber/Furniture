package bo;

import java.util.List;
import java.util.Objects;

import exception.BusinessException;
import model.bean.Category;
import model.bean.Product;
import model.dao.CategoryDAO;
import model.dao.ProductDAO;
import model.dto.PageResult;
import model.dto.ProductFilter;

public class ProductBO {
    private static final int ADMIN_PAGE_SIZE = 10;

    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;

    public ProductBO() {
        this(new ProductDAO(), new CategoryDAO());
    }

    public ProductBO(ProductDAO productDAO, CategoryDAO categoryDAO) {
        this.productDAO = Objects.requireNonNull(productDAO, "productDAO must not be null");
        this.categoryDAO = Objects.requireNonNull(categoryDAO, "categoryDAO must not be null");
    }

    public List<Product> getLatest(int limit) throws BusinessException {
        if (limit <= 0) {
            throw new BusinessException("limit", "Số lượng sản phẩm cần lấy phải lớn hơn 0.");
        }
        return productDAO.findLatest(limit);
    }

    public PageResult<Product> search(ProductFilter filter) throws BusinessException {
        if (filter == null) {
            throw new BusinessException("filter", "Điều kiện tìm kiếm không hợp lệ.");
        }
        validatePage(filter.getPage(), filter.getSize());
        PageResult<Product> result = new PageResult<>();
        result.setItems(productDAO.search(filter));
        result.setPage(filter.getPage());
        result.setSize(filter.getSize());
        result.setTotalItems(productDAO.count(filter));
        return result;
    }

    public Product getDetail(int id) throws BusinessException {
        Product product = productDAO.findById(id)
                .orElseThrow(() -> new BusinessException("Sản phẩm không tồn tại hoặc không còn kinh doanh."));
        if (!"ACTIVE".equals(product.getStatus())) {
            throw new BusinessException("Sản phẩm không tồn tại hoặc không còn kinh doanh.");
        }
        return product;
    }

    public PageResult<Product> getForAdmin(String keyword, int page) throws BusinessException {
        validatePage(page, ADMIN_PAGE_SIZE);
        PageResult<Product> result = new PageResult<>();
        result.setItems(productDAO.findAllForAdmin(keyword, page, ADMIN_PAGE_SIZE));
        result.setPage(page);
        result.setSize(ADMIN_PAGE_SIZE);
        result.setTotalItems(productDAO.countForAdmin(keyword));
        return result;
    }

    public Product getForEdit(int id) throws BusinessException {
        return productDAO.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy sản phẩm."));
    }

    public int create(Product product) throws BusinessException {
        if (product == null) {
            throw new BusinessException("product", "Thông tin sản phẩm không hợp lệ.");
        }
        requireActiveCategory(product.getCategoryId());
        if (product.getStatus() == null) {
            product.setStatus("ACTIVE");
        }
        validateProductStatus(product.getStatus());
        return productDAO.insert(product);
    }

    public void update(Product product) throws BusinessException {
        if (product == null) {
            throw new BusinessException("product", "Thông tin sản phẩm không hợp lệ.");
        }
        Product existing = productDAO.findById(product.getProductId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy sản phẩm."));
        requireActiveCategory(product.getCategoryId());
        if (product.getStatus() == null) {
            product.setStatus(existing.getStatus());
        }
        validateProductStatus(product.getStatus());
        if (!productDAO.update(product)) {
            throw new BusinessException("Không thể cập nhật sản phẩm.");
        }
    }

    public void hide(int id) throws BusinessException {
        Product product = productDAO.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy sản phẩm."));
        if ("INACTIVE".equals(product.getStatus())) {
            return;
        }
        if (!productDAO.updateStatus(id, "INACTIVE")) {
            throw new BusinessException("Không thể ẩn sản phẩm.");
        }
    }

    private void requireActiveCategory(int categoryId) throws BusinessException {
        Category category = categoryDAO.findById(categoryId)
                .orElseThrow(() -> new BusinessException("categoryId", "Danh mục không tồn tại hoặc đã bị ẩn."));
        if (!category.isStatus()) {
            throw new BusinessException("categoryId", "Danh mục không tồn tại hoặc đã bị ẩn.");
        }
    }

    private void validateProductStatus(String status) throws BusinessException {
        if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            throw new BusinessException("status", "Trạng thái sản phẩm không hợp lệ.");
        }
    }

    private void validatePage(int page, int size) throws BusinessException {
        if (page < 1) {
            throw new BusinessException("page", "Số trang phải lớn hơn hoặc bằng 1.");
        }
        if (size <= 0) {
            throw new BusinessException("size", "Kích thước trang phải lớn hơn 0.");
        }
    }
}
