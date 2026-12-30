# AI 辅助开发对话记录

> 课程：Java Web 应用　　题目：大学成绩管理系统
> 说明：本项目在开发过程中使用了 **豆包 AI（Doubao）** 作为编程与写作辅助工具，以下为完整的对话记录摘要，
> 按时间顺序整理，包含提问原文、AI 关键回复以及本人对结果的核验与修改。

## 一、使用的 AI 工具说明

| 项目 | 说明 |
| --- | --- |
| AI 产品 | 豆包（Doubao）AI 助手，桌面客户端 |
| 使用方式 | 自然语言对话 + 代码/文件生成，运行在本人本机与云主机环境 |
| 参与环节 | 技术选型论证、数据库设计、后端接口与业务代码生成、前端页面生成、测试数据生成、Docker 部署脚本、报告排版辅助 |
| 核验方式 | 所有生成代码均经过编译、启动 MySQL 8 执行 SQL、接口调用与浏览器操作验证，截图见报告附录 3；接口测试以实际请求、返回结果和页面现象为准 |

## 二、对话记录

### 第 1 轮：题目选择

**我：** 课程设计要求在「大学成绩管理系统」和「计算机学科在线作业系统」中二选一，用 Spring Boot 4 + Vue 3 实现，
要有足够测试数据和 Docker 部署。这两个题目里面选个简单好上手的题目。

**AI：** 建议选「大学成绩管理系统」。理由：
1. 业务主线清晰（基础数据 → 排课 → 成绩录入 → 提交 → 查询 → 统计），是一个标准的 CRUD + 业务流程系统，
   不像在线作业系统涉及文件上传、查重、截止时间等额外复杂度；
2. 实体关系规整，适合画 E-R 图、体现数据库设计能力；
3. 成绩统计（分布、及格率、绩点排名）天然适合用 ECharts 展示，容易做出「高校真实业务」的效果；
4. 测试数据可以用脚本批量生成，容易满足「多专业、多班级、多课程、多角色」的要求。

**我的核验：** 采纳该建议，确定题目为「大学成绩管理系统」。

---

### 第 2 轮：环境与可行性确认

**我：** 先确认本机能不能跑 Spring Boot 4，需要 Java 17+ 和 Maven。

**AI：** 检测到本机只安装了 JDK 1.8，没有 Maven 和 Docker；另有 Linux 云主机可用（可作为构建环境）。
建议在云主机安装 JDK 21 + Maven 3.6.3 完成编译验证，本机保留源码与文档。随后确认 Maven 中央仓库可以正常访问。

**我的核验：** 在云主机安装 `openjdk-21-jdk-headless` 与 `maven`，`mvn -v` 显示 Maven 3.6.3 + Java 21，
用最小 pom 试构建 Spring Boot 4.0.11 成功，确认技术路线可行。

---

### 第 3 轮：技术选型与分层设计

**我：** 后端用 Spring Boot 4，持久层用 MyBatis 还是 JPA？权限怎么做比较稳妥，不引入 Spring Security 行不行？

**AI：** 给出两点建议：
1. 用 **MyBatis 4.1.0**（官方已提供适配 Spring Boot 4 的 starter），配合 `map-underscore-to-camel-case`，
   复杂统计 SQL 比 JPA 更直观，也符合课程中「Mapper 接口 + 动态 SQL」的教学要求；
2. 认证采用 **自研轻量 JWT（HS256）+ HandlerInterceptor + `@RequireRole` 注解**，不引入 Spring Security：
   依赖少、链路清晰，登录 → 校验 Token → 角色鉴权 → 业务方法，便于在报告中讲清安全设计。

给出的分层结构：`controller → service → mapper → MySQL`，公共层包含统一响应 `Result`、分页 `PageResult`、
全局异常处理、成绩计算规则 `ScoreRule`。

**我的核验：** 采纳。后续 10 张表、62 个 Java 文件均按此结构落地，`mvn compile` 一次通过。

---

### 第 4 轮：数据库设计

**我：** 帮我设计成绩管理系统的表结构，要能支撑排课和多学期成绩，字段给中文注释。

