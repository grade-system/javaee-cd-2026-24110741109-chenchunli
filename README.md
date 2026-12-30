# 学生成绩管理系统（scoreweb）

| 项 | 内容 |
|---|---|
| 课程 | Java EE 及高级开发 · 课程设计 |
| 题目 | 班级学生成绩管理系统（课程设计自选题目，无题库编号） |
| 作者 | 陈春丽（24110741109，软件工程 2 班） |
| 技术基线 | **Java EE 8（`javax.servlet.*`）+ JDK 8 + Tomcat 9 + MySQL 8** |
| 形态 | Maven WAR，上下文路径 `/class-score` |
| 版本 | v1.0（管理员 / 教师 / 学生三角色） |

## 一、系统简介

面向单个教学班的成绩管理系统，提供三类角色、按角色隔离的权限与完整成绩业务闭环：

| 角色 | 功能 |
|---|---|
| **管理员 ADMIN** | 数据总览（用户数、成绩数、班级/科目统计、最近留痕）、用户管理（新增、编辑、重置密码、启用/停用、删除）、班级管理、科目管理、系统状态 |
| **教师 TEACHER** | 成绩列表（班级 + 科目 + 学号/姓名筛选、分页）、录入、修改（留痕）、删除（留痕）、导出 CSV、科目与班级统计、操作留痕查询 |
| **学生 STUDENT** | 查看本人成绩与汇总（科目数、总分、平均分、及格科目）、与班级平均分对比的成绩趋势、修改本人密码 |
| 所有角色 | 登录 / 退出、修改本人密码 |

**权限模型**：登录后按角色跳转首页（管理员 `/admin/overview`、教师 `/scores`、学生 `/my-scores`）；`AuthFilter` 统一拦截，管理员仅可访问 `/admin/**`，教师仅可访问 `/scores`、`/stats`，学生仅可访问 `/my-scores`，互访一律 302 回各自首页。学生端学号只取自会话，接口不接受学号参数。

## 二、技术栈

| 类别 | 选型 |
|---|---|
| 运行平台 | Java EE 8（Web Profile），只用 `javax.servlet.*`，**不使用** `jakarta.*` |
| Web 容器 | Apache Tomcat 9.0.x（Servlet 4.0 / JSP 2.3） |
| JDK | 1.8（`maven.compiler.source/target = 8`） |
| 数据库 | MySQL 8.0，InnoDB + utf8mb4，驱动 `mysql-connector-java 8.0.30` |
| 视图 | JSP 2.3 + JSTL 1.2（视图统一放在 `WEB-INF/views`，不可直接访问） |
| 数据访问 | 手写 JDBC DAO，SQL 只出现在 `dao` 层 |
| 安全 | PBKDF2WithHmacSHA1 加盐哈希（20000 次迭代、256 位、16 字节随机盐）+ 恒定时间比较；全部 SQL 参数化 |
| 构建 | Maven（`maven-war-plugin`，`finalName=class-score`），产物 `target/class-score.war` |

## 三、仓库目录结构

```
javaee-cd-2026-24110741109-chenchunli
├─ README.md                     # 本文件
├─ AI_LOG.md                     # AI 协作日志
├─ DEPLOY.md                     # 部署手册
├─ db/schema.sql                 # 建库建表 + 三角色初始账号 + 示例数据
├─ docs/
│  ├─ 需求/                       # 需求规格说明书（含版本演进）
│  ├─ 设计/                       # 架构设计、数据库设计、接口清单
│  ├─ 测试/                       # 测试用例集、测试报告、缺陷登记
│  └─ 答辩/                       # 工程总结报告
├─ scripts/                      # 部署与自检脚本
└─ src/main
   ├─ java/com/example
   │  ├─ entity/     User、ClassInfo、SubjectInfo、ScoreRecord、ScoreChangeLog、SubjectStat、ClassStat、StudentTrend
   │  ├─ dao/        UserDao、ClassDao、SubjectDao、ScoreDao
   │  ├─ service/    UserService、ClassService、SubjectService、ScoreService
   │  ├─ servlet/    Login/Logout/Password/Score/Stats/MyScores/Health + AdminUser/AdminClass/AdminSubject/AdminOverview/AdminStatus
   │  ├─ filter/     EncodingFilter（UTF-8）、AuthFilter（登录 + 角色分流）
   │  ├─ common/     AppException、DaoException、ServiceException、RowMapper
   │  └─ util/       DBUtil（连接与查询模板）、PasswordUtil（PBKDF2）
   ├─ resources/     db.properties（密码留空，由环境变量注入）
   └─ webapp/        css/app.css、WEB-INF/web.xml、WEB-INF/views/**（登录、改密、成绩、统计、学生端、管理员 5 页）
```

## 四、数据库

```bash
mysql -uroot -p < db/schema.sql
```

| 表 | 说明 |
|---|---|
| `app_user` | 登录用户：`role`（ADMIN/TEACHER/STUDENT）、`student_no`、`class_id`、`status`、`password_hash`、`salt` |
| `class_info` | 班级字典 |
| `subject_info` | 科目字典 |
| `score_record` | 成绩：`unique(student_no, subject)` 保证同一学生同一科目唯一 |
| `score_change_log` | 修改/删除留痕：`operation`（UPDATE/DELETE）、原分数、新分数、操作人 |

