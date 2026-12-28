<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
  <title>操作留痕 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="common/header.jspf" %>
<div class="container">
  <h2>成绩变更留痕</h2>

  <div class="card">
    <form class="filter" method="get" action="${pageContext.request.contextPath}/scores">
      <input type="hidden" name="action" value="logs">
      <label>学号</label>
      <input type="text" name="studentNo" value="${studentNo}" placeholder="留空查看全部">
      <button type="submit" class="btn btn-primary">查询</button>
      <a class="btn" href="${pageContext.request.contextPath}/scores">返回成绩列表</a>
    </form>

    <c:choose>
      <c:when test="${empty logs}">
        <div class="empty">暂无修改或删除记录</div>
      </c:when>
      <c:otherwise>
        <table>
          <tr>
            <th>时间</th><th>学号</th><th>科目</th><th>类型</th><th>原分数</th><th>新分数</th><th>操作人</th>
          </tr>
          <c:forEach items="${logs}" var="l">
            <tr>
              <td><fmt:formatDate value="${l.changeTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
              <td>${l.studentNo}</td>
              <td>${l.subject}</td>
              <td>${l.operationLabel}</td>
              <td>${l.oldScore}</td>
              <td>
                <c:choose>
                  <c:when test="${l.operation == 'DELETE'}">-</c:when>
                  <c:otherwise>${l.newScore}</c:otherwise>
                </c:choose>
              </td>
              <td>${l.operator}</td>
            </tr>
          </c:forEach>
        </table>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="common/footer.jspf" %>
