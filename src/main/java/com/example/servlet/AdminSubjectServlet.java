package com.example.servlet;

import com.example.common.AppException;
import com.example.service.SubjectService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

/** 管理员 - 科目管理：列表、新增、删除（被引用时禁止删除） */
@WebServlet("/admin/subjects")
public class AdminSubjectServlet extends HttpServlet {

    private final SubjectService subjectService = new SubjectService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("subjectList", subjectService.list());
        request.getRequestDispatcher("/WEB-INF/views/admin/subjects.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = request.getParameter("action");
        try {
            if ("add".equals(action)) {
                subjectService.add(request.getParameter("subjectName"));
                redirect(response, request, "msg", "科目已添加");
            } else if ("delete".equals(action)) {
                subjectService.delete(Integer.parseInt(request.getParameter("id")));
                redirect(response, request, "msg", "科目已删除");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/subjects");
            }
        } catch (AppException e) {
            redirect(response, request, "error", e.getMessage());
        } catch (NumberFormatException e) {
            redirect(response, request, "error", "参数不合法");
        }
    }

    private void redirect(HttpServletResponse response, HttpServletRequest request, String key, String value)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/admin/subjects?" + key + "="
                + URLEncoder.encode(value, "UTF-8"));
    }
}