**AI：** 设计 10 张表：`department`、`major`、`clazz`、`student`、`teacher`、`course`、`semester`、
`teaching_task`、`score`、`sys_user`，并说明关键设计：
- **教学任务表**是核心：`(semester_id, course_id, teacher_id, clazz_id)` 唯一，一次开课对应一条任务；
- **成绩表**以 `(task_id, student_id)` 唯一，用 `ON DUPLICATE KEY UPDATE` 支持「暂存—反复修改」；
- 成绩分 `status`（0 暂存 / 1 已提交），提交后锁定，体现教务「成绩提交后不可随意改动」的规则；
- 额外建 `v_score_detail` 视图，把成绩、学生、班级、专业、课程、教师、学期一次性关联，便于统计查询。

**我的核验：** 在 MySQL 8.0.46 中执行 `01_schema.sql` 建表成功；对 `score` 表加了 `uk_score` 唯一索引，
并把 `course.credit` 改为 `DECIMAL(3,1)` 以避免浮点误差。

---

### 第 5 轮：测试数据生成

**我：** 需要多角色、多专业、多班级、多课程的全量业务数据，数据量要够演示，但 SQL 文件不能太大。

**AI：** 用 Python 脚本生成 `02_data.sql`：4 个院系、5 个专业、10 个班级、220 名学生（每班 22 人）、
20 名教师、20 门课程、3 个学期、150 条教学任务、3000 条成绩记录、241 个账号。
成绩按「学生能力值 + 课程难度 + 随机扰动」的正态分布生成，保证平均分、及格率、绩点排名具有真实感；
当前学期刻意保留「3 个任务已提交 / 1 个任务部分录入 / 1 个任务未录入」，用于演示成绩录入与提交全流程。
密码用 PBKDF2（10000 次迭代 + 随机盐）预生成，与后端 `PasswordUtil` 算法一致。

**我的核验：** 导入后执行统计 SQL：学生 220、成绩 3000、任务 150，与预期一致；
用 `admin/123456`、`T2024008/123456`、`20240201/123456` 三个账号登录验证通过。

---

### 第 6 轮：后端核心业务

**我：** 写成绩录入与提交的业务逻辑，重点处理「教师只能改自己的课」和「提交后锁定」。

**AI：** 给出 `ScoreService`：
- `listByTask`：左连接学生表与成绩表，未录入的学生也会返回，前端可以一次性铺满名单；
- `saveBatch`：先 `checkTeacher` 校验任务归属，再校验 0–100 分区间，服务端重新计算总评与绩点后入库（不信任前端数值）；
- `submit`：比对「已录入条数」与「班级人数」，未录满直接拒绝提交，并返回还差几人；
- `unlock`：仅管理员可调用，把 `status` 置 0 并清空提交时间。

**我的核验：** 接口联调时发现「提交后仍可保存」的漏洞——原判断依赖 `submittedCount`，在部分提交场景下失效，
改为「任务下已提交记录数 > 0 且无暂存记录」双重判断后修复；并用 Postman 复现「还有 8 名学生未录入成绩，无法提交」提示。

---

### 第 7 轮：一个真实的 Bug

**我：** 学生查成绩接口报 500，日志是 `BadSqlGrammarException`，SQL 里出现了 `<if test=...>` 原文。

**AI：** 原因是 `@Select` 注解里使用了 `<if>` 动态标签但没有用 `<script>` 包裹，MyBatis 把它当成普通 SQL 文本。
解决方法：整段 SQL 用 `<script>…</script>` 包裹，或改用 XML Mapper。同时提醒：`Map` 返回值不会走驼峰转换，
聚合查询要显式 `as avgScore` 起别名。

**我的核验：** 按建议修复后接口返回正常，并把统计类 SQL 的别名统一改为驼峰，前端无需再做字段映射。

---

### 第 8 轮：前端架构

**我：** 前端用 Vue 3 + Element Plus，需要按角色显示不同菜单，页面要适配 1366 和 1920 分辨率。

**AI：** 给出方案：Vite 6 + Vue Router 4 + Pinia + Axios 拦截器（自动带 Token、统一错误提示、401 跳登录）；
路由 `meta.roles` 控制访问，`MainLayout` 根据 `role` 渲染菜单；用 CSS Grid 的 `auto-fit` 实现统计卡片自适应，
表格列宽用固定宽 + `show-overflow-tooltip` 保证小屏不溢出。共 14 个页面：登录、首页、7 个基础数据页、
教学任务、成绩录入、我的成绩、统计分析、个人中心；另有主布局、图表封装等组件，前端 `src` 下共 17 个 `.vue` 文件。

