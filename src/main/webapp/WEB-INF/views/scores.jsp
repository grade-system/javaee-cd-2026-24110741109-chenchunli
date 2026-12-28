<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
  <title>成绩管理 - 学生成绩管理系统</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<%@ include file="common/header.jspf" %>
<div class="container">
  <h2>成绩管理</h2>

  <c:if test="${param.ok == 1}"><div class="alert alert-ok">成绩录入成功</div></c:if>
  <c:if test="${param.updated == 1}"><div class="alert alert-ok">成绩修改成功，已记录修改人与修改时间</div></c:if>
  <c:if test="${param.deleted == 1}"><div class="alert alert-ok">成绩已删除，删除操作已留痕</div></c:if>
  <c:if test="${not empty param.error}"><div class="alert alert-error">${param.error}</div></c:if>

  <div class="stats">
    <div class="stat"><div class="label">记录数</div><div class="value">${total}</div></div>
    <div class="stat"><div class="label">平均分</div><div class="value">${average}</div></div>
    <div class="stat"><div class="label">及格率</div><div class="value">${passRate}%</div></div>
  </div>

  <div class="card">
    <form class="filter" method="get" action="${pageContext.request.contextPath}/scores">
      <label>班级</label>
      <select name="classId">
        <option value="">全部班级</option>
        <c:forEach items="${classes}" var="c">
          <option value="${c.id}" ${c.id == classId ? 'selected' : ''}>${c.className}</option>
        </c:forEach>
      </select>
      <label>科目</label>
      <select name="subject">
        <option value="">全部科目</option>
        <c:forEach items="${subjects}" var="sub">
          <option value="${sub}" ${sub == subject ? 'selected' : ''}>${sub}</option>
        </c:forEach>
      </select>
      <label>学号/姓名</label>
      <input type="text" name="keyword" value="${keyword}" placeholder="模糊搜索">
      <button type="submit" class="btn btn-primary">查询</button>
      <a class="btn" href="${pageContext.request.contextPath}/scores">重置</a>
      <a class="btn btn-primary" href="${pageContext.request.contextPath}/scores?action=add">录入成绩</a>
      <a class="btn" href="${pageContext.request.contextPath}/scores?action=export&classId=${classId}&subject=${subject}&keyword=${keyword}">导出 CSV</a>
      <a class="btn" href="${pageContext.request.contextPath}/scores?action=logs">操作留痕</a>
    </form>

    <c:choose>
      <c:when test="${empty scoreList}">
        <div class="empty">没有符合条件的成绩记录</div>
      </c:when>
      <c:otherwise>
        <table>
          <tr>
            <th>学号</th><th>姓名</th><th>班级</th><th>科目</th><th>分数</th>
            <th>是否及格</th><th>录入时间</th><th>最后修改</th><th>操作</th>
          </tr>
          <c:forEach items="${scoreList}" var="s">
            <tr>
              <td>${s.studentNo}</td>
              <td>${s.studentName}</td>
              <td>${s.className}</td>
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
                  <c:otherwise>
                    <fmt:formatDate value="${s.updateTime}" pattern="yyyy-MM-dd HH:mm"/>
                    <c:if test="${not empty s.modifier}">（${s.modifier}）</c:if>
                  </c:otherwise>
                </c:choose>
              </td>
              <td>
                <a class="btn btn-sm" href="${pageContext.request.contextPath}/scores?action=edit&id=${s.id}">修改</a>
                <a class="btn btn-sm" href="${pageContext.request.contextPath}/scores?action=logs&studentNo=${s.studentNo}">留痕</a>
                <form method="post" action="${pageContext.request.contextPath}/scores" style="display:inline"
                      onsubmit="return confirm('确认删除该条成绩？删除会写入留痕，且不可恢复。');">
                  <input type="hidden" name="action" value="delete">
                  <input type="hidden" name="id" value="${s.id}">
                  <input type="hidden" name="operator" value="${sessionScope.loginUser.realName}">
                  <button type="submit" class="btn btn-sm btn-danger">删除</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </table>

        <div class="pager">
          共 ${total} 条，第 ${page}/${totalPages} 页
          <c:if test="${page > 1}">
            <a href="${pageContext.request.contextPath}/scores?page=${page - 1}&classId=${classId}&subject=${subject}&keyword=${keyword}">上一页</a>
          </c:if>
          <c:forEach begin="1" end="${totalPages}" var="p">
            <c:choose>
              <c:when test="${p == page}"><span class="cur">${p}</span></c:when>
              <c:otherwise>
                <a href="${pageContext.request.contextPath}/scores?page=${p}&classId=${classId}&subject=${subject}&keyword=${keyword}">${p}</a>
              </c:otherwise>
            </c:choose>
          </c:forEach>
          <c:if test="${page < totalPages}">
            <a href="${pageContext.request.contextPath}/scores?page=${page + 1}&classId=${classId}&subject=${subject}&keyword=${keyword}">下一页</a>
          </c:if>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="common/footer.jspf" %>
