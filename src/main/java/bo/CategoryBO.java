package bo;

import java.util.List;

import exception.BusinessException;
import model.bean.Category;
import model.dao.CategoryDAO;
import util.ValidationUtil;

public class CategoryBO {
    private final CategoryDAO categoryDAO;

    public CategoryBO() {
        this(new CategoryDAO());
    }

    public CategoryBO(CategoryDAO categoryDAO) {
        this.categoryDAO = categoryDAO;
    }

    public List<Category> getActive() {
        return categoryDAO.findActive();
    }

    public List<Category> getAll() {
        return categoryDAO.findAll();
    }

    public Category getById(int id) throws BusinessException {
        Category category = categoryDAO.findById(id);
        if (category == null) {
            throw new BusinessException("Không tìm thấy danh mục.");
        }
        return category;
    }

    public void create(String name) throws BusinessException {
        String normalizedName = normalizeName(name);
        if (categoryDAO.existsByName(normalizedName)) {
            throw new BusinessException("categoryName", "Tên danh mục đã được sử dụng.");
        }

        Category category = new Category();
        category.setCategoryName(normalizedName);
        category.setStatus(true);
        if (categoryDAO.insert(category) == 0) {
            throw new BusinessException("Không thể tạo danh mục.");
        }
    }

    public void rename(int id, String name) throws BusinessException {
        Category category = getById(id);
        String normalizedName = normalizeName(name);
        boolean sameName = category.getCategoryName().equalsIgnoreCase(normalizedName);
        if (!sameName && categoryDAO.existsByName(normalizedName)) {
            throw new BusinessException("categoryName", "Tên danh mục đã được sử dụng.");
        }
        if (sameName) {
            return;
        }
        category.setCategoryName(normalizedName);
        if (!categoryDAO.update(category)) {
            throw new BusinessException("Không thể cập nhật danh mục.");
        }
    }

    public void toggleStatus(int id) throws BusinessException {
        Category category = getById(id);
        if (!categoryDAO.updateStatus(id, !category.isStatus())) {
            throw new BusinessException("Không thể cập nhật trạng thái danh mục.");
        }
    }

    private String normalizeName(String name) throws BusinessException {
        if (ValidationUtil.isBlank(name)) {
            throw new BusinessException("categoryName", "Vui lòng nhập tên danh mục.");
        }
        String normalizedName = name.trim();
        if (!ValidationUtil.maxLength(normalizedName, 100)) {
            throw new BusinessException("categoryName", "Tên danh mục không được vượt quá 100 ký tự.");
        }
        return normalizedName;
    }
}
