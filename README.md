# JavaEE 课程设计：班级学生成绩管理系统

> 课程设计仓库：`javaee-cd-2026-24110741109-chenchunli`
> 作者：陈春丽（24110741109，软件工程 2 班）
> **题目编号**：`________`（问卷星抽题记录，答辩前填写题目编号与名称）

基于 **Java EE 8（`javax.*`）** 的班级成绩管理系统，使用传统 **Servlet + JSP + JDBC** 分层实现，
部署形态为 **WAR + Tomcat 9 + MySQL 8**。项目不使用 Spring / MyBatis 等框架，全部代码可以在报告中逐行复查。

## 一、文档索引

| 类别 | 文档 | 路径 |
|---|---|---|
| 需求 | 需求规格说明书 **v0.1**（需求冻结稿） | [docs/需求/需求规格说明书-v0.1.md](docs/需求/需求规格说明书-v0.1.md) |
| 需求 | 需求规格说明书 **v0.2**（迭代稿，含异常流程与验收标准） | [docs/需求/需求规格说明书-v0.2.md](docs/需求/需求规格说明书-v0.2.md) |
| 设计 | 架构设计说明书（分层/模块/部署图 + 6 条 ADR） | [docs/设计/架构设计说明书.md](docs/设计/架构设计说明书.md) |
| 设计 | 数据库设计说明书（E-R、表结构、索引、事务） | [docs/设计/数据库设计说明书.md](docs/设计/数据库设计说明书.md) |
| 设计 | 接口清单（路由、参数、返回、错误码） | [docs/设计/接口清单.md](docs/设计/接口清单.md) |
| 测试 | 测试用例集（TC-01~TC-20、UT-01~UT-06） | [docs/测试/测试用例集.md](docs/测试/测试用例集.md) |
| 测试 | 测试报告（19/20 通过，含执行证据） | [docs/测试/测试报告.md](docs/测试/测试报告.md) |
| 测试 | 缺陷登记与回归记录（D-01~D-08） | [docs/测试/缺陷登记.md](docs/测试/缺陷登记.md) |
| 过程 | AI 使用日志（要素：时间/工具/目的/提示要点/产出/采纳与修改） | [AI_LOG.md](AI_LOG.md)、[docs/AI_LOG-详细记录.md](docs/AI_LOG-详细记录.md) |
| 部署 | 部署手册（工件清单 + 12 条故障分支） | [DEPLOY.md](DEPLOY.md) |
| 数据 | 建库脚本与初始化数据 | [db/class_score.sql](db/class_score.sql) |

### AI 工具使用声明

本项目使用 **Trae（IDE 内置 AI 编程助手，模型 DeepSeek-V4.1-Flash）** 辅助生成代码骨架、SQL 片段、部署脚本与文档初稿。
所有 AI 产出均经人工审查（重点检查是否越到 `jakarta.*` / Tomcat 10）、本地构建与运行验证后才进入仓库，
协作过程逐条记录在 [AI_LOG.md](AI_LOG.md)，未采纳的建议与原因一并记录。

## 二、技术栈

| 类别 | 选型 | 说明 |
|---|---|---|
| 运行平台 | **Java EE 8（Web Profile）** | 只使用 `javax.servlet.*`，**不使用** `jakarta.*` |
| Web 容器 | **Apache Tomcat 9.0.x** | Servlet 4.0 / JSP 2.3，JavaEE 8 的参考实现容器 |
| JDK | 1.8 | 编译级别 `source/target = 8` |
| 数据库 | **MySQL 8.0** | 驱动 `mysql-connector-java 8.0.30`，InnoDB + utf8mb4 |
| 视图 | JSP 2.3 + JSTL 1.2 | `javax.servlet:jstl:1.2` |
| 数据访问 | JDBC（手写 DAO） | 无 ORM，SQL 全部集中在 `dao` 层 |
| 构建 | Maven（`maven-war-plugin`） | 产物 `target/class-score.war`，上下文路径 `/class-score` |
| 测试 | JUnit 4.13.2 | 只测不依赖数据库的业务校验与统计 |

