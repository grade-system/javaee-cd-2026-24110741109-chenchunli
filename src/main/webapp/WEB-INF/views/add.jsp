<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>录入成绩 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="common/header.jspf" %>
<div class="container">
  <h2>录入成绩</h2>

  <c:if test="${not empty error}">
    <div class="alert alert-error">${error}</div>
  </c:if>

  <div class="card" style="max-width:560px;">
    <c:choose>
      <c:when test="${empty students}">
        <div class="empty">还没有可录入的学生账号，请先在「用户管理」中创建学生账号。</div>
      </c:when>
      <c:otherwise>
        <form method="post" action="${pageContext.request.contextPath}/scores">
          <div class="form-row">
            <label>学生（学号 - 姓名 - 班级）</label>
            <select name="studentNo">
              <c:forEach items="${students}" var="st">
                <option value="${st.studentNo}" ${st.studentNo == studentNo ? 'selected' : ''}>
                  ${st.studentNo} - ${st.realName} - ${st.className}
                </option>
              </c:forEach>
            </select>
          </div>
          <div class="form-row">
            <label>科目</label>
            <select name="subject">
              <c:forEach items="${subjects}" var="sub">
                <option value="${sub}" ${sub == subject ? 'selected' : ''}>${sub}</option>
              </c:forEach>
            </select>
          </div>
          <div class="form-row">
            <label>分数（0~100）</label>
            <input type="number" step="0.5" min="0" max="100" name="score" value="${score}">
          </div>
          <div class="form-actions">
            <button type="submit" class="btn btn-primary">保存</button>
            <a class="btn" href="${pageContext.request.contextPath}/scores">返回列表</a>
          </div>
        </form>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="common/footer.jspf" %>
