<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
  <title>修改成绩 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="common/header.jspf" %>
<div class="container">
  <h2>修改成绩</h2>

  <c:if test="${not empty error}">
    <div class="alert alert-error">${error}</div>
  </c:if>

  <div class="card" style="max-width:560px;">
    <div class="form-row">
      <label>学生</label>
      <div>${record.studentNo} - ${record.studentName}（${record.className}）</div>
    </div>
    <div class="form-row">
      <label>科目</label>
      <div>${record.subject}</div>
    </div>
    <div class="form-row">
      <label>当前分数</label>
      <div>${record.score}</div>
    </div>

    <form method="post" action="${pageContext.request.contextPath}/scores">
      <input type="hidden" name="action" value="update">
      <input type="hidden" name="id" value="${record.id}">
      <div class="form-row">
        <label>新分数（0~100）</label>
        <input type="number" step="0.5" min="0" max="100" name="score" value="${record.score}">
      </div>
      <div class="form-row">
        <label>修改人（必填，写入留痕）</label>
        <input type="text" name="operator" value="${sessionScope.loginUser.realName}">
      </div>
      <div class="form-actions">
        <button type="submit" class="btn btn-primary">保存修改</button>
        <a class="btn" href="${pageContext.request.contextPath}/scores">返回列表</a>
      </div>
    </form>
  </div>
</div>
<%@ include file="common/footer.jspf" %>