**我的核验：** 初次截图发现「成绩录入」表格右侧状态列被裁切，按 AI 建议把学号、成绩列宽收窄
（合计从 875px 降到 735px）后显示完整；同时把图表右轴范围由 80–100 调整为 94–100，及格率曲线才有区分度。

---

### 第 9 轮：统计图表

**我：** 首页各专业对比图里，及格率曲线几乎是一条直线，看不出来差异。

**AI：** 双 Y 轴场景下两个系列量纲差异太大（平均分 50–100，及格率 94–100），建议：
右轴范围收紧到 94–100；柱状图顶部显示数值标签；及格率用平滑折线 + 数据点标记；图例放到下方避免遮挡。

**我的核验：** 调整后曲线能清晰反映「工业软件」专业及格率偏低的情况，与数据一致。

---

### 第 10 轮：Docker 部署

**我：** 帮我写 Docker 部署方案，要求一条命令起 MySQL + 后端 + 前端。

**AI：** 采用三个服务的 `docker-compose.yml`：MySQL 8 挂载 `sql/01_schema.sql`、`02_data.sql` 到
`/docker-entrypoint-initdb.d/` 首次自动初始化，并配置 `healthcheck`；后端多阶段构建（maven 编译 → JRE 运行镜像）；
前端 node 构建后交给 Nginx 托管，`nginx.conf` 中把 `/api/` 反向代理到 `backend:8080`，并为 SPA 配置
`try_files ... /index.html` 回退。对外端口：前端 8080，后端 9090，MySQL 3307。

**我的核验：** 按脚本文件名字典序，`data.sql` 会先于 `schema.sql` 执行，因此改名为 `01_schema.sql`、`02_data.sql`；
在本地验证了后端 jar 与前端 `dist` 均可正常启动。2026 年 12 月 30 日又在 Windows 本机安装 Docker Desktop 29.10.2 与 WSL 2，实际执行 `docker compose up -d --build`，三个容器均启动并完成接口、页面和初始化数据验证。

---

### 第 11 轮：报告撰写与排版

**我：** 按学院模板写课程设计报告，标题黑体四号、小标题黑体小四、正文宋体小四、行距 20 磅，要有 E-R 图和运行截图。

**AI：** 按模板章节生成正文，并用脚本绘制 E-R 图（实体、属性、1:N / M:N 关系）、系统架构图；
把 13 张运行截图按功能模块插入「界面设计」「系统实现」「附录 3」；表格统一使用三线表样式，代码使用等宽字体 + 浅灰底纹。

**我的核验：** 逐节核对字数与事实（接口数量、表数量、测试数据量），删除了 AI 生成的中与实现不符的描述，
并把目录页码按实际排版结果更新。

---

### 第 12 轮：总结

**我：** 帮我梳理「遇到的问题及解决方法」，要写真实踩过的坑。

**AI：** 归纳 4 个真实问题：① 本机 JDK 版本过低导致 Spring Boot 4 无法编译（换 JDK 21 并远程构建）；
② 端口 8080 被占用（改用参数覆盖端口）；③ MyBatis 注解动态 SQL 未用 `<script>` 包裹导致语法错误（已修复）；
④ 双 Y 轴量纲差异导致图表失真（收紧轴范围 + 数值标签）。

**我的核验：** 全部为开发过程中真实发生的问题，保留在报告 7.2 节。

## 三、AI 生成内容的核验清单

| 内容 | 核验方式 | 结论 |
| --- | --- | --- |
| 后端代码（62 个 Java 源文件） | `mvn clean package` 编译 + 启动 + 接口逐条测试 | 通过，修复 1 处 SQL 注解问题 |
| 建表脚本 | MySQL 8.0.46 实际执行 | 通过 |
| 测试数据脚本 | 导入后执行统计 SQL 校验数量 | 通过（220/20/20/150/3000） |
| 前端页面（14 个业务页面，另有布局和图表组件） | `npm run build` + 浏览器逐页操作并人工截图 | 通过，调整 3 处列宽与图表参数 |
| Docker 编排 | Docker Desktop 29.10.2、Docker Compose v5.8.1 实际构建并启动 | 通过：MySQL 容器健康检查为 `healthy`，前端映射 `8080`、后端映射 `9090`；前端首页 HTTP 200，经 Nginx 代理调用登录接口返回 `code=200`；数据库含 220 名学生、20 名教师、20 门课程、150 条教学任务、3000 条成绩 |
| 报告文字 | 与代码、SQL、截图逐条比对 | 修正少量与实现不符的描述 |

