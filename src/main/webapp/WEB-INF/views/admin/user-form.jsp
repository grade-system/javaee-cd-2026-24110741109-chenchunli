<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>${empty target ? '新增用户' : '编辑用户'} - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="../common/header.jspf" %>
<div class="container">
  <h2>${empty target ? '新增用户' : '编辑用户'}</h2>

  <div class="card" style="max-width:560px;">
    <c:choose>
      <c:when test="${empty target}">
        <form method="post" action="${pageContext.request.contextPath}/admin/users">
          <input type="hidden" name="action" value="create">
          <div class="form-row">
            <label>登录名（学生建议直接用学号）</label>
            <input type="text" name="username">
          </div>
          <div class="form-row">
            <label>初始密码（至少 6 位）</label>
            <input type="text" name="password" value="123456">
          </div>
          <div class="form-row">
            <label>姓名</label>
            <input type="text" name="realName">
          </div>
          <div class="form-row">
            <label>角色</label>
            <select name="role">
              <option value="STUDENT">学生</option>
              <option value="TEACHER">教师</option>
              <option value="ADMIN">管理员</option>
            </select>
          </div>
          <div class="form-row">
            <label>学号（仅学生需要填写）</label>
            <input type="text" name="studentNo">
          </div>
          <div class="form-row">
            <label>班级（仅学生需要选择）</label>
            <select name="classId">
              <option value="">请选择</option>
              <c:forEach items="${classes}" var="c">
                <option value="${c.id}">${c.className}</option>
              </c:forEach>
            </select>
          </div>
          <div class="form-actions">
            <button type="submit" class="btn btn-primary">创建</button>
            <a class="btn" href="${pageContext.request.contextPath}/admin/users">返回列表</a>
          </div>
        </form>
      </c:when>
      <c:otherwise>
        <form method="post" action="${pageContext.request.contextPath}/admin/users">
          <input type="hidden" name="action" value="update">
          <input type="hidden" name="id" value="${target.id}">
          <div class="form-row">
            <label>登录名</label>
            <div>${target.username}</div>
          </div>
          <div class="form-row">
            <label>姓名</label>
            <input type="text" name="realName" value="${target.realName}">
          </div>
          <div class="form-row">
            <label>角色</label>
            <select name="role">
              <option value="STUDENT" ${target.role == 'STUDENT' ? 'selected' : ''}>学生</option>
              <option value="TEACHER" ${target.role == 'TEACHER' ? 'selected' : ''}>教师</option>
              <option value="ADMIN" ${target.role == 'ADMIN' ? 'selected' : ''}>管理员</option>
            </select>
          </div>
          <div class="form-row">
            <label>学号（仅学生需要填写）</label>
            <input type="text" name="studentNo" value="${target.studentNo}">
          </div>
          <div class="form-row">
            <label>班级（仅学生需要选择）</label>
            <select name="classId">
              <option value="">请选择</option>
              <c:forEach items="${classes}" var="c">
                <option value="${c.id}" ${c.id == target.classId ? 'selected' : ''}>${c.className}</option>
              </c:forEach>
            </select>
          </div>
          <div class="form-row">
            <label>状态</label>
            <select name="status">
              <option value="1" ${target.status == 1 ? 'selected' : ''}>启用</option>
              <option value="0" ${target.status == 0 ? 'selected' : ''}>停用</option>
            </select>
          </div>
          <div class="form-actions">
            <button type="submit" class="btn btn-primary">保存</button>
            <a class="btn" href="${pageContext.request.contextPath}/admin/users">返回列表</a>
          </div>
        </form>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="../common/footer.jspf" %>
