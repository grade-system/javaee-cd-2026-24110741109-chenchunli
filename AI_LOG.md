# AI 使用日志（AI_LOG）

| 项 | 内容 |
|---|---|
| 课程 | Java EE 及高级开发 · 课程设计 |
| 作者 | 陈春丽（24110741109，软件工程 2 班） |
| AI 工具 | Trae（IDE 内置 AI 编程助手），模型 DeepSeek-V4.1-Flash |
| 技术基线 | JavaEE 8（`javax.*`）+ JDK 8 + Tomcat 9 + MySQL 8 |
| 使用范围 | 代码骨架生成、SQL 与 JSP 片段、部署脚本、文档初稿；**所有产物均经人工审查 + 运行验证后才进入仓库** |

## 一、个人使用流程

固定四步，缺一步不算完成：

1. **AI 生成**：一次性给出完整上下文（版本、包名要求、目录结构、已有代码），要求“只输出可编译的完整文件”。
2. **审查**：逐行检查包名（`javax` vs `jakarta`）、依赖版本、SQL 是否参数化、异常是否吞掉、是否引入框架。
3. **运行验证**：`mvn -B clean package` → 部署到 Tomcat 9 → `curl /health` → 浏览器走一遍业务流程（录入、筛选、修改、留痕）。
4. **记录**：把“问什么、AI 怎么答、我改了什么、为什么”写进本文件与 `docs/ai-log.md`。

## 二、关键协作记录（摘要）

| 序号 | 任务 | AI 输出 | 我的处置与理由 |
|---|---|---|---|
| 1 | 生成 `/scores` Servlet | 完整代码，但 `import jakarta.servlet.*`，并建议“升级 Tomcat 10” | 全部改回 `javax.servlet.*`。Tomcat 9 不存在 jakarta 包，升级会破坏课程基线 |
| 2 | 查询 `score_record` 的 DAO | 每个方法 `DriverManager` 新建连接，try-finally 关闭 | 抽出 `DBUtil` 模板方法与 `RowMapper`，DAO 只留 SQL 与映射，减少重复与漏关连接 |
| 3 | JSP 遍历成绩并标记及格 | `c:forEach + c:choose` 片段，未格式化时间 | 采用，补 `fmt:formatDate` |
| 4 | 平均分与及格率 | 建议在 JSP 用 `<% %>` 脚本片段循环计算 | 拒绝。统计放 Service，Servlet 设 request 属性，JSP 只展示 |
| 5 | 中文姓名乱码 | 建议每个 Servlet 手动 `setCharacterEncoding("UTF-8")` | 改为统一 `EncodingFilter` 映射 `/*`，避免遗漏 |
| 6 | 修改成绩并留痕 | 给出 update + insert 两段独立代码 | 合并为 `updateWithLog` 单事务：`setAutoCommit(false)` + `for update` 行锁 + 失败回滚 |
| 7 | 分页 | 只给 `limit offset` 查询 | 补充同条件 `count(*)`，避免总数与列表口径不一致；改用 SQL 聚合统计 |
| 8 | 健康检查 | 建议引入 Spring Boot Actuator `/actuator/health` | 拒绝。项目是传统 WAR，引入 Actuator 会带入 Spring Boot 依赖并改变部署方式；改为 30 行 Servlet |
| 9 | 部署脚本与自检 | 给出 `deploy_war.sh`、`check_deploy.sh` 初稿 | 增加 root 属主目录的 sudo 兜底、等待解压轮询、自动调用 `/health` |
| 10 | 数据库密码 | 初版把密码写进 `db.properties` 并提交 | 改为密码留空 + 环境变量注入（`bin/setenv.sh`），`DBUtil` 空密码时快速失败 |
| 11 | 课程设计文档 | 生成需求/架构文档初稿，部分字段与实际表结构不符（如漏 `uk_student_subject`） | 对照 `sql/class_score.sql` 与源码逐条核对后修正 |

> 完整逐条对话（含 Prompt 原文摘要）见 [docs/ai-log.md](docs/ai-log.md)。

## 三、AI 在版本问题上的错误建议与纠正

| AI 建议 | 冲突点 | 识别方式 | 纠正与验证 |
|---|---|---|---|
| 使用 `jakarta.servlet.http.HttpServlet`，并建议 Tomcat 10 | 基线为 JavaEE 8 + `javax.*` + Tomcat 9；jakarta 包在 Tomcat 9 中不存在 | 看 import 与 `pom.xml` 依赖；`mvn package` 后部署到 Tomcat 9 会抛 `ClassNotFoundException` | 全量替换为 `javax.servlet.*`，依赖 `javax.servlet-api 4.0.1`；重新打包部署，页面 200，`/health` 正常 |
| 升级 Spring Boot 3 “可以少写配置” | Spring Boot 3 基于 Jakarta EE 9+，要求 JDK 17 | 对照课程基线（JDK 8 + Tomcat 9 + WAR） | 拒绝，保持 Servlet + JSP + JDBC；在 JDK 8 下编译、Tomcat 9 部署验证通过 |
| 用 `Statement` 拼接 SQL | SQL 注入风险 | 审查 SQL 拼接处、含特殊字符输入的测试 | 全部改为 `PreparedStatement` 占位符；含引号的姓名可正常保存 |
| 用 Tomcat 10 的 `web.xml` 命名空间示例 | 命名空间为 Jakarta EE 版本 | 对照 Servlet 4.0 规范（`http://xmlns.jcp.org/xml/ns/javaee`） | 使用 Servlet 4.0 命名空间，Tomcat 9 启动无解析错误 |
| 在 JSP 中直接查数据库（“省一层”） | 破坏分层，JSP 出现 SQL | 对照自己定的分层约束 | 拒绝，保持 servlet → service → dao |
| `docker-compose` 起 Tomcat 9 一键部署 | 本机无 Docker / WSL2，无法完成“提交即验证”，且偏离课程直接部署要求 | 检查本机环境 | 未采用，保留脚本化云服务器部署，理由写入 DEPLOY.md |

**判断依据（通用）**：AI 输出里凡是出现 `jakarta.`、`Tomcat 10`、`JDK 17`、`Spring Boot 3`、`Actuator`、`spring-boot-starter` 关键字，一律先当作“越过版本红线”处理，必须回到 `javax.servlet` + Tomcat 9 + JDK 8 重新核对。

## 四、信任度评估

| 任务类型 | 信任程度 | 原因 |
|---|---|---|
| JSP/JSTL 展示片段、表单结构 | 高 | 语法固定，浏览器一看即知对错 |
| 部署脚本骨架、故障分支清单 | 中高 | 结构可复用，但路径/权限/版本细节必须实测 |
| 业务校验与事务代码 | 中 | 逻辑正确性需靠单元测试与并发/异常场景验证 |
| 数据库表结构与索引设计 | 中低 | AI 常忽略唯一约束、口径一致性、反范式取舍 |
| 版本与依赖选择（Tomcat/JDK/包名） | 低 | 多次给出越过 JavaEE 8 基线的建议 |

## 五、结论

在固定 JavaEE 8 技术栈下，AI 最大的价值是**把重复的样板代码与文档骨架快速铺好**，让我把时间放在业务规则、事务一致性和部署验证上；最大的风险是**默认按最新版本给方案**，一不小心就滑到 `jakarta.*` / Tomcat 10。因此“先审查包名与依赖、再运行验证、最后记录”这三步不能省。