> 版本红线：本仓库**不得**出现 `jakarta.*` 包名、Tomcat 10+ 配置或 Jakarta EE 依赖。

## 三、核心功能

1. **登录与退出（双角色）**：教师与学生账号登录（口令 PBKDF2 加盐哈希存储），登录后按角色跳转（教师 → `/scores`，学生 → `/my-scores`）；未登录访问受保护页自动跳登录页，会话 30 分钟超时。
2. **成绩录入**：学号、姓名、班级、科目、分数（0~100），前端必填 + 后端二次校验。
3. **成绩列表**：按科目精确筛选、按学号/姓名模糊搜索、每页 10 条分页，显示记录数、平均分、及格率。
4. **成绩修改（留痕）**：修改必须填写修改人；同一条修改在**同一事务**内更新成绩并写入 `score_change_log`。
5. **修改记录查询**：按学号过滤最近的修改留痕（默认最近 50 条）。
6. **科目统计**：一条聚合 SQL 输出各科目人数、平均分、最高分、最低分、及格率。
7. **健康检查**：`GET /health` 返回 JSON（200/503），包含数据库连通性、记录数、版本与构建时间。
8. **学生自助查询**：学生登录后只能看到本人成绩（科目、班级、分数、是否及格、录入/修改时间）与本人汇总（科目数、总分、平均分、及格科目数）；接口不接受学号参数，学生访问管理端路径一律重定向回学生页。

### 业务规则（后端强制，前端仅做提示）

| 规则 | 实现位置 |
|---|---|
| 同一学生同一科目只允许一条成绩 | `ScoreRecordService.add()` + `ScoreRecordDao.exists()` |
| 分数必须在 0~100 之间 | `ScoreRecordService.add()/updateScore()` |
| 修改成绩必须填写修改人 | `ScoreRecordService.updateScore()` |
| 修改成绩与写留痕必须同成败 | `ScoreRecordDao.updateWithLog()`（`setAutoCommit(false)` + 回滚） |
| 数据库密码缺失时快速失败并提示修法 | `DBUtil.getConnection()` |
| 学生只能看本人成绩（越权防护） | `MyScoresServlet`（学号取自会话）+ `AuthFilter`（按角色分流） |

## 四、仓库目录结构

```
javaee-cd-2026-24110741109-chenchunli
├─ README.md                     # 本文件（题目编号、技术栈、运行步骤、目录说明、AI 声明）
├─ AI_LOG.md                     # AI 协作日志（时间/工具/目的/提示要点/产出/采纳与修改）
├─ DEPLOY.md                     # 从零部署手册（含 12 条故障分支）
├─ db/class_score.sql            # 建库建表 + 最小权限账号 + 初始数据
├─ docs/
│  ├─ 需求/                       # 需求规格说明书 v0.1、v0.2（版本演进）
│  ├─ 设计/                       # 架构设计说明书、数据库设计说明书、接口清单
│  ├─ 测试/                       # 测试用例集、测试报告、缺陷登记与回归
│  ├─ AI_LOG-详细记录.md           # AI 协作原始对话记录
│  └─ 实验过程/                    # 课程实验阶段的过程材料
├─ scripts/
│  ├─ deploy_war.sh              # 复制 WAR、清理旧目录、等解压、调 /health
│  ├─ check_deploy.sh            # 进程/端口/解压/健康/业务页 5 项自检
│  └─ tomcat-setenv.sh.template  # Tomcat 9 环境变量模板（DB_URL/USERNAME/PASSWORD）
└─ src/
   ├─ main/java/com/example
   │  ├─ entity/     ScoreRecord、ScoreChangeLog、SubjectStat、User
   │  ├─ dao/        ScoreRecordDao、UserDao（全部 SQL 与结果集映射）
   │  ├─ service/    ScoreRecordService（校验、事务编排、统计口径）、UserService（登录校验）
   │  ├─ servlet/    ScoreRecordServlet(/scores)、StatsServlet(/stats)、HealthServlet(/health)、
   │  │              LoginServlet(/login)、LogoutServlet(/logout)、MyScoresServlet(/my-scores)
   │  ├─ filter/     EncodingFilter（UTF-8）、AuthFilter（登录拦截 + 师生角色分流）
   │  └─ util/       DBUtil（连接、参数化查询、配置读取）、PasswordUtil（PBKDF2 哈希/校验）
   ├─ main/resources/  db.properties（密码留空）、db.properties.template、build.properties
   ├─ main/webapp/     login.jsp、list.jsp、add.jsp、edit.jsp、logs.jsp、stats.jsp、my-scores.jsp、WEB-INF/web.xml
   └─ test/java/       ScoreRecordServiceTest（6 个单元测试）
```