---

## 四、需求—设计—实现—验证追踪

这一部分用于说明：课程要求不是停留在文档里，而是能对应到数据库、后端接口、前端页面、测试数据和部署文件。

| 课程要求 | 设计与实现 | 验证方式 |
| --- | --- | --- |
| Spring Boot 4 + Vue 3 | 后端使用 Spring Boot Parent `4.0.11`、Java 21；前端使用 Vue `3.5.13`、Vite `6.0.5`、Element Plus、Pinia、Vue Router、Axios 和 ECharts | 后端执行 `mvn clean package` 成功；前端执行 `npm run build` 成功；登录接口和前端代理登录均验证通过 |
| 适配高校教学场景 | 覆盖院系、专业、班级、学生、教师、课程、学期、教学任务、成绩、系统账号等基础数据，并实现排课、成绩录入、提交、解锁、查询、统计和权限控制 | 导入 SQL 后核对数据量；使用管理员、教师、学生三类账号验证菜单、接口和数据范围 |
| 多角色、多专业、多班级、多课程测试数据 | 4 个院系、5 个专业、10 个班级、220 名学生、20 名教师、20 门课程、3 个学期、150 条教学任务、3000 条成绩、241 个系统账号 | 执行统计 SQL 核对数量；构造已提交、部分录入、未录入等不同成绩状态 |
| 现代 Web 交互与响应式 | 路由角色控制、登录态拦截、统一错误提示、消息反馈、表格溢出提示、统计卡片自适应布局、图表响应式展示 | 在不同浏览器窗口尺寸下检查登录页、首页、成绩录入页和统计页；对列宽和图表轴范围进行过调整 |
| 源代码上传 GitHub | 仓库：`https://github.com/Yekta79/grade-system`；首次提交为 `af91822 feat: 大学成绩管理系统`，共 103 个文件 | 本地 `git status` 显示 `main...origin/main`，远程仓库可访问 |
| Docker 部署演示 | 提供 `docker-compose.yml`、前后端 Dockerfile、Nginx 配置和 MySQL 初始化脚本；MySQL 首次启动自动执行建表和数据脚本 | 已检查编排、端口、健康检查、SQL 文件名顺序和 Nginx 代理配置；**截至本记录整理时，未在具备 Docker 的机器上完成真实 `docker compose up --build` 运行验证**，因此不能把“配置文件已完成”表述成“容器部署已实测通过” |

> 说明：GitHub 提交时通过 `.gitignore` 排除了 `node_modules/`、`target/`、`dist/`、日志、IDE 本地配置和临时文件。这些目录可以通过 `npm install`、`mvn package` 或 Docker 构建重新生成，不应作为源码提交。

## 五、核心业务规则与代码依据

### 1. 成绩计算规则

`ScoreRule` 中把成绩规则集中定义，避免前端计算后被篡改：

```java
总评成绩 = 平时成绩 × 30% + 期末成绩 × 70%
```

计算结果使用 `BigDecimal` 和 `RoundingMode.HALF_UP` 保留一位小数；绩点按五分制分段换算，不及格绩点为 `0`。

教师批量保存成绩时，`ScoreService.saveBatch` 会：

1. 根据 `taskId` 查询教学任务；
2. 校验当前教师是否为该任务的任课教师，管理员可绕过教师归属限制；
3. 校验平时成绩、期末成绩是否为 `0—100`；
4. 由服务端重新计算总评和绩点；
5. 将成绩状态置为暂存；
6. 通过 `scoreMapper.upsert` 写入或更新成绩。

因此，即使浏览器提交的总评、绩点字段被修改，后端也不会采用前端结果。

### 2. 成绩提交与锁定

`ScoreService.submit` 的处理逻辑是：

