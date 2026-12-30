-- =============================================================
-- 学生成绩管理系统（scoreweb）建库脚本
-- 角色：ADMIN 管理员 / TEACHER 教师 / STUDENT 学生
-- 口令：PBKDF2WithHmacSHA1，20000 次迭代，256 位，16 字节随机盐
-- 初始账号口令均为 123456（部署后请立即修改）
-- =============================================================
CREATE DATABASE IF NOT EXISTS scoreweb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE scoreweb;

DROP TABLE IF EXISTS score_change_log;
DROP TABLE IF EXISTS score_record;
DROP TABLE IF EXISTS subject_info;
DROP TABLE IF EXISTS class_info;
DROP TABLE IF EXISTS app_user;

-- 登录用户表
CREATE TABLE app_user (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(32)  NOT NULL COMMENT '登录名',
    password_hash VARCHAR(128) NOT NULL COMMENT 'PBKDF2 哈希（Base64）',
    salt          VARCHAR(64)  NOT NULL COMMENT '随机盐（Base64）',
    real_name     VARCHAR(50)  NOT NULL COMMENT '姓名',
    role          VARCHAR(20)  NOT NULL DEFAULT 'STUDENT' COMMENT 'ADMIN/TEACHER/STUDENT',
    student_no    VARCHAR(20)  DEFAULT NULL COMMENT '学生绑定学号，其他角色为空',
    class_id      INT          DEFAULT NULL COMMENT '学生所属班级，其他角色为空',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用 / 0 停用',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录用户';

-- 班级
CREATE TABLE class_info (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    class_name VARCHAR(50) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_class_name (class_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级字典';

-- 科目
CREATE TABLE subject_info (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    subject_name VARCHAR(50) NOT NULL,
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_subject_name (subject_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目字典';

-- 成绩
CREATE TABLE score_record (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    student_no   VARCHAR(20) NOT NULL COMMENT '学号',
    student_name VARCHAR(50) NOT NULL COMMENT '姓名',
    class_id     INT         DEFAULT NULL COMMENT '班级 id',
    subject      VARCHAR(50) NOT NULL COMMENT '科目',
    score        DOUBLE      NOT NULL COMMENT '分数 0~100',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    modifier     VARCHAR(50) DEFAULT NULL COMMENT '最后修改人',
    update_time  DATETIME    DEFAULT NULL COMMENT '最后修改时间',
    UNIQUE KEY uk_student_subject (student_no, subject),
    KEY idx_class (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩记录';

-- 成绩变更留痕（修改/删除）
CREATE TABLE score_change_log (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    score_id    INT         NOT NULL COMMENT '成绩 id',
    student_no  VARCHAR(20) NOT NULL,
    subject     VARCHAR(50) NOT NULL,
    old_score   DOUBLE      NOT NULL,
    new_score   DOUBLE      NOT NULL COMMENT '删除时记 0',
    operation   VARCHAR(10) NOT NULL DEFAULT 'UPDATE' COMMENT 'UPDATE/DELETE',
    operator    VARCHAR(50) NOT NULL COMMENT '操作人',
    change_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_score (score_id),
    KEY idx_log_student (student_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩变更留痕';

-- ---------- 初始数据 ----------
INSERT INTO class_info(class_name) VALUES ('软件工程2班'), ('软件工程1班');
INSERT INTO subject_info(subject_name) VALUES ('Java EE'), ('数据库原理'), ('数据结构'), ('计算机网络');

-- admin / teacher / 学生，口令均为 123456
INSERT INTO app_user(username, password_hash, salt, real_name, role, student_no, class_id) VALUES
('admin',         'dCcntfMVhMtOnX0RoHuAyRPZnNoPs15VgiqjdG52/UU=', '0FWxzGrHLr4YIQ/Hk84F3A==', '陈春丽', 'ADMIN',   NULL,          NULL),
('teacher',       'YRLQw51gJRSAfG23DgdfnP3Nuf7+jB/Ao4iIdg3PFgY=', 'CSra+A766Yidi7toCy80/A==', '王海',   'TEACHER', NULL,          NULL),
('24110741101',   '8yNKk0nCcnevGnaF0l2NLibaP34iFvGyOYU8cFaf9nI=', 'Hep3iXwjyAVP6dpvwENrjg==', '张三',   'STUDENT', '24110741101', 1),
('24110741102',   'kcC0dR8RKOXxcn0/WrvHLpcXg7+cPbWOzHX3dy3glE0=', '9OkiqoRsOUSyR+TsOBO4Rw==', '李四',   'STUDENT', '24110741102', 1),
('24110741103',   'yJCgQb26o9b6r9eGWWV2wW6KexEH62LKJ9dn7h4CH8w=', 'tYVQNeIP7mOsIJYVB2VLhA==', '王五',   'STUDENT', '24110741103', 2),
('24110741104',   'i1Rds0oQMb+BRvhyX9SP45RPpob9S1q1WbBFFZKgtrM=', 'OjfdvgIjHvriDn5zal7/3g==', '赵六',   'STUDENT', '24110741104', 2);

INSERT INTO score_record(student_no, student_name, class_id, subject, score) VALUES
('24110741101', '张三', 1, 'Java EE',   88.5),
('24110741101', '张三', 1, '数据库原理', 76.0),
('24110741101', '张三', 1, '数据结构',   92.0),
('24110741101', '张三', 1, '计算机网络', 58.0),
('24110741102', '李四', 1, 'Java EE',   66.0),
('24110741102', '李四', 1, '数据库原理', 84.5),
('24110741102', '李四', 1, '数据结构',   51.0),
('24110741102', '李四', 1, '计算机网络', 73.0),
('24110741103', '王五', 2, 'Java EE',   95.0),
('24110741103', '王五', 2, '数据库原理', 91.0),
('24110741103', '王五', 2, '数据结构',   99.0),
('24110741103', '王五', 2, '计算机网络', 87.0),
('24110741104', '赵六', 2, 'Java EE',   52.0),
('24110741104', '赵六', 2, '数据库原理', 49.0),
('24110741104', '赵六', 2, '数据结构',   61.0),
('24110741104', '赵六', 2, '计算机网络', 44.0);
