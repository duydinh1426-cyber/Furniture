package controller.pub;

import java.io.IOException;

import bo.ProductBO;
import controller.BaseController;
import exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.Product;
import util.RequestUtil;

@WebServlet("/product")
public class ProductDetailController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final ProductBO productBO = new ProductBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int productId = RequestUtil.getInt(request, "id", 0);
        if (productId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Product product = productBO.getDetail(productId);
            prepareCommonAttributes(request);
            request.setAttribute("product", product);
            forward(request, response, "/WEB-INF/views/public/product-detail.jsp");
        } catch (BusinessException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