- 校验教学任务存在；
- 校验当前用户是任课教师或管理员；
- 如果已有提交记录，拒绝重复提交；
- 对比已录入人数和班级人数，未录满时返回“还有 X 名学生未录入成绩”；
- 校验通过后批量把成绩状态更新为已提交。

提交后，`saveBatch` 会检查该任务是否已经存在已提交记录。若成绩已提交，教师再次保存会收到：

```text
该教学任务成绩已提交，如需修改请联系管理员解锁
```

管理员解锁接口为 `POST /scores/unlock/{taskId}`，并且该接口只允许 `ADMIN` 角色调用。

### 3. 教师数据范围控制

`ScoreService.checkTeacher` 实现了“教师只能操作本人任教任务”的规则：

```java
if ("ADMIN".equals(user.getRole())) {
    return;
}
if (!"TEACHER".equals(user.getRole())
        || !task.getTeacherId().equals(user.getRefId())) {
    throw new BusinessException(403, "只能操作本人任教的教学任务");
}
```

这意味着仅在前端隐藏按钮并不能保证安全，后端仍会拒绝越权请求。

### 4. 学生只能查询本人成绩

学生查询接口位于 `ScoreController`：

- `GET /scores/my`
- `GET /scores/my/summary`
- `GET /scores/my/trend`

这些接口均要求 `STUDENT` 角色，并把 `AuthContext.current().getRefId()` 作为学生 ID 传入服务层，而不是接收前端任意指定的 `studentId`。因此学生不能通过修改请求参数查询其他同学的成绩。

### 5. 登录认证和角色鉴权

系统使用轻量 JWT 方案：

1. 登录成功后，后端生成 Token；
2. 前端 Axios 请求拦截器把 Token 放入 `Authorization: Bearer ...`；
3. `AuthInterceptor` 校验 Token，并把当前用户写入 `AuthContext`；
4. 控制器或方法上的 `@RequireRole` 注解决定允许访问的角色；
5. 请求结束后，`afterCompletion` 清除 `AuthContext`，避免线程复用造成用户上下文串号。

`OPTIONS` 预检请求会直接放行；缺少 Token、Token 无效或角色不匹配时，分别由全局异常处理返回统一的 `401`、`403` 业务响应。

### 6. 数据库层面的关键约束

- `teaching_task` 保存学期、课程、教师和班级的关联，是成绩录入和教师权限校验的核心业务对象；
- `score` 对 `(task_id, student_id)` 建立唯一约束，避免同一任务下同一学生出现多条成绩；
- 成绩写入使用 upsert 思路，支持教师反复暂存修改；
- `v_score_detail` 视图把成绩、学生、班级、专业、课程、教师和学期关联起来，降低统计查询中的重复连表成本；
- 成绩状态字段区分暂存和已提交，使“录入中”和“正式提交”成为不同业务状态。

## 六、AI 辅助开发的真实边界

### 1. 本项目中 AI 主要承担的工作

- 题目比较、技术选型和数据库关系设计的初稿；
- Java、Vue、SQL、Dockerfile、Nginx 配置等代码草稿；
- 测试数据生成思路和统计 SQL；
- 报错信息的原因分析、修复建议和报告文字整理；
- 接口字段、页面结构、测试步骤和答辩问题的归纳。

### 2. 人工完成的关键判断

- 最终选择“大学成绩管理系统”，并确定成绩计算、提交锁定、管理员解锁等业务规则；
- 核对数据库表数量、字段、测试数据量和账号数量；
- 实际执行 SQL、启动 MySQL、构建后端、启动前端并进行登录和业务操作验证；
- 对 AI 生成代码中的错误进行复现、定位和修复，例如 MyBatis 动态 SQL 未包裹 `<script>`、成绩提交判断条件不完整等问题；
- 核对报告中的接口数量、页面数量、数据量、截图和运行结果，删除与实际实现不一致的表述；
- 配置本地 MySQL 3307 实例、JDK 21、Maven、前端依赖和 GitHub 推送环境。

### 3. 没有采用的 AI 建议或需要继续核验的内容

