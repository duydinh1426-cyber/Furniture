package controller.admin;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import bo.CategoryBO;
import controller.BaseController;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.FlashUtil;
import util.RequestUtil;

@WebServlet(urlPatterns = {
        "/admin/categories",
        "/admin/categories/save",
        "/admin/categories/toggle"
})
public class AdminCategoryController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final CategoryBO categoryBO = new CategoryBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"/admin/categories".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        showList(request, response, Map.of(), null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/admin/categories/save" -> save(request, response);
            case "/admin/categories/toggle" -> toggle(request, response);
            default -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    private void save(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = RequestUtil.getString(request, "name");
        int categoryId = RequestUtil.getInt(request, "id", 0);
        try {
            if (categoryId > 0) {
                categoryBO.rename(categoryId, name);
            } else {
                categoryBO.create(name);
            }
            FlashUtil.set(request.getSession(true), "Đã lưu danh mục.");
            redirect(request, response, "/admin/categories");
        } catch (BusinessException e) {
            Map<String, String> errors = new LinkedHashMap<>();
            String error = null;
            if (e.getField() == null) {
                error = e.getMessage();
            } else {
                errors.put(e.getField(), e.getMessage());
            }
            request.setAttribute("categoryName", name);
            showList(request, response, errors, error);
        }
    }

    private void toggle(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int categoryId = RequestUtil.getInt(request, "id", 0);
        if (categoryId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            categoryBO.toggleStatus(categoryId);
            FlashUtil.set(request.getSession(true), "Đã cập nhật trạng thái danh mục.");
        } catch (BusinessException e) {
            FlashUtil.set(request.getSession(true), e.getMessage());
        }
        redirect(request, response, "/admin/categories");
    }

    private void showList(
            HttpServletRequest request,
            HttpServletResponse response,
            Map<String, String> errors,
            String error) throws ServletException, IOException {
        prepareCommonAttributes(request);
        request.setAttribute("categories", categoryBO.getAll());
        request.setAttribute("errors", errors);
        if (error != null) {
            request.setAttribute("error", error);
        }
        forward(request, response, "/WEB-INF/views/admin/category-list.jsp");
    }
}
