package controller.pub;

import java.io.IOException;
import java.math.BigDecimal;

import controller.BaseServlet;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.dto.PageResult;
import model.dto.ProductFilter;
import model.bean.Product;
import model.bo.ProductBO;

@WebServlet("/products")
public class ProductListServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 12;

    private final ProductBO productBO = new ProductBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProductFilter filter;
        try {
            filter = readFilter(request);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        PageResult<Product> result;
        try {
            result = productBO.search(filter);
        } catch (BusinessException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }
        prepareCommonAttributes(request);
        request.setAttribute("result", result);
        request.setAttribute("filter", filter);
        forward(request, response, "/WEB-INF/views/public/product-list.jsp");
    }

    private ProductFilter readFilter(HttpServletRequest request) {
        ProductFilter filter = new ProductFilter();
        filter.setKeyword(getString(request, "keyword"));
        filter.setPage(getPage(request));
        filter.setSize(PAGE_SIZE);

        String categoryId = getString(request, "categoryId");
        if (!categoryId.isEmpty()) {
            int parsedCategoryId = Integer.parseInt(categoryId);
            if (parsedCategoryId <= 0) {
                throw new IllegalArgumentException("categoryId must be positive.");
            }
            filter.setCategoryId(parsedCategoryId);
        }

        BigDecimal minPrice = getBigDecimal(request, "minPrice");
        BigDecimal maxPrice = getBigDecimal(request, "maxPrice");
        filter.setMinPrice(minPrice);
        filter.setMaxPrice(maxPrice);
        return filter;
    }
}
