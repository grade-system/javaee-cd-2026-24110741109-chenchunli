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
4. **记录**：把“问什么、AI 怎么答、我改了什么、为什么”写进本文件与 `docs/AI_LOG-详细记录.md`。

## 二、关键协作记录

字段说明：**时间**为实际对话日期，**目的**为当时要解决的问题，**产出摘要**为 AI 给出的主要内容，**采纳与修改**为人工处置结果。

| 序号 | 时间 | 目的（提示要点） | 产出摘要 | 采纳与修改 |
|---|---|---|---|---|
| 1 | 2026-11-10 | 生成 `/scores` Servlet，明确要求 JavaEE8（javax） | 完整 Servlet，但 `import jakarta.servlet.*`，并建议“升级 Tomcat 10” | 全部改回 `javax.servlet.*` 后重建，页面 200。理由：Tomcat 9 不存在 jakarta 包 |
| 2 | 2026-11-10 | 写 `score_record` 的查询 DAO | 每个方法 `DriverManager` 新建连接，try-finally 关闭 | 抽出 `DBUtil` 模板方法与 `RowMapper`，DAO 只留 SQL 与映射 |
| 3 | 2026-11-11 | JSP 遍历成绩并标记及格 | `c:forEach + c:choose` 片段，未格式化时间 | 采用，补 `fmt:formatDate` |
| 4 | 2026-11-11 | 计算平均分与及格率 | 建议在 JSP 用 `<% %>` 脚本片段循环计算 | 拒绝。统计放 Service，JSP 只展示；后续改为 SQL 聚合 |
| 5 | 2026-11-12 | 解决中文姓名乱码 | 建议每个 Servlet 手动 `setCharacterEncoding("UTF-8")` | 改为统一 `EncodingFilter` 映射 `/*`，避免遗漏 |
| 6 | 2026-11-18 | 修改成绩并留痕 | 给出 update + insert 两段独立代码 | 合并为 `updateWithLog` 单事务：`for update` 行锁 + 失败回滚 |
| 7 | 2026-11-19 | 列表分页 | 只给 `limit offset` 查询 | 补同条件 `count(*)`；统计改 SQL 聚合，避免口径不一致 |
| 8 | 2026-11-24 | 部署后健康检查 | 建议引入 Spring Boot Actuator `/actuator/health` | 拒绝（会带入 Spring 依赖、改变 WAR 部署）；改为 30 行 Servlet |
| 9 | 2026-11-25 | 部署脚本与自检 | 给出 `deploy_war.sh`、`check_deploy.sh` 初稿 | 增加 root 属主 sudo 兜底、等待解压轮询、自动调 `/health` |
| 10 | 2026-11-26 | 处理数据库密码配置 | 初版把密码写进 `db.properties` 并提交 | 改为密码留空 + 环境变量注入，空密码快速失败 |
| 11 | 2026-12-28 | 课程设计文档整改 | 生成需求/架构/测试文档初稿，部分字段与实际表结构不符（漏 `uk_student_subject`） | 对照 `db/schema.sql` 与源码逐条核对后修正；文档按 需求/设计/测试 重组 |
| 12 | 2026-12-28 | 补登录与权限（需求 v0.2 F8/AC-1） | 建议引入 Spring Security 做登录，或用明文+MD5 存口令 | 拒绝：Spring Security 会带入 Jakarta/Spring 依赖链并改变 WAR 形态；MD5 可被彩虹表反查。改为 `AuthFilter` + `app_user` 表 + PBKDF2WithHmacSHA1（JDK 8 自带）加盐哈希，零新增依赖；实测未登录 302、错误口令提示、登录后 200 |
| 13 | 2026-12-28 | 加学生角色与学生端（需求 v0.3 F9/AC-13~AC-16） | 建议学生页用 `/scores?studentNo=xxx` 传参复用列表 Servlet，并“前端隐藏按钮即可” | 拒绝：URL 带学号可被改成他人学号造成越权，隐藏按钮也不构成权限控制。改为独立 `MyScoresServlet(/my-scores)`，学号只从会话取；`AuthFilter` 按角色分流（学生访问 `/scores`、`/stats` → `/my-scores`，教师访问 `/my-scores` → `/scores`）；`app_user` 增 `student_no` 绑定学号。实测 AC-13~AC-16 四条全通过 |
| 14 | 2026-12-28 | v2 重构：管理员/教师/学生三角色完整功能（需求 v0.4） | 建议“用 Spring Security + Thymeleaf 重写”“密码用 MD5 省事”“权限在 JSP 里用 if 隐藏菜单” | 全部拒绝：Spring 栈会引入 Jakarta 依赖链并改变 WAR 形态；MD5 可被彩虹表反查；JSP 隐藏不构成权限。改为：`AuthFilter` 一处按路径前缀做 RBAC、视图统一移入 `WEB-INF/views`、口令继续 PBKDF2 加盐哈希、修改/删除与留痕同事务。实测 20 条新用例（TC-31~TC-50）全部通过 |
| 15 | 2026-12-28 | 按第 1 轮评审意见整改文档（需求 v0.5、数据库一致性核对、技术决策同步） | 生成 48 条验收用例草稿时，AI 把部分“预期”写成“页面正常显示”这类不可判定表述，并把 `modify_reason` 当作既有字段沿用 | 逐条改为可观测判定（HTTP 状态码、页面文案、库内行数/数值），并按 `show full columns` 实测确认 `modify_reason` 不存在、该字段由 `score_change_log` 承载；核对方法沉淀到《数据库设计说明书》第七节，AI 建议取舍台账同步到架构 ADR-10 |
| 16 | 2026-12-30 | 按第 2 轮评审意见整改（索引依据、接口异常示例、校验数据、技术决策） | AI 按“Spring 习惯”建议给 `ScoreService` 加 `@Transactional`；并顺带把 `student_id`/`subject_id` 当成既有字段写进索引说明 | 两处都不采纳并留档：① 本项目非 Spring 容器，`@Transactional` 没有事务管理器与 AOP 代理不会生效，加注解只会制造“以为有事务”的假象，实际事务边界在 `ScoreDao.writeWithLog`（`setAutoCommit(false)` → `for update` → 写留痕 → commit/rollback），已写入架构 ADR-12；② 成绩表用的是 `student_no` + 科目名，不存在 `student_id`/`subject_id`，已在《数据库设计说明书》3.3 说明取舍与改造成本。另按评审建议补：留痕表加 `idx_log_student` 并用 EXPLAIN 实测命中（rows=1）、接口清单补 API-11 异常响应矩阵与越权示例、需求 3.13 补分数/学号输入数据矩阵，并新增学号格式校验（`\d{6,20}`，缺陷 D-12、用例 TC-51） |

