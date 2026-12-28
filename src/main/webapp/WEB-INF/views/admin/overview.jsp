<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
  <title>数据总览 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="../common/header.jspf" %>
<div class="container">
  <h2>数据总览</h2>

  <div class="stats">
    <div class="stat"><div class="label">管理员</div><div class="value">${adminCount}</div></div>
    <div class="stat"><div class="label">教师</div><div class="value">${teacherCount}</div></div>
    <div class="stat"><div class="label">学生</div><div class="value">${studentCount}</div></div>
    <div class="stat"><div class="label">成绩记录</div><div class="value">${recordCount}</div></div>
  </div>

  <h3>班级成绩概况</h3>
  <div class="card">
    <c:choose>
      <c:when test="${empty classStats}">
        <div class="empty">暂无班级数据</div>
      </c:when>
      <c:otherwise>
        <table>
          <tr><th>班级</th><th>记录数</th><th>平均分</th><th>及格记录</th><th>及格率</th></tr>
          <c:forEach items="${classStats}" var="c">
            <tr>
              <td>${c.className}</td>
              <td>${c.total}</td>
              <td><fmt:formatNumber value="${c.average}" pattern="0.0"/></td>
              <td>${c.passCount}</td>
              <td><fmt:formatNumber value="${c.passRate}" pattern="0.0"/>%</td>
            </tr>
          </c:forEach>
        </table>
      </c:otherwise>
    </c:choose>
  </div>

  <h3>科目成绩概况</h3>
  <div class="card">
    <c:choose>
      <c:when test="${empty subjectStats}">
        <div class="empty">暂无科目数据</div>
      </c:when>
      <c:otherwise>
        <table>
          <tr><th>科目</th><th>记录数</th><th>平均分</th><th>最高分</th><th>最低分</th><th>及格率</th></tr>
          <c:forEach items="${subjectStats}" var="s">
            <tr>
              <td>${s.subject}</td>
              <td>${s.total}</td>
              <td><fmt:formatNumber value="${s.average}" pattern="0.0"/></td>
              <td>${s.maxScore}</td>
              <td>${s.minScore}</td>
              <td><fmt:formatNumber value="${s.passRate}" pattern="0.0"/>%</td>
            </tr>
          </c:forEach>
        </table>
      </c:otherwise>
    </c:choose>
  </div>

  <h3>最近操作留痕</h3>
  <div class="card">
    <c:choose>
      <c:when test="${empty logs}">
        <div class="empty">暂无修改或删除记录</div>
      </c:when>
      <c:otherwise>
        <table>
          <tr><th>时间</th><th>学号</th><th>科目</th><th>类型</th><th>原分数</th><th>新分数</th><th>操作人</th></tr>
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
<%@ include file="../common/footer.jspf" %>