## 五、初始账号

由 `db/schema.sql` 写入，口令均为 `123456`，**部署后请立即修改**：

| 用户名 | 角色 | 说明 |
|---|---|---|
| `admin` | 管理员 | 陈春丽 |
| `teacher` | 教师 | 王海 |
| `24110741101` | 学生 | 张三（软件工程2班） |
| `24110741102` | 学生 | 李四（软件工程2班） |
| `24110741103` | 学生 | 王五（软件工程1班） |
| `24110741104` | 学生 | 赵六（软件工程1班） |

## 六、本地运行

前置：JDK 8、Maven 3.6+、MySQL 8、Tomcat 9。

```bash
# 1. 初始化数据库
mysql -uroot -p < db/schema.sql

# 2. 数据库密码不进仓库：用环境变量，或 IDEA 运行配置的 VM options
export DB_PASSWORD='你的密码'          # Windows: set DB_PASSWORD=你的密码
#   IDEA：VM options 填 -Ddb.password=你的密码

# 3. 构建
mvn -B clean package                  # 产物 target/class-score.war

# 4. 部署到 Tomcat 9（上下文 /class-score）
cp target/class-score.war $CATALINA_HOME/webapps/class-score.war
$CATALINA_HOME/bin/startup.sh

# 5. 验证
curl http://localhost:8080/class-score/health
# 浏览器打开 http://localhost:8080/class-score/login
```

`db.properties` 中的连接信息可被环境变量覆盖（优先级：`DB_XXX` 环境变量 > `-Ddb.xxx` > `db.properties`）：`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`。

## 七、主要接口

| 编号 | 方法 | 路径 | 说明 |
|---|---|---|---|
| API-01/02 | GET/POST | `/login` | 登录页 / 登录校验（按角色跳转） |
| API-03 | GET | `/logout` | 退出登录 |
| API-04 | GET/POST | `/password` | 修改本人密码 |
| API-05 | GET | `/scores` | 教师：成绩列表（班级/科目/关键字/分页） |
| API-06 | GET | `/scores?action=add` | 教师：录入页 |
| API-07 | GET | `/scores?action=edit&id=` | 教师：修改页 |
| API-08 | POST | `/scores`（action=update/delete） | 修改 / 删除，均写留痕 |
| API-09 | GET | `/scores?action=logs` | 操作留痕 |
| API-10 | GET | `/scores?action=export` | 导出当前筛选结果为 CSV |
| API-11 | GET | `/stats` | 教师：科目与班级统计 |
| API-12 | GET | `/my-scores` | 学生：本人成绩与趋势 |
| API-13 | GET | `/health` | 健康检查（JSON，200/503） |
| API-14~18 | GET/POST | `/admin/overview`、`/admin/users`、`/admin/classes`、`/admin/subjects`、`/admin/status` | 管理员五个模块 |

完整参数、返回与错误约定见 [docs/设计/接口清单.md](docs/设计/接口清单.md)。

## 八、版本红线自检

```bash
# 必须输出 0（不允许出现 jakarta.*）
grep -r --include=*.java --include=*.jsp --include=*.xml -c "jakarta\." . | grep -v ':0' | wc -l
# 依赖只应出现 javax.servlet
mvn -B dependency:tree | grep -i servlet
```

## 九、已知不足

- 统计口径为全量数据，不区分学期；多学期需要增加 `term` 维度。
- 学生账号与班级的绑定由管理员维护，暂不支持学生自助注册。
- 导出 CSV 单次上限 5000 条（教学班数据量远小于该值）。

## 十、文档索引

| 文档 | 路径 |
|---|---|
| 需求规格说明书 | [docs/需求/](docs/需求/)（v0.1 → v0.5.1；**v0.5.1 为当前有效版本**：48 条可执行验收用例 + 3.13 输入校验数据矩阵，v0.1~v0.4 仅留档） |
| 架构设计说明书（含 ADR） | [docs/设计/架构设计说明书.md](docs/设计/架构设计说明书.md) |
| 数据库设计说明书 | [docs/设计/数据库设计说明书.md](docs/设计/数据库设计说明书.md) |
| 接口清单 | [docs/设计/接口清单.md](docs/设计/接口清单.md) |
| 测试用例集 / 测试报告 / 缺陷登记 | [docs/测试/](docs/测试/) |
| 工程总结报告 | [docs/答辩/](docs/答辩/) |
| 部署手册 | [DEPLOY.md](DEPLOY.md) |
| AI 协作日志 | [AI_LOG.md](AI_LOG.md) |

## 十一、AI 使用声明

本项目在课程允许范围内使用 AI 辅助（代码骨架、文档初稿、SQL 与测试设计），所有 AI 产出均经人工审查、修改与本地实测；AI 曾多次建议越过 JavaEE 8 基线（`jakarta.*`、Tomcat 10、Spring Boot 3），均已拒绝并记录在 [AI_LOG.md](AI_LOG.md)。
