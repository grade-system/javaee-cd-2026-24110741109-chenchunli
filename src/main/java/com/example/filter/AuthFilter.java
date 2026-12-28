package com.example.filter;

import com.example.entity.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录与角色校验过滤器：
 * 1) 未登录访问受保护路径 → 登录页；
 * 2) 按路径前缀做角色隔离：/admin/** 仅管理员，/scores、/stats 仅教师，/my-scores 仅学生；
 * 3) 角色不符时重定向到该角色自己的首页，避免越权读取。
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        // 公开资源：登录页、登录提交、退出、健康检查、静态资源
        if ("/login".equals(path) || "/logout".equals(path) || "/health".equals(path)
                || path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/")
                || "/favicon.ico".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 根路径直接按角色跳到首页
        if ("/".equals(path) || path.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + user.homePath());
            return;
        }

        if (needsAdmin(path) && !user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + user.homePath());
            return;
        }
        if (needsTeacher(path) && !user.isTeacher()) {
            resp.sendRedirect(req.getContextPath() + user.homePath());
            return;
        }
        if (needsStudent(path) && !user.isStudent()) {
            resp.sendRedirect(req.getContextPath() + user.homePath());
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean needsAdmin(String path) {
        return path.startsWith("/admin/");
    }

    private boolean needsTeacher(String path) {
        return "/scores".equals(path) || "/stats".equals(path);
    }

    private boolean needsStudent(String path) {
        return "/my-scores".equals(path);
    }

    @Override
    public void destroy() {
    }
}
