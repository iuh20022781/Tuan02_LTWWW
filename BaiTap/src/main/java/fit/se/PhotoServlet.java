package fit.se;

import fit.se.db.DBConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.*;

@WebServlet("/photo")
public class PhotoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idParam = req.getParameter("id");
        if (idParam == null) { resp.sendError(400, "Thiếu id"); return; }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT photo FROM contacts WHERE contact_id=?")) {

            ps.setLong(1, Long.parseLong(idParam));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    resp.setContentType("image/*");
                    try (OutputStream os = resp.getOutputStream()) {
                        rs.getBinaryStream(1).transferTo(os);
                    }
                } else {
                    resp.sendError(404, "Không tìm thấy ảnh");
                }
            }
        } catch (Exception e) {
            resp.sendError(500, e.getMessage());
        }
    }
}
