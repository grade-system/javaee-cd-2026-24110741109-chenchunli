package com.example.servlet;

import com.example.common.AppException;
import com.example.service.ClassService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

/** 管理员 - 班级管理：列表、新增、删除（被引用时禁止删除） */
@WebServlet("/admin/classes")
public class AdminClassServlet extends HttpServlet {

    private final ClassService classService = new ClassService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("classList", classService.list());
        request.getRequestDispatcher("/WEB-INF/views/admin/classes.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = request.getParameter("action");
        try {
            if ("add".equals(action)) {
                classService.add(request.getParameter("className"));
                redirect(response, request, "msg", "班级已添加");
            } else if ("delete".equals(action)) {
                classService.delete(Integer.parseInt(request.getParameter("id")));
                redirect(response, request, "msg", "班级已删除");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/classes");
            }
        } catch (AppException e) {
            redirect(response, request, "error", e.getMessage());
        } catch (NumberFormatException e) {
            redirect(response, request, "error", "参数不合法");
        }
    }

    private void redirect(HttpServletResponse response, HttpServletRequest request, String key, String value)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/admin/classes?" + key + "="
                + URLEncoder.encode(value, "UTF-8"));
    }
}