> 完整逐条对话（含 Prompt 原文摘要）见 [docs/AI_LOG-详细记录.md](docs/AI_LOG-详细记录.md)。

## 二之一、代码审查检查点（AI 产出的逐项核对清单）

AI 生成的代码一律按下列检查点过一遍，每项都要有“看什么、不合格长什么样、怎么改”。这也是我把 AI 建议打回重写的具体依据。

### 1. SQL 注入（最高优先级）

| 检查点 | 不合格特征 | 合格做法 | 复核方式 |
|---|---|---|---|
| 是否拼接用户输入 | 出现 `"... where name = '" + name + "'"`、`Statement.executeQuery(拼接串)` | `PreparedStatement` + `?` 占位符，参数走 `setObject/setString` | 全仓搜 `Statement`、`+ "` 出现在 SQL 行；`grep -n "select .*\" *+" src` 应为 0 命中 |
| 动态排序/列名 | 前端参数直接拼进 `order by` | 只允许白名单映射（如 `sort=score` → 固定列名），不接受任意串 | 审查 DAO 中所有 `StringBuilder` 拼接处 |
| 模糊查询 | `like '%" + kw + "%'` | `like ?` 且参数为 `"%" + kw + "%"`，由驱动转义 | 用含 `'`、`%`、`_` 的关键字实测不报错、不返全表 |
| 批量与 `in` 子句 | 用字符串拼 `in (a,b,c)` | 按参数个数生成 `?,?,?` 并逐个绑定 | 审查统计/导出 SQL |
| 二次注入 | 从库里读出的值再拼进 SQL | 库内取出的值同样走占位符 | 审查“先查后改”链路（如 `updateWithLog`） |

