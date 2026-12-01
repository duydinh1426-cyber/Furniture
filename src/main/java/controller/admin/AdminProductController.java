package controller.admin;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import bo.CategoryBO;
import bo.ProductBO;
import controller.BaseController;
import exception.BusinessException;
import exception.DataAccessException;
import exception.ImageUploadException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import model.bean.Product;
import model.dto.PageResult;
import util.FlashUtil;
import util.ProductImageStorage;
import util.RequestUtil;
import validator.ProductValidator;

@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
@WebServlet(urlPatterns = {
        "/admin/products",
        "/admin/products/new",
        "/admin/products/edit",
        "/admin/products/save",
        "/admin/products/hide"
})
public class AdminProductController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final ProductBO productBO = new ProductBO();
    private final CategoryBO categoryBO = new CategoryBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/admin/products" -> showList(request, response);
            case "/admin/products/new" -> {
                Product product = new Product();
                product.setStatus("ACTIVE");
                showForm(request, response, product, Map.of(), null);
            }
            case "/admin/products/edit" -> showEditForm(request, response);
            default -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/admin/products/save" -> save(request, response);
            case "/admin/products/hide" -> hide(request, response);
            default -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = RequestUtil.getString(request, "keyword");
        int page = RequestUtil.getPage(request);
        PageResult<Product> result;
        try {
            result = productBO.getForAdmin(keyword, page);
        } catch (BusinessException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }
        prepareCommonAttributes(request);
        request.setAttribute("keyword", keyword);
        request.setAttribute("result", result);
        forward(request, response, "/WEB-INF/views/admin/product-list.jsp");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int productId = RequestUtil.getInt(request, "id", 0);
        if (productId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            showForm(request, response, productBO.getForEdit(productId), Map.of(), null);
        } catch (BusinessException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void save(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Part imagePart;
        try {
            imagePart = request.getPart("image");
        } catch (IllegalStateException e) {
            response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Ảnh sản phẩm không được vượt quá 5 MB.");
            return;
        }
        boolean hasNewImage = imagePart != null && imagePart.getSize() > 0;
        Map<String, String> errors = new LinkedHashMap<>();
        Product product = readProduct(request, errors);
        int productId = RequestUtil.getInt(request, "id", 0);
        if (productId <= 0) {
            productId = RequestUtil.getInt(request, "productId", 0);
        }

        if (productId > 0) {
            try {
                product.setImageUrl(productBO.getForEdit(productId).getImageUrl());
            } catch (BusinessException e) {
                showForm(request, response, product, errors, e.getMessage());
                return;
            }
        }
        ProductValidator.validate(product).forEach(errors::putIfAbsent);
        if (!errors.isEmpty()) {
            showForm(request, response, product, errors, null);
            return;
        }

        String originalImageUrl = product.getImageUrl();
        String uploadedImageUrl = null;
        try {
            if (hasNewImage) {
                uploadedImageUrl = ProductImageStorage.store(imagePart);
                product.setImageUrl(uploadedImageUrl);
            }
            if (productId > 0) {
                product.setProductId(productId);
                productBO.update(product);
            } else {
                productBO.create(product);
            }
            FlashUtil.set(request.getSession(true), "Đã lưu sản phẩm.");
            redirect(request, response, "/admin/products");
        } catch (ImageUploadException e) {
            errors.put("imageUrl", e.getMessage());
            product.setImageUrl(originalImageUrl);
            showForm(request, response, product, errors, null);
        } catch (BusinessException e) {
            ProductImageStorage.deleteManagedImage(uploadedImageUrl);
            product.setImageUrl(originalImageUrl);
            if (e.getField() == null) {
                showForm(request, response, product, errors, e.getMessage());
            } else {
                errors.put(e.getField(), e.getMessage());
                showForm(request, response, product, errors, null);
            }
        } catch (DataAccessException e) {
            ProductImageStorage.deleteManagedImage(uploadedImageUrl);
            throw e;
        }
    }

    private Product readProduct(HttpServletRequest request, Map<String, String> errors) {
        Product product = new Product();
        int productId = RequestUtil.getInt(request, "id", 0);
        if (productId <= 0) {
            productId = RequestUtil.getInt(request, "productId", 0);
        }
        product.setProductId(productId);
        product.setProductName(RequestUtil.getString(request, "productName"));
        product.setCategoryId(RequestUtil.getInt(request, "categoryId", 0));
        product.setDescription(RequestUtil.getString(request, "description"));
        String status = RequestUtil.getString(request, "status");
        if (!status.isEmpty()) {
            product.setStatus(status);
        }

        try {
            product.setPrice(RequestUtil.getBigDecimal(request, "price"));
        } catch (IllegalArgumentException e) {
            errors.put("price", "Giá sản phẩm phải là số hợp lệ.");
        }

        String stockQuantity = RequestUtil.getString(request, "stockQuantity");
        if (stockQuantity.isEmpty()) {
            errors.put("stockQuantity", "Vui lòng nhập số lượng tồn kho.");
            product.setStockQuantity(-1);
        } else {
            try {
                product.setStockQuantity(Integer.parseInt(stockQuantity));
            } catch (NumberFormatException e) {
                errors.put("stockQuantity", "Số lượng tồn kho phải là số nguyên.");
                product.setStockQuantity(-1);
            }
        }
        return product;
    }

    private void hide(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int productId = RequestUtil.getInt(request, "id", 0);
        if (productId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            productBO.hide(productId);
            FlashUtil.set(request.getSession(true), "Đã ẩn sản phẩm.");
        } catch (BusinessException e) {
            FlashUtil.set(request.getSession(true), e.getMessage());
        }
        redirect(request, response, "/admin/products");
    }

    private void showForm(
            HttpServletRequest request,
            HttpServletResponse response,
            Product product,
            Map<String, String> errors,
            String error) throws ServletException, IOException {
        prepareCommonAttributes(request);
        request.setAttribute("product", product);
        request.setAttribute("categories", categoryBO.getActive());
        request.setAttribute("errors", errors);
        if (error != null) {
            request.setAttribute("error", error);
        }
        forward(request, response, "/WEB-INF/views/admin/product-form.jsp");
    }
}
