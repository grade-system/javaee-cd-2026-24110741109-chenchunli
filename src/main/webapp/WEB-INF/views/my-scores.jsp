<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
  <title>我的成绩 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="common/header.jspf" %>
<div class="container">
  <h2>我的成绩</h2>

  <c:if test="${not empty error}">
    <div class="alert alert-error">${error}</div>
  </c:if>

  <c:if test="${empty error}">
    <p style="color:#5b6b7c;font-size:14px;">
      姓名：${sessionScope.loginUser.realName}　学号：${sessionScope.loginUser.studentNo}　班级：${sessionScope.loginUser.className}
    </p>

    <div class="stats">
      <div class="stat"><div class="label">科目数</div><div class="value">${scoreList.size()}</div></div>
      <div class="stat"><div class="label">总分</div><div class="value">${totalScore}</div></div>
      <div class="stat"><div class="label">平均分</div><div class="value">${average}</div></div>
      <div class="stat"><div class="label">及格科目</div><div class="value">${passCount}</div></div>
    </div>

    <c:choose>
      <c:when test="${empty scoreList}">
        <div class="card"><div class="empty">暂无成绩记录，请联系任课教师录入。</div></div>
      </c:when>
      <c:otherwise>
        <div class="card">
          <h3 style="margin-top:0;">成绩明细</h3>
          <table>
            <tr><th>科目</th><th>分数</th><th>是否及格</th><th>录入时间</th><th>最后修改</th></tr>
            <c:forEach items="${scoreList}" var="s">
              <tr>
                <td>${s.subject}</td>
                <td>${s.score}</td>
                <td>
                  <c:choose>
                    <c:when test="${s.pass}"><span class="badge-pass">及格</span></c:when>
                    <c:otherwise><span class="badge-fail">不及格</span></c:otherwise>
                  </c:choose>
                </td>
                <td><fmt:formatDate value="${s.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td>
                  <c:choose>
                    <c:when test="${empty s.updateTime}">-</c:when>
                    <c:otherwise><fmt:formatDate value="${s.updateTime}" pattern="yyyy-MM-dd HH:mm"/></c:otherwise>
                  </c:choose>
                </td>
              </tr>
            </c:forEach>
          </table>
        </div>

        <div class="card">
          <h3 style="margin-top:0;">成绩趋势（与班级平均分对比）</h3>
          <table>
            <tr><th style="width:140px;">科目</th><th>本人成绩</th><th>班级平均</th><th>差值</th><th>成绩条</th></tr>
            <c:forEach items="${trend}" var="t">
              <tr>
                <td>${t.subject}</td>
                <td>${t.score}</td>
                <td>
                  <c:choose>
                    <c:when test="${empty t.classAverage}">-</c:when>
                    <c:otherwise><fmt:formatNumber value="${t.classAverage}" pattern="0.0"/></c:otherwise>
                  </c:choose>
                </td>
                <td>
                  <c:choose>
                    <c:when test="${empty t.classAverage}">-</c:when>
                    <c:otherwise>
                      <fmt:formatNumber value="${t.diff}" pattern="0.0"/>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td>
                  <div class="bar">
                    <div class="bar-fill ${t.score >= 60 ? '' : 'fail'}" style="width:${t.score}%"></div>
                  </div>
                </td>
              </tr>
            </c:forEach>
          </table>
          <p style="color:#7b8794;font-size:13px;margin-bottom:0;">成绩条长度表示分数占比，红色表示不及格科目。</p>
        </div>
      </c:otherwise>
    </c:choose>
  </c:if>
</div>
<%@ include file="common/footer.jspf" %>
