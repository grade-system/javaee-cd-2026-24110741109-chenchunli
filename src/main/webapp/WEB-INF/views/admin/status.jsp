<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>系统状态 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="../common/header.jspf" %>
<div class="container">
  <h2>系统状态</h2>

  <c:if test="${connected}">
    <div class="alert alert-ok">数据库连接正常</div>
  </c:if>
  <c:if test="${not connected}">
    <div class="alert alert-error">数据库连接失败：${dbError}</div>
  </c:if>

  <div class="card">
    <table>
      <tr><th style="width:180px;">项目</th><th>值</th></tr>
      <tr><td>应用</td><td>scoreweb（学生成绩管理系统）</td></tr>
      <tr><td>上下文路径</td><td>${contextPath}</td></tr>
      <tr><td>数据库连接</td>
        <td>
          <c:choose>
            <c:when test="${connected}"><span class="badge-pass">已连接</span></c:when>
            <c:otherwise><span class="badge-fail">未连接</span></c:otherwise>
          </c:choose>
        </td>
      </tr>
      <tr><td>数据库地址</td><td>${dbUrl}</td></tr>
      <tr><td>数据库账号</td><td>${dbUser}</td></tr>
      <tr><td>用户数</td><td>${userCount}</td></tr>
      <tr><td>成绩记录数</td><td>${recordCount}</td></tr>
      <tr><td>Java 版本</td><td>${javaVersion}</td></tr>
      <tr><td>容器</td><td>${serverInfo}</td></tr>
      <tr><td>检查时间</td><td>${checkTime}</td></tr>
    </table>
  </div>

  <p style="color:#7b8794;font-size:13px;">
    健康检查接口：<a href="${pageContext.request.contextPath}/health" target="_blank">${pageContext.request.contextPath}/health</a>（返回 JSON，未登录也可访问）
  </p>
</div>
<%@ include file="../common/footer.jspf" %>