### 2. 越权（水平/垂直）

| 检查点 | 不合格特征 | 合格做法 |
|---|---|---|
| 敏感查询是否接受身份参数 | 学生页 `/my-scores?studentNo=xxx`、编辑页 `?userId=` 可改 | 身份只取自会话，接口不接收身份参数（ADR-08） |
| 权限是否只在前端 | JSP 用 `c:if` 隐藏菜单/按钮 | 权限集中在 `AuthFilter`，视图放 `WEB-INF`（ADR-09） |
| 是否按 id 直接操作他人数据 | 修改/删除只校验 id 存在 | 教师/管理员角色内才可操作；学生无任何写接口 |
| 停用账号 | 只在列表标灰 | 登录时校验 `status=1`，停用即拒绝进入业务 |

### 3. 口令与会话

| 检查点 | 不合格特征 | 合格做法 |
|---|---|---|
| 存储 | 明文、MD5、SHA1 单次 | PBKDF2WithHmacSHA1，20000 次迭代、256 位、每用户 16 字节随机盐 |
| 比较 | `equals()` 比较哈希 | `MessageDigest.isEqual` 恒定时间比较 |
| 错误提示 | “用户不存在”/“密码错误”分开提示 | 统一“用户名或密码错误”，避免账号枚举 |
| 会话 | 登录后不换 session、超时过长 | 登录成功重建会话，30 分钟超时，退出 `invalidate()` |
| 日志 | 打印明文口令 | 任何日志、异常信息、`/health` 输出都不含口令 |

### 4. 输出编码与文件导出

| 检查点 | 不合格特征 | 合格做法 |
|---|---|---|
| XSS | JSP 用 `<%= 用户输入 %>` 直出 | JSTL `${}` 默认转义；确需原样输出时显式处理 |
| CSV 注入 | 单元格以 `=`、`+`、`-`、`@` 开头原样输出 | 导出时对这类首字符加前缀转义 |
| 中文乱码 | 导出无 BOM | UTF-8 + BOM，Excel 直接打开不乱码 |
| 文件名 | 用户输入拼进 `Content-Disposition` | 文件名由服务端生成（如 `scores-时间戳.csv`） |

### 5. 事务与一致性

| 检查点 | 不合格特征 | 合格做法 |
|---|---|---|
| 主表与留痕分离提交 | update 成功、insert 留痕失败 | 同一 `Connection`、`setAutoCommit(false)`、失败 `rollback` |
| 并发覆盖 | 直接 `update score = ?` | `select ... for update` 取旧值再更新 |
| 静默吞异常 | `catch (Exception e) {}` | 分层抛出，业务异常给中文提示，系统异常记日志 |

### 6. 版本与依赖（本项目专属红线）

| 检查点 | 不合格特征 | 合格做法 |
|---|---|---|
| 包名 | `jakarta.servlet.*` | `javax.servlet.*` |
| 容器/JDK | Tomcat 10、JDK 17、`maven.compiler.target=17` | Tomcat 9、JDK 8 |
| 依赖 | 出现 `spring-boot-starter`、`spring-security`、`thymeleaf` | 只保留 `javax.servlet-api`、`jstl`、`mysql-connector-j` |
| web.xml | Jakarta 命名空间 | Servlet 4.0 命名空间 `http://xmlns.jcp.org/xml/ns/javaee` |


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
