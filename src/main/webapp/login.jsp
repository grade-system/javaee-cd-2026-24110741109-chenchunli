<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>登录 - 班级学生成绩管理</title>
  <style>
    body { font-family: "Microsoft YaHei", Arial, sans-serif; margin: 0; background: #f4f6f8; }
    .wrap { width: 360px; margin: 120px auto; background: #fff; border: 1px solid #d0d7de;
            border-radius: 8px; padding: 28px 30px 22px; box-shadow: 0 4px 16px rgba(0,0,0,.06); }
    h2 { margin: 0 0 6px; font-size: 20px; }
    .sub { color: #888; font-size: 12px; margin-bottom: 20px; }
    label { display: block; font-size: 13px; color: #444; margin: 12px 0 4px; }
    input[type=text], input[type=password] { width: 100%; box-sizing: border-box; padding: 8px 10px;
            border: 1px solid #c8d0d8; border-radius: 4px; font-size: 14px; }
    button { width: 100%; margin-top: 20px; padding: 9px; background: #1976d2; color: #fff;
             border: none; border-radius: 4px; font-size: 15px; cursor: pointer; }
    .err { background: #fdecea; color: #b71c1c; border: 1px solid #f5c6cb; border-radius: 4px;
           padding: 8px 10px; font-size: 13px; margin-bottom: 10px; }
    .ok { background: #e8f5e9; color: #2e7d32; border: 1px solid #c8e6c9; border-radius: 4px;
          padding: 8px 10px; font-size: 13px; margin-bottom: 10px; }
    .tip { color: #999; font-size: 12px; margin-top: 14px; line-height: 1.6; }
  </style>
</head>
<body>
<div class="wrap">
  <h2>班级学生成绩管理</h2>
  <div class="sub">JavaEE8 + Servlet + JSP + JDBC + Tomcat 9</div>

  <c:if test="${param.logout == 1}">
    <div class="ok">已退出登录</div>
  </c:if>
  <c:if test="${not empty error}">
    <div class="err">${error}</div>
  </c:if>

  <form method="post" action="${pageContext.request.contextPath}/login">
    <label>用户名</label>
    <input type="text" name="username" value="${username}" autocomplete="username" required>
    <label>密码</label>
    <input type="password" name="password" autocomplete="current-password" required>
    <button type="submit">登录</button>
  </form>

  <div class="tip">未登录访问成绩页会自动跳转到此页。<br/>初始账号见 db/class_score.sql（教师账号）。</div>
</div>
</body>
</html>
