package controller.pub;

import java.io.IOException;

import controller.BaseController;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.SessionUtil;

@WebServlet("/logout")
public class LogoutController extends BaseController {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUtil.logout(request);
        redirect(request, response, "/home");
    }
}
