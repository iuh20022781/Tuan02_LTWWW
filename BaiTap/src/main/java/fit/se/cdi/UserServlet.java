package fit.se.cdi;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/users")
public class UserServlet extends HttpServlet {

    @Inject
    private UserService userService;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");

        String idParam = req.getParameter("id");
        PrintWriter out = resp.getWriter();

        if (idParam != null) {
            try {
                long id = Long.parseLong(idParam);
                User u = userService.findById(id);
                if (u == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\":\"User not found\"}");
                    return;
                }
                out.print(gson.toJson(u));
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\":\"Invalid id\"}");
            }
            return;
        }

        // Không có id -> trả list
        List<User> users = userService.findAll();
        out.print(gson.toJson(users));
    }
}
