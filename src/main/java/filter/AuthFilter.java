package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.SessionUtil;

import java.io.IOException;

/** Chặn guest vào các trang cần đăng nhập (giỏ hàng, thanh toán, đơn hàng, hồ sơ). */
@WebFilter(urlPatterns = {"/cart/*", "/checkout", "/orders/*", "/profile"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if (!SessionUtil.isLoggedIn(req.getSession(false))) {
            SessionUtil.saveRedirectUrl(req);
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Không cho trình duyệt cache trang riêng tư (bấm Back sau khi đăng xuất)
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
        chain.doFilter(request, response);
    }
}