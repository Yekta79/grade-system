# 大学成绩管理系统（Java Web 课程设计）

基于 **Spring Boot 4 + Vue 3** 前后端分离架构的大学成绩管理系统，面向高校教务真实业务场景，
覆盖「基础数据维护 → 排课（教学任务） → 成绩录入 → 成绩审核提交 → 学生查询 → 统计分析」完整闭环。

## 一、功能概览

| 角色 | 功能 |
| --- | --- |
| 管理员 | 院系 / 专业 / 班级 / 学生 / 教师 / 课程 / 学期管理、教学任务排课、成绩解锁、全校统计分析、首页数据看板 |
| 教师 | 查看本人教学任务、按教学任务录入与暂存成绩、提交成绩（提交后锁定）、查看课程成绩分布、个人中心 |
| 学生 | 查看本人成绩单与绩点、按学期筛选、学期绩点趋势、首页学习情况看板、修改密码 |

核心业务规则：

1. **总评成绩 = 平时成绩 × 30% + 期末成绩 × 70%**，绩点按五分制分段自动换算（≥90 为 4.0，不及格为 0）。
2. 教师只能操作**本人任教**的教学任务；学生只能查看**本人**已公布的成绩。
3. 成绩提交后进入**锁定状态**，教师不可修改，需管理员解锁后重新提交。
4. 学生 / 教师账号在新增学生、教师档案时自动创建，账号为学号 / 工号，初始密码 `123456`。

## 二、技术栈

| 层次 | 技术选型 |
| --- | --- |
| 后端框架 | Spring Boot 4.0.11、Spring MVC、Bean Validation |
| 持久层 | MyBatis 4.1.0（注解 + 动态 SQL）、MySQL 8.0、HikariCP |
| 安全 | 自研 JWT（HS256）+ 拦截器 + `@RequireRole` 角色注解 + PBKDF2 密码加盐存储 |
| 前端 | Vue 3.5、Vite 6、Vue Router 4、Pinia 3、Element Plus 2.9、ECharts 5、Axios |
| 构建部署 | Maven、npm、Docker、Docker Compose、Nginx |
| 开发工具 | IntelliJ IDEA、VS Code、Navicat、Git、Apifox |

## 三、目录结构

```
grade-system/
├── backend/                     # Spring Boot 后端
│   ├── src/main/java/com/jxust/grade/
│   │   ├── common/              # 统一响应、分页、异常处理、成绩规则
│   │   ├── config/              # Web 配置（拦截器、跨域）
│   │   ├── security/            # JWT、密码加密、登录上下文、角色注解
│   │   ├── entity/              # 实体类（10 张表）
│   │   ├── mapper/              # MyBatis 持久层接口
│   │   ├── service/             # 业务层
│   │   ├── controller/          # REST 接口
│   │   ├── dto/ vo/             # 请求/响应对象
│   │   └── GradeSystemApplication.java
│   ├── src/main/resources/application.yml
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                    # Vue 3 前端
│   ├── src/
│   │   ├── api/                 # axios 封装与接口定义
│   │   ├── components/          # ECharts 封装等通用组件
│   │   ├── layout/              # 主框架布局
│   │   ├── router/              # 路由与守卫
│   │   ├── stores/              # Pinia 状态
│   │   ├── utils/               # 格式化工具
│   │   └── views/               # 14 个业务页面
│   ├── Dockerfile
│   ├── nginx.conf
│   └── vite.config.js
├── sql/
│   ├── 01_schema.sql            # 建表语句（10 表 + 1 视图）
│   └── 02_data.sql              # 测试数据（220 学生 / 3000 条成绩）
├── docs/
│   ├── AI对话记录.md            # AI 使用说明与对话记录（随源码提交）
│   ├── 大学成绩管理系统设计报告.docx   # 设计报告，单独提交
│   └── screenshots/             # 系统运行截图（体积较大，未放入源码压缩包）
├── docker-compose.yml
└── README.md
```

