package fit.se;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@WebServlet("/upload")
@MultipartConfig( // có thể tinh chỉnh thêm nếu muốn
        fileSizeThreshold = 1024 * 1024,     // 1MB: vượt ngưỡng sẽ ghi ra đĩa tạm
        maxFileSize = 1024L * 1024 * 100,    // 100MB cho 1 file
        maxRequestSize = 1024L * 1024 * 200  // 200MB cho cả request
)
public class UploadServlet extends HttpServlet {

    private Path ensureUploadDir() throws IOException {
        // Lưu dưới {catalina.base}/uploads để không phụ thuộc đường dẫn WAR exploded
        String base = System.getProperty("catalina.base", System.getProperty("user.dir"));
        Path uploadDir = Paths.get(base, "uploads");
        if (!Files.exists(uploadDir)) Files.createDirectories(uploadDir);
        return uploadDir;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Path uploadDir = ensureUploadDir();

        // Gom tất cả Part file: chấp nhận name="file" (nhiều input) và name="files" (multiple)
        List<Part> fileParts = new ArrayList<>();
        Collection<Part> parts = req.getParts();
        for (Part p : parts) {
            String name = p.getName();
            if (("file".equals(name) || "files".equals(name)) && p.getSize() > 0) {
                fileParts.add(p);
            }
        }

        List<String> results = new ArrayList<>();

        for (Part part : fileParts) {
            // Lấy tên file an toàn (chống path traversal)
            String submitted = part.getSubmittedFileName();
            String safeName = submitted == null ? ("file_" + System.nanoTime())
                    : Paths.get(submitted).getFileName().toString();

            Path target = uploadDir.resolve(safeName);

            // Ghi file
            part.write(target.toString());

            results.add(safeName + " (" + part.getSize() + " bytes) → " + target.toAbsolutePath());
        }

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>Kết quả upload</title>");
        out.println("<style>body{font-family:Arial,sans-serif;padding:24px} .ok{color:#0a7}</style></head><body>");
        out.println("<h2>Kết quả upload</h2>");

        if (results.isEmpty()) {
            out.println("<p>Không có file nào được chọn.</p>");
        } else {
            out.println("<ul>");
            for (String s : results) out.println("<li class='ok'>" + s + "</li>");
            out.println("</ul>");
        }

        out.println("<p>Thư mục lưu: <code>" + uploadDir.toAbsolutePath() + "</code></p>");
        out.println("<p><a href='upload.html'>← Quay lại Upload</a> | <a href='index.jsp'>Trang chủ</a></p>");
        out.println("</body></html>");
    }
}
