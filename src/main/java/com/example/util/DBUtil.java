package com.example.util;

import com.example.common.DaoException;
import com.example.common.RowMapper;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * 数据库工具类：连接参数来自 db.properties，可被环境变量/系统属性覆盖。
 * 覆盖优先级：环境变量 DB_XXX > 启动参数 -Ddb.xxx > db.properties
 */
public class DBUtil {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("classpath 下缺少 db.properties");
            }
            CONFIG.load(in);
            Class.forName(get("db.driver", "com.mysql.cj.jdbc.Driver"));
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() {
    }

    private static String get(String key, String defaultValue) {
        String suffix = key.substring(key.indexOf('.') + 1).toUpperCase();
        String env = System.getenv("DB_" + suffix);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        String prop = System.getProperty(key);
        if (prop != null && !prop.trim().isEmpty()) {
            return prop.trim();
        }
        return CONFIG.getProperty(key, defaultValue);
    }

    /** 数据库配置读取（健康检查等页面展示用） */
    public static String config(String key, String defaultValue) {
        return get(key, defaultValue);
    }

    public static Connection getConnection() {
        String url = get("db.url", "");
        String user = get("db.username", "");
        String password = get("db.password", "");
        if (password.isEmpty()) {
            throw new DaoException("数据库密码未配置：请设置环境变量 DB_PASSWORD，"
                    + "或在 IDEA 运行配置的 VM options 中加 -Ddb.password=你的密码");
        }
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DaoException("获取数据库连接失败", e);
        }
    }

    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = new ArrayList<T>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            setParams(ps, params);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapper.mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("数据库查询失败", e);
        } finally {
            close(conn, ps, rs);
        }
        return list;
    }

    public static <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = query(sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }

    public static int update(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            setParams(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("数据库更新失败", e);
        } finally {
            close(conn, ps, null);
        }
    }

    private static void setParams(PreparedStatement ps, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    public static void close(Connection conn, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException ignored) {
        }
        try {
            if (ps != null) ps.close();
        } catch (SQLException ignored) {
        }
        try {
            if (conn != null) conn.close();
        } catch (SQLException ignored) {
        }
    }
}
