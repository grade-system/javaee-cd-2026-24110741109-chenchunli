package com.example.servlet;

import com.example.common.AppException;
import com.example.entity.User;
import com.example.service.ClassService;
import com.example.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 管理员 - 用户管理：列表、新增、修改、重置密码、启用/停用、删除
 */
@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private final UserService userService = new UserService();
    private final ClassService classService = new ClassService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("new".equals(action)) {
            request.setAttribute("classes", classService.list());
            request.getRequestDispatcher("/WEB-INF/views/admin/user-form.jsp").forward(request, response);
            return;
        }
        if ("edit".equals(action)) {
            Integer id = parseInt(request.getParameter("id"));
            User target = id == null ? null : userService.get(id);
            if (target == null) {
                response.sendRedirect(request.getContextPath() + "/admin/users");
                return;
            }
            request.setAttribute("target", target);
            request.setAttribute("classes", classService.list());
            request.getRequestDispatcher("/WEB-INF/views/admin/user-form.jsp").forward(request, response);
            return;
        }
        String role = request.getParameter("role");
        String keyword = request.getParameter("keyword");
        request.setAttribute("userList", userService.list(role, keyword));
        request.setAttribute("role", role);
        request.setAttribute("keyword", keyword);
        request.setAttribute("classes", classService.list());
        request.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = request.getParameter("action");
        try {
            if ("create".equals(action)) {
                userService.create(request.getParameter("username"), request.getParameter("password"),
                        request.getParameter("realName"), request.getParameter("role"),
                        request.getParameter("studentNo"), parseInteger(request.getParameter("classId")));
                redirect(response, request, "msg", "用户创建成功");
                return;
            }
            if ("update".equals(action)) {
                userService.update(parseInt(request.getParameter("id")), request.getParameter("realName"),
                        request.getParameter("role"), request.getParameter("studentNo"),
                        parseInteger(request.getParameter("classId")),
                        parseInt(request.getParameter("status")) == null ? 1 : parseInt(request.getParameter("status")));
                redirect(response, request, "msg", "用户信息已更新");
                return;
            }
            if ("reset".equals(action)) {
                String msg = userService.resetPassword(parseInt(request.getParameter("id")));
                redirect(response, request, "msg", msg);
                return;
            }
            if ("toggle".equals(action)) {
                userService.toggleStatus(parseInt(request.getParameter("id")));
                redirect(response, request, "msg", "账号状态已切换");
                return;
            }
            if ("delete".equals(action)) {
                HttpSession session = request.getSession(false);
                User current = (User) session.getAttribute("loginUser");
                userService.delete(parseInt(request.getParameter("id")), current.getId());
                redirect(response, request, "msg", "用户已删除");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/admin/users");
        } catch (AppException e) {
            redirect(response, request, "error", e.getMessage());
        }
    }

    private void redirect(HttpServletResponse response, HttpServletRequest request, String key, String value)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/admin/users?" + key + "="
                + URLEncoder.encode(value, "UTF-8"));
    }

    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInt(String value) {
        return parseInteger(value);
    }
}