- 没有把“代码能生成”直接等同于“业务正确”，成绩权重、绩点分段、提交条件和权限范围均以实际代码与测试结果为准；
- Docker 编排最初因本机缺少 Docker 而只完成静态检查；2026 年 12 月 30 日完成 WSL 2、Docker Desktop 安装和首次构建。首次拉取 Docker Hub 镜像超时，配置国内镜像源后解决；后端 Maven 依赖下载较慢，又增加 `backend/settings-docker.xml` 并在 Dockerfile 中使用阿里云 Maven 源。最终容器启动、登录、页面和数据初始化均验证通过；
- 当前测试以接口调用、页面操作和 SQL 数据核对为主，尚未形成完整的 JUnit 自动化测试集；
- 成绩批量保存采用状态判断和数据库唯一键，未引入乐观锁版本号或分布式锁。该方案适合单机课程演示；若扩展为多人高并发教务系统，可进一步增加 `version` 乐观锁、操作日志、成绩变更审批和 Redis 分布式锁等机制；
- 当前 JWT 方案未实现刷新令牌、服务端 Token 黑名单和细粒度数据权限规则。若用于真实生产环境，还需要补充 Token 过期与刷新、密码强度策略、登录失败锁定、操作审计和敏感数据加密。

## 七、可复现运行步骤

### 1. 启动 MySQL

使用本机独立 MySQL 8 实例，端口为 `3307`，数据库名为 `grade_system`，账号为 `root`。可执行：

```text
C:\Users\lenovo\mysql-local-data\启动MySQL-3307.bat
```

然后在数据库中按顺序执行：

```text
sql/01_schema.sql
sql/02_data.sql
```

### 2. 启动后端

使用 JDK 21 和 Maven 构建：

```powershell
cd backend
mvn clean package
java -jar target/grade-system.jar
```

也可以在 IntelliJ IDEA 中把项目 SDK 设置为 JDK 21，运行 `GradeSystemApplication`。后端默认端口为 `8080`，接口前缀为 `/api`。

### 3. 启动前端

```powershell
cd frontend
npm install
npm run dev
```

启动后访问 Vite 输出的本地地址，通常为：

```text
http://localhost:5173
```

前端开发服务器把 `/api` 请求代理到后端 `http://localhost:8080`。

### 4. 演示账号

所有演示账号密码均为 `123456`：

| 角色 | 账号 | 说明 |
| --- | --- | --- |
| 管理员 | `admin` | 可管理基础数据、教学任务、成绩解锁和查看统计 |
| 教师 | `T2024006`、`T2024008` | 可录入本人教学任务成绩、提交成绩 |
| 学生 | `20240201`、`20230101` | 可查询本人成绩、学分、绩点和学期趋势 |

### 5. Docker 部署的预期命令

安装 Docker Desktop 后，先停止本地占用 `3307`、`8080` 的 MySQL 和后端进程，再执行：

```powershell
docker compose up -d --build
```

首次启动会自动创建 MySQL 数据库、导入建表脚本和测试数据。前端 Nginx 对外映射为 `8080`，因此浏览器访问：

```text
http://localhost:8080
```

若容器已存在但数据卷中已有旧数据，可使用以下命令清理后重新初始化：

```powershell
docker compose down -v
docker compose up -d --build
```

## 八、可用于答辩自查的问题

1. **为什么使用 Spring Boot 4 和 Java 21？**  
   课程要求使用 Spring Boot 4；该版本需要较新的 Java 运行环境，因此本机使用 JDK 21。

2. **为什么持久层选择 MyBatis 而不是 JPA？**  
   系统包含大量成绩关联、统计聚合和动态查询，MyBatis 的 SQL 映射更直观，也便于通过 XML 或注解动态 SQL 控制查询条件；同时符合课程中 Mapper 接口和 SQL 映射的教学内容。

3. **为什么没有使用 Spring Security？**  
   课程设计采用 JWT、拦截器和自定义角色注解实现登录认证与方法级授权，链路更短，便于解释 Token 解析、角色判断和线程上下文清理。真实生产项目仍可使用 Spring Security、方法安全和更完善的 Token 管理机制。

4. **总评和绩点由谁计算？**  
   由后端 `ScoreRule` 计算，前端只负责录入平时成绩和期末成绩，避免浏览器端篡改计算结果。

5. **成绩提交后为什么不能直接修改？**  
   教务成绩需要保留提交状态和审批痕迹。提交后教师不能自行覆盖；确需修改时由管理员解锁，这符合成绩提交后受控修改的业务规则。

