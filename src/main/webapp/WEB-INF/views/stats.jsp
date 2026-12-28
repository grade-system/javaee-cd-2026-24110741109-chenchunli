<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
  <title>科目统计 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="common/header.jspf" %>
<div class="container">
  <h2>统计报表</h2>
  <p style="color:#7b8794;font-size:14px;">成绩记录共 ${totalRecords} 条，统计口径与成绩列表一致。</p>

  <h3>按科目</h3>
  <div class="card">
    <c:choose>
      <c:when test="${empty subjectStats}">
        <div class="empty">暂无成绩数据</div>
      </c:when>
      <c:otherwise>
        <table>
          <tr><th>科目</th><th>人数</th><th>平均分</th><th>最高分</th><th>最低分</th><th>及格人数</th><th>及格率</th></tr>
          <c:forEach items="${subjectStats}" var="s">
            <tr>
              <td>${s.subject}</td>
              <td>${s.total}</td>
              <td><fmt:formatNumber value="${s.average}" pattern="0.0"/></td>
              <td>${s.maxScore}</td>
              <td>${s.minScore}</td>
              <td>${s.passCount}</td>
              <td><fmt:formatNumber value="${s.passRate}" pattern="0.0"/>%</td>
            </tr>
          </c:forEach>
        </table>
      </c:otherwise>
    </c:choose>
  </div>

  <h3>按班级</h3>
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
</div>
<%@ include file="common/footer.jspf" %>