## 四、快速开始

### 4.1 环境要求

- JDK 21、Maven 3.6+
- Node.js 18+（推荐 20/22）
- MySQL 8.0

### 4.2 导入数据库

```bash
mysql -uroot -p < sql/01_schema.sql
mysql -uroot -p < sql/02_data.sql
```

### 4.3 启动后端

```bash
cd backend
mvn clean package -DskipTests
java -jar target/grade-system.jar
# 或 mvn spring-boot:run
```

默认连接 `localhost:3306/grade_system`（root / 123456），可通过环境变量
`MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_DB`、`MYSQL_USER`、`MYSQL_PASSWORD` 覆盖。

### 4.4 启动前端

```bash
cd frontend
npm install
npm run dev        # 开发模式，访问 http://localhost:5173
npm run build      # 生产构建，产物在 dist/
```

开发服务器已配置代理，`/api` 请求自动转发至 `http://localhost:8080`。

### 4.5 Docker 一键部署

```bash
docker compose up -d --build
# 前端：http://localhost:8080
# 后端接口：http://localhost:9090/api
```

Docker 首次启动会自动执行 `sql/` 下的建表与测试数据脚本。

## 五、演示账号

| 角色 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `123456` | 全部功能 |
| 教师 | `T2024006` | `123456` | 杨光，Java Web 应用开发 |
| 学生 | `20240201` | `123456` | 孟杰，软件工程2024级2班 |

> 其余教师账号为 `T2024001 ~ T2024020`，学生账号为学号（如 `20230101`），密码同为 `123456`。

## 六、主要接口

| 模块 | 方法与路径 | 说明 |
| --- | --- | --- |
| 认证 | `POST /api/auth/login` | 登录，返回 JWT |
| 认证 | `GET /api/auth/me` | 当前登录用户 |
| 认证 | `PUT /api/auth/password` | 修改密码 |
| 看板 | `GET /api/dashboard` | 按角色返回首页统计 |
| 基础数据 | `GET/POST /api/students` 等 | 7 类基础数据 CRUD |
| 教学任务 | `GET /api/tasks`、`POST /api/tasks` | 排课查询与维护 |
| 成绩 | `GET /api/scores/task/{taskId}` | 按教学任务查询成绩清单 |
| 成绩 | `POST /api/scores/save` | 批量暂存成绩 |
| 成绩 | `POST /api/scores/submit/{taskId}` | 提交成绩（锁定） |
| 成绩 | `POST /api/scores/unlock/{taskId}` | 管理员解锁 |
| 成绩 | `GET /api/scores/my` | 学生查询本人成绩 |
| 统计 | `GET /api/stats/major` 等 | 专业、学期、课程、绩点排名统计 |

## 七、测试数据说明

| 数据 | 数量 |
| --- | --- |
| 院系 / 专业 / 班级 | 4 / 5 / 10 |
| 学生 / 教师 | 220 / 20 |
| 课程 | 20（必修、选修） |
| 学期 | 3（含 1 个当前学期） |
| 教学任务 | 150 |
| 成绩记录 | 3000（含已提交与暂存两种状态） |
| 系统账号 | 241 |

当前学期中刻意保留「已提交 / 部分录入 / 未录入」三种教学任务状态，便于演示成绩录入、
提交锁定、管理员解锁与统计分析全流程。

## 八、常见问题

1. **端口占用**：后端端口在 `application.yml` 中配置，可用 `--server.port=8081` 临时覆盖。
2. **中文乱码**：数据库需使用 `utf8mb4`，脚本已指定；连接串已带 `characterEncoding=utf8`。
3. **Docker 首次启动较慢**：MySQL 初始化需执行 3000 条成绩插入，请等待健康检查通过。
4. **修改默认密码**：登录后进入「个人中心」修改，密码使用 PBKDF2 加盐存储。