## 五、本地开发启动

前置：JDK 8、Maven 3.6+、MySQL 8。

```bash
# 1. 取代码
git clone https://github.com/grade-system/javaee-cd-2026-24110741109-chenchunli.git
cd javaee-cd-2026-24110741109-chenchunli

# 2. 初始化数据库（建库、建表、建最小权限账号、插入 6 条示例数据）
mysql -uroot -p < db/class_score.sql

# 3. 配置数据库密码：不要写进 db.properties，用环境变量
export DB_PASSWORD='Score@2026'      # Windows: set DB_PASSWORD=Score@2026

# 4. 构建
mvn -B clean package                # 产物 target/class-score.war

# 5. 部署到本地 Tomcat 9
cp target/class-score.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh       # Windows: %CATALINA_HOME%\bin\startup.bat

# 6. 验证
curl http://localhost:8080/class-score/health
# 浏览器打开 http://localhost:8080/class-score/scores
```

可选环境变量（优先级高于 `db.properties`）：`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`。

默认登录账号（由 `db/class_score.sql` 写入，**部署后请立即修改**）：

| 用户名 | 初始密码 | 角色 | 说明 |
|---|---|---|---|
| teacher | 123456 | TEACHER | 可查看全部成绩、录入、修改、看统计与留痕 |
| 24110741101 | 123456 | STUDENT | 绑定学号 24110741101，只能查看本人成绩（`/my-scores`） |


## 六、部署方式

完整步骤、部署工件清单与故障分支见 **[DEPLOY.md](DEPLOY.md)**：

- 环境要求：JDK 8 + Tomcat 9 + MySQL 8（Linux 服务器）
- 三步部署：`db/class_score.sql` → `scripts/tomcat-setenv.sh.template` 配置密码 → `scripts/deploy_war.sh`
- 部署后自检：`scripts/check_deploy.sh`（输出 `PASS=5 FAIL=0` 表示全部通过）
- 故障分支：端口冲突、数据库连接失败、Tomcat 版本不对、WAR 未解压、上下文路径错误、root 属主导致解压失败等 12 条

## 七、版本红线自检

```bash
# 必须输出 0
grep -r --include=*.java --include=*.jsp --include=*.xml -c "jakarta\." . | grep -v ':0' | wc -l
# 依赖只应出现 javax.servlet
mvn -B dependency:tree | grep -i servlet
```

## 八、已知不足

- 统计口径为全量学生（不区分学期），多学期场景需要增加 `term` 字段。
- 空表场景（TC-07）尚未在测试库实测，答辩前补一次回归。

## 九、测试与验证

```bash
mvn -B test                      # 6 个单元测试，当前 6/6 通过
mysql -uroot -p < db/class_score.sql
curl http://localhost:8080/class-score/health
./scripts/check_deploy.sh        # 部署后 5 项自检
```

测试结果与缺陷记录见 [docs/测试/测试报告.md](docs/测试/测试报告.md)；接口定义见 [docs/设计/接口清单.md](docs/设计/接口清单.md)。
