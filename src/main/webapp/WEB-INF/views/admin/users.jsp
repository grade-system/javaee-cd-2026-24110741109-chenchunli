<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
  <title>用户管理 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="../common/header.jspf" %>
<div class="container">
  <h2>用户管理</h2>

  <c:if test="${not empty param.msg}"><div class="alert alert-ok">${param.msg}</div></c:if>
  <c:if test="${not empty param.error}"><div class="alert alert-error">${param.error}</div></c:if>

  <div class="card">
    <form class="filter" method="get" action="${pageContext.request.contextPath}/admin/users">
      <label>角色</label>
      <select name="role">
        <option value="">全部角色</option>
        <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>管理员</option>
        <option value="TEACHER" ${role == 'TEACHER' ? 'selected' : ''}>教师</option>
        <option value="STUDENT" ${role == 'STUDENT' ? 'selected' : ''}>学生</option>
      </select>
      <label>关键字</label>
      <input type="text" name="keyword" value="${keyword}" placeholder="登录名/姓名/学号">
      <button type="submit" class="btn btn-primary">查询</button>
      <a class="btn" href="${pageContext.request.contextPath}/admin/users">重置</a>
      <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/users?action=new">新增用户</a>
    </form>

    <c:choose>
      <c:when test="${empty userList}">
        <div class="empty">没有符合条件的用户</div>
      </c:when>
      <c:otherwise>
        <table>
          <tr>
            <th>登录名</th><th>姓名</th><th>角色</th><th>学号</th><th>班级</th>
            <th>状态</th><th>创建时间</th><th>操作</th>
          </tr>
          <c:forEach items="${userList}" var="u">
            <tr>
              <td>${u.username}</td>
              <td>${u.realName}</td>
              <td>${u.roleLabel}</td>
              <td>
                <c:choose>
                  <c:when test="${empty u.studentNo}">-</c:when>
                  <c:otherwise>${u.studentNo}</c:otherwise>
                </c:choose>
              </td>
              <td>
                <c:choose>
                  <c:when test="${empty u.className}">-</c:when>
                  <c:otherwise>${u.className}</c:otherwise>
                </c:choose>
              </td>
              <td>
                <c:choose>
                  <c:when test="${u.status == 1}"><span class="badge-pass">启用</span></c:when>
                  <c:otherwise><span class="badge-off">停用</span></c:otherwise>
                </c:choose>
              </td>
              <td><fmt:formatDate value="${u.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
              <td>
                <a class="btn btn-sm" href="${pageContext.request.contextPath}/admin/users?action=edit&id=${u.id}">编辑</a>
                <form method="post" action="${pageContext.request.contextPath}/admin/users" style="display:inline"
                      onsubmit="return confirm('确认将该账号口令重置为 123456？');">
                  <input type="hidden" name="action" value="reset">
                  <input type="hidden" name="id" value="${u.id}">
                  <button type="submit" class="btn btn-sm">重置密码</button>
                </form>
                <form method="post" action="${pageContext.request.contextPath}/admin/users" style="display:inline"
                      onsubmit="return confirm('确认切换该账号的启用状态？');">
                  <input type="hidden" name="action" value="toggle">
                  <input type="hidden" name="id" value="${u.id}">
                  <button type="submit" class="btn btn-sm">
                    <c:choose>
                      <c:when test="${u.status == 1}">停用</c:when>
                      <c:otherwise>启用</c:otherwise>
                    </c:choose>
                  </button>
                </form>
                <form method="post" action="${pageContext.request.contextPath}/admin/users" style="display:inline"
                      onsubmit="return confirm('确认删除该用户？此操作不可恢复。');">
                  <input type="hidden" name="action" value="delete">
                  <input type="hidden" name="id" value="${u.id}">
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