6. **教师如何只能操作自己的课程？**  
   后端根据教学任务的 `teacher_id` 与当前登录用户的 `refId` 比较；管理员可执行管理操作，其他教师越权访问会返回 `403`。

7. **学生为什么不能查询别人的成绩？**  
   学生接口不接收任意 `studentId`，而是从登录上下文取得当前学生 ID，再查询本人成绩。

8. **3000 条成绩是否是随机乱填的？**  
   不是完全无规则的随机数。数据生成时结合学生能力、课程难度和随机扰动，使平均分、及格率、绩点排名和成绩分布更接近真实教务数据；但它仍是模拟数据，不能代表真实学校统计结果。

9. **Docker 中如何保证建表脚本先于数据脚本执行？**  
   MySQL 官方镜像按文件名排序执行初始化 SQL，因此将脚本命名为 `01_schema.sql` 和 `02_data.sql`，保证先建表再插入数据。

10. **当前系统还有哪些不足？**  
    缺少自动化测试、成绩变更审批流、操作审计、Token 刷新与黑名单、并发修改控制。Docker 部署已于 2026 年 12 月 30 日在本机完成首次构建、启动和核心接口验证；后续若更换电脑或服务器，仍应重新执行一次完整构建和数据初始化检查。这些内容可以作为后续优化方向，而不是宣称已经实现。

## 九、Docker 首次实机部署记录

### 1. 部署环境

- 操作系统：Windows 11；
- WSL：WSL 2，版本 3.0.5.0；
- Docker Desktop：29.10.2；
- Docker Compose：v5.8.1；
- 项目目录：`C:\Users\lenovo\Doubao\chats\2026-12-21\new-chat\grade-system`。

### 2. 首次构建遇到的问题与处理

**问题一：Docker Hub 拉取超时。**

`mysql:8.0` 等基础镜像访问 `registry-1.docker.io` 超时。处理方式是在 Docker Engine 配置中加入国内镜像源：

```json
{
  "registry-mirrors": [
    "https://docker.1ms.run",
    "https://docker.m.daocloud.io",
    "https://docker.xuanyuan.me",
    "https://docker.nju.edu.cn"
  ]
}
```

重启 Docker Desktop 后，`docker info` 能显示上述镜像地址，MySQL、Maven、JRE、Node 和 Nginx 基础镜像可继续拉取。

**问题二：后端 Maven 依赖下载缓慢。**

后端构建阶段使用 Maven 官方中央仓库，依赖下载速度不稳定。为此新增 `backend/settings-docker.xml`，配置阿里云公共仓库和 Spring 仓库，并把 `backend/Dockerfile` 的两条 Maven 命令改为显式使用该配置：

```dockerfile
COPY settings-docker.xml /root/.m2/settings.xml
RUN mvn -B -s /root/.m2/settings.xml dependency:go-offline
RUN mvn -B -s /root/.m2/settings.xml clean package -DskipTests
```

### 3. 启动与验证命令

```powershell
cd C:\Users\lenovo\Doubao\chats\2026-12-21\new-chat\grade-system
docker compose up -d --build
docker compose ps
docker compose logs --tail=50 backend
```

实际容器状态为：

| 容器 | 状态 | 端口映射 |
| --- | --- | --- |
| `grade-mysql` | `Up (healthy)` | `3307:3306` |
| `grade-backend` | `Up` | `9090:8080` |
| `grade-frontend` | `Up` | `8080:80` |

后端日志出现：

```text
Tomcat started on port 8080 (http) with context path '/api'
Started GradeSystemApplication in 4.109 seconds
```

前端访问结果：

```text
GET http://localhost:8080/ -> HTTP 200
```

经 Nginx 反向代理调用登录接口：

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{"username":"admin","password":"123456"}
```

返回：

```json
{
  "code": 200,
  "msg": "登录成功",
  "data": {
    "username": "admin",
    "role": "ADMIN",
    "realName": "系统管理员"
  }
}
```

数据库初始化数据核对结果：

| 表 | 记录数 |
| --- | ---: |
| `student` | 220 |
| `teacher` | 20 |
| `course` | 20 |
| `teaching_task` | 150 |
| `score` | 3000 |

浏览器演示地址为：

```text
http://localhost:8080
```

演示账号仍为 `admin/123456`、`T2024006/123456`、`20240201/123456`。
