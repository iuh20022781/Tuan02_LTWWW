<%@ page contentType="text/html; charset=UTF-8" %>
<%
    String user = (String) session.getAttribute("user");
%>
<!DOCTYPE html>
<html lang="vi">
<head><meta charset="UTF-8"><title>Welcome</title></head>
<body>
<h2>Xin chào, <%= (user != null ? user : "Khách") %>!</h2>
<p>Bạn đã đăng nhập thành công.</p>
<p><a href="logout">Đăng xuất</a></p>
</body>
</html>
