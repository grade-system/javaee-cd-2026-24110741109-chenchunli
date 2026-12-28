package com.example.servlet;

import com.example.service.ScoreService;
import com.example.service.UserService;
import com.example.util.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.Date;

/** 管理员 - 系统状态：数据库连通性、数据量、运行环境 */
@WebServlet("/admin/status")
public class AdminStatusServlet extends HttpServlet {

    private final UserService userService = new UserService();
    private final ScoreService scoreService = new ScoreService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean connected = false;
        String error = null;
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            connected = true;
        } catch (Exception e) {
            error = e.getMessage();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
        request.setAttribute("connected", connected);
        request.setAttribute("dbError", error);
        request.setAttribute("dbUrl", DBUtil.config("db.url", ""));
        request.setAttribute("dbUser", DBUtil.config("db.username", ""));
        request.setAttribute("userCount", userService.list(null, null).size());
        request.setAttribute("recordCount", scoreService.countAll());
        request.setAttribute("javaVersion", System.getProperty("java.version"));
        request.setAttribute("serverInfo", getServletContext().getServerInfo());
        request.setAttribute("contextPath", request.getContextPath());
        request.setAttribute("checkTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        request.getRequestDispatcher("/WEB-INF/views/admin/status.jsp").forward(request, response);
    }
}
