package fit.se;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/hello")
public class HelloServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        String user = (String) req.getSession().getAttribute("user");
        out.println("<h2>Hello Servlet (Jakarta)</h2>");
        out.println("<p>User: " + (user != null ? user : "anonymous") + "</p>");
    }
}
