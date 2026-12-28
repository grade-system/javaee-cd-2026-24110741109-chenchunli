<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
  <title>我的成绩 - 班级学生成绩管理</title>
  <style>
    body { font-family: "Microsoft YaHei", Arial, sans-serif; margin: 30px; }
    .topbar { display: flex; justify-content: space-between; align-items: center;
              border-bottom: 1px solid #e0e0e0; padding-bottom: 10px; margin-bottom: 16px; }
    .stats { display: flex; gap: 28px; margin: 14px 0 18px; }
    .stat { border: 1px solid #d0d7de; border-radius: 6px; padding: 10px 22px; background: #f7f9fc; }
    .stat .label { color: #666; font-size: 13px; }
    .stat .value { font-size: 22px; font-weight: bold; color: #1565c0; }
    table { border-collapse: collapse; }
    th, td { border: 1px solid #999; padding: 6px 14px; text-align: center; }
    th { background: #f0f0f0; }
    .empty { color: #888; margin: 16px 0; }
    .error { color: #c62828; margin: 12px 0; padding: 10px 12px;
             background: #fdecea; border: 1px solid #f5c6cb; border-radius: 4px; }
    .pass { color: #2e7d32; font-weight: bold; }
    .fail { color: #c62828; font-weight: bold; }
    .who { color: #555; font-size: 14px; margin-bottom: 12px; }
  </style>
</head>
<body>
<div class="topbar">
  <h2 style="margin:0;">我的成绩</h2>
  <div style="color:#666;font-size:14px;">
    <c:if test="${not empty sessionScope.loginUser}">
      ${sessionScope.loginUser.displayName}（学生）
      <a href="${pageContext.request.contextPath}/logout" style="color:#1976d2;margin-left:10px;text-decoration:none;">退出登录</a>
    </c:if>
  </div>
</div>

<c:if test="${not empty error}">
  <div class="error">${error}</div>
</c:if>

<c:if test="${empty error}">
  <div class="who">姓名：${studentName}　学号：${studentNo}</div>

  <div class="stats">
    <div class="stat">
      <div class="label">科目数</div>
      <div class="value">${scoreList.size()}</div>
    </div>
    <div class="stat">
      <div class="label">总分</div>
      <div class="value">${total}</div>
    </div>
    <div class="stat">
      <div class="label">平均分</div>
      <div class="value">${average}</div>
    </div>
    <div class="stat">
      <div class="label">及格科目</div>
      <div class="value">${passCount}</div>
    </div>
  </div>

  <c:choose>
    <c:when test="${empty scoreList}">
      <div class="empty">暂无成绩记录，请联系任课教师录入。</div>
    </c:when>
    <c:otherwise>
      <table>
        <tr>
          <th>科目</th>
          <th>班级</th>
          <th>成绩</th>
          <th>是否及格</th>
          <th>录入时间</th>
          <th>最近修改</th>
        </tr>
        <c:forEach items="${scoreList}" var="s">
          <tr>
            <td>${s.subject}</td>
            <td>${s.className}</td>
            <td>${s.score}</td>
            <td>
              <c:choose>
                <c:when test="${s.score >= 60}"><span class="pass">及格</span></c:when>
                <c:otherwise><span class="fail">不及格</span></c:otherwise>
              </c:choose>
            </td>
            <td><fmt:formatDate value="${s.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
            <td><fmt:formatDate value="${s.updateTime}" pattern="yyyy-MM-dd HH:mm"/></td>
          </tr>
        </c:forEach>
      </table>
    </c:otherwise>
  </c:choose>
</c:if>
</body>
</html>
