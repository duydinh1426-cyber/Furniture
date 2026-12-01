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
import java.util.List;

@WebServlet("/home")
public class HomeController extends BaseController {
    private static final long serialVersionUID = 1L;
    private static final int LATEST_PRODUCT_LIMIT = 8;

    private final ProductBO productBO = new ProductBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        prepareCommonAttributes(request);
        List<Product> latestProducts = null;
		try {
			latestProducts = productBO.getLatest(LATEST_PRODUCT_LIMIT);
		} catch (BusinessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        request.setAttribute("latestProducts", latestProducts);
        forward(request, response, "/WEB-INF/views/public/home.jsp");
    }
}
