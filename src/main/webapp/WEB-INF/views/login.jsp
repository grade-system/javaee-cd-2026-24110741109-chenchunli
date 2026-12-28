<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>登录 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="login-wrap">
  <div class="login-box">
    <h1>学生成绩管理系统</h1>
    <p class="sub">管理员 / 教师 / 学生 三类角色统一登录入口</p>

    <c:if test="${param.logout == 1}">
      <div class="alert alert-ok">已退出登录</div>
    </c:if>
    <c:if test="${not empty error}">
      <div class="alert alert-error">${error}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
      <div class="form-row">
        <label>用户名</label>
        <input type="text" name="username" value="${username}" placeholder="登录名或学号" autocomplete="username">
      </div>
      <div class="form-row">
        <label>密码</label>
        <input type="password" name="password" placeholder="登录密码" autocomplete="current-password">
      </div>
      <button type="submit" class="btn btn-primary">登录</button>
    </form>

    <div class="login-hint">
      初始账号（口令均为 123456，登录后请及时修改）：<br>
      管理员 admin　教师 teacher　学生 24110741101
    </div>
  </div>
</div>
</body>
</html>
