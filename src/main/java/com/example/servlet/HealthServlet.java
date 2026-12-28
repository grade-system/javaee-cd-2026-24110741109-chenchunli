package com.example.servlet;

import com.example.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/** 健康检查：返回数据库连通性、表内记录数与运行环境，便于部署自检 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            int users = count(conn, "select count(1) from app_user");
            int scores = count(conn, "select count(1) from score_record");
            out.print("{\"status\":\"UP\",\"app\":\"scoreweb\",\"contextPath\":\""
                    + request.getContextPath() + "\",\"db\":{\"connected\":true,\"users\":" + users
                    + ",\"scores\":" + scores + "},\"java\":\"" + System.getProperty("java.version")
                    + "\",\"container\":\"" + getServletContext().getServerInfo() + "\"}");
        } catch (Exception e) {
            response.setStatus(503);
            out.print("{\"status\":\"DOWN\",\"error\":\"" + e.getMessage() + "\"}");
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private int count(Connection conn, String sql) throws Exception {
        Statement st = conn.createStatement();
        try {
            ResultSet rs = st.executeQuery(sql);
            rs.next();
            return rs.getInt(1);
        } finally {
            st.close();
        }
    }
}
