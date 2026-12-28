<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>班级管理 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="../common/header.jspf" %>
<div class="container">
  <h2>班级管理</h2>

  <c:if test="${not empty param.msg}"><div class="alert alert-ok">${param.msg}</div></c:if>
  <c:if test="${not empty param.error}"><div class="alert alert-error">${param.error}</div></c:if>

  <div class="card">
    <form class="filter" method="post" action="${pageContext.request.contextPath}/admin/classes">
      <input type="hidden" name="action" value="add">
      <label>班级名称</label>
      <input type="text" name="className" placeholder="例如 软件工程3班">
      <button type="submit" class="btn btn-primary">添加班级</button>
    </form>

    <c:choose>
      <c:when test="${empty classList}">
        <div class="empty">暂无班级</div>
      </c:when>
      <c:otherwise>
        <table>
          <tr><th>编号</th><th>班级名称</th><th>学生人数</th><th>操作</th></tr>
          <c:forEach items="${classList}" var="c">
            <tr>
              <td>${c.id}</td>
              <td>${c.className}</td>
              <td>${c.studentCount}</td>
              <td>
                <form method="post" action="${pageContext.request.contextPath}/admin/classes" style="display:inline"
                      onsubmit="return confirm('确认删除该班级？仍有学生或成绩时不能删除。');">
                  <input type="hidden" name="action" value="delete">
                  <input type="hidden" name="id" value="${c.id}">
                  <button type="submit" class="btn btn-sm btn-danger">删除</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </table>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="../common/footer.jspf" %>
