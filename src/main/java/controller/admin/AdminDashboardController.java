package controller.admin;

import java.io.IOException;

import bo.OrderBO;
import controller.BaseController;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/dashboard")
public class AdminDashboardController extends BaseController {
    private static final long serialVersionUID = 1L;

    private final OrderBO orderBO = new OrderBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        prepareCommonAttributes(request);
        request.setAttribute("stats", orderBO.getStats());
        forward(request, response, "/WEB-INF/views/admin/dashboard.jsp");
    }
}
