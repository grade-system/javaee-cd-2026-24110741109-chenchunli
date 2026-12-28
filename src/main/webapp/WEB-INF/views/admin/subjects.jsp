<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>科目管理 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="../common/header.jspf" %>
<div class="container">
  <h2>科目管理</h2>

  <c:if test="${not empty param.msg}"><div class="alert alert-ok">${param.msg}</div></c:if>
  <c:if test="${not empty param.error}"><div class="alert alert-error">${param.error}</div></c:if>

  <div class="card">
    <form class="filter" method="post" action="${pageContext.request.contextPath}/admin/subjects">
      <input type="hidden" name="action" value="add">
      <label>科目名称</label>
      <input type="text" name="subjectName" placeholder="例如 操作系统">
      <button type="submit" class="btn btn-primary">添加科目</button>
    </form>

    <c:choose>
      <c:when test="${empty subjectList}">
        <div class="empty">暂无科目</div>
      </c:when>
      <c:otherwise>
        <table>
          <tr><th>编号</th><th>科目名称</th><th>成绩记录数</th><th>操作</th></tr>
          <c:forEach items="${subjectList}" var="s">
            <tr>
              <td>${s.id}</td>
              <td>${s.subjectName}</td>
              <td>${s.recordCount}</td>
              <td>
                <form method="post" action="${pageContext.request.contextPath}/admin/subjects" style="display:inline"
                      onsubmit="return confirm('确认删除该科目？已有成绩记录时不能删除。');">
                  <input type="hidden" name="action" value="delete">
                  <input type="hidden" name="id" value="${s.id}">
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
