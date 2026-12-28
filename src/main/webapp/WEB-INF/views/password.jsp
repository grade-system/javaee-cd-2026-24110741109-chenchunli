<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>修改密码 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="common/header.jspf" %>
<div class="container">
  <h2>修改密码</h2>

  <c:if test="${not empty msg}">
    <div class="alert alert-ok">${msg}</div>
  </c:if>
  <c:if test="${not empty error}">
    <div class="alert alert-error">${error}</div>
  </c:if>

  <div class="card" style="max-width:480px;">
    <form method="post" action="${pageContext.request.contextPath}/password">
      <div class="form-row">
        <label>原密码</label>
        <input type="password" name="oldPassword" autocomplete="current-password">
      </div>
      <div class="form-row">
        <label>新密码（至少 6 位）</label>
        <input type="password" name="newPassword" autocomplete="new-password">
      </div>
      <div class="form-row">
        <label>确认新密码</label>
        <input type="password" name="confirmPassword" autocomplete="new-password">
      </div>
      <div class="form-actions">
        <button type="submit" class="btn btn-primary">保存</button>
        <a class="btn" href="${pageContext.request.contextPath}${sessionScope.loginUser.homePath()}">返回</a>
      </div>
    </form>
  </div>
</div>
<%@ include file="common/footer.jspf" %>
