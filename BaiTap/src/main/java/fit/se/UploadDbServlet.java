package fit.se;

import fit.se.db.DBConnection;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.Optional;

@WebServlet(name="uploadDbServlet", value="/upload-db")
@MultipartConfig( // điều chỉnh nếu cần
        fileSizeThreshold = 1024 * 1024,         // 1MB
        maxFileSize = 1024L * 1024 * 50,         // 50MB/file
        maxRequestSize = 1024L * 1024 * 60       // 60MB/request
)
public class UploadDbServlet extends HttpServlet {

    private Path exportDir; // thư mục ghi file ra đĩa để kiểm tra

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        // Thư mục mặc định: {catalina.base}/uploads-db  (an toàn, không hard-code ổ T:)
        String base = System.getProperty("catalina.base", System.getProperty("user.dir"));
        exportDir = Paths.get(base, "uploads-db");
        try {
            Files.createDirectories(exportDir);
        } catch (IOException e) {
            throw new ServletException("Không tạo được thư mục xuất file: " + exportDir, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String firstName = Optional.ofNullable(req.getParameter("firstName")).orElse("").trim();
        String lastName  = Optional.ofNullable(req.getParameter("lastName")).orElse("").trim();

        Part filePart = req.getPart("photo");
        String message;

        if (firstName.isEmpty() || lastName.isEmpty() || filePart == null || filePart.getSize() == 0) {
            message = "Vui lòng nhập đầy đủ thông tin và chọn file ảnh.";
            forwardMessage(req, resp, message);
            return;
        }

        // Lưu vào DB
        try (Connection conn = DBConnection.getConnection();
             InputStream is = filePart.getInputStream()) {

            String sql = "INSERT INTO contacts (first_name, last_name, photo) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, firstName);
                ps.setString(2, lastName);
                ps.setBlob(3, is);
                int row = ps.executeUpdate();

                if (row > 0) {
                    // Lấy id vừa tạo, đọc lại blob -> ghi ra đĩa để bạn kiểm tra
                    long id;
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        id = rs.getLong(1);
                    }

                    // đọc lại blob
                    try (PreparedStatement sel = conn.prepareStatement(
                            "SELECT photo FROM contacts WHERE contact_id=?")) {
                        sel.setLong(1, id);
                        try (ResultSet rs = sel.executeQuery()) {
                            if (rs.next()) {
                                try (InputStream in = rs.getBinaryStream("photo")) {
                                    // Tên file xuất: firstname_lastname_id.ext (nếu biết ext)
                                    String original = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
                                    String ext = "";
                                    int dot = original.lastIndexOf('.');
                                    if (dot >= 0) ext = original.substring(dot); // .png, .jpg
                                    Path target = exportDir.resolve(firstName + "_" + lastName + "_" + id + ext);
                                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                                }
                            }
                        }
                    }

                    message = "Đã upload và lưu vào database thành công.";
                } else {
                    message = "Không thể lưu dữ liệu.";
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            message = "LỖI SQL: " + e.getMessage();
        }

        forwardMessage(req, resp, message);
    }

    private void forwardMessage(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("message", message);
        getServletContext().getRequestDispatcher("/message").forward(req, resp);
    }
}
