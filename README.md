<p align="center">
  <h1 align="center">📋 TaskManager — 任务管理工具</h1>
  <p align="center">基于 Java Servlet + JDBC 的轻量级团队任务协作平台</p>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Jakarta_Servlet-5.0-6DB33F" />
  <img src="https://img.shields.io/badge/Maven-3.x-C71A36?logo=apachemaven&logoColor=white" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white" />
  <img src="https://img.shields.io/badge/Gantt_Chart-Frappe-5B5FE3" />
  <img src="https://img.shields.io/badge/license-MIT-green" />
</p>

---

## ✨ 功能特性

### 📋 任务管理
| 功能 | 说明 |
|------|------|
| **CRUD 操作** | 创建/编辑/删除/归档任务 |
| **状态流转** | `pending` → `in_progress` → `completed` → `archived` |
| **优先级** | `high` / `medium` / `low` 三级 |
| **父子任务** | 支持任务拆分为子任务 |
| **批量操作** | 批量删除/修改状态/修改优先级 |
| **软删除** | 回收站机制，30 天可恢复 |

### 👥 协作功能
| 功能 | 说明 |
|------|------|
| **多负责人** | 一个任务可分配多个执行人 |
| **评论系统** | 任务下可发表评论讨论 |
| **附件上传** | 支持文件上传到任务 |
| **通知系统** | 任务分配/评论/状态变更自动通知 |

### 📊 视图与展示
| 功能 | 说明 |
|------|------|
| **列表视图** | 可筛选/排序的传统列表 |
| **看板视图** | 拖拽式 Kanban，按状态分列 |
| **甘特图** | 基于 Frappe Gantt 的时间线视图 |
| **统计面板** | 任务完成率/个人效率/团队统计 |

### 🏷️ 标签与模板
| 功能 | 说明 |
|------|------|
| **标签系统** | 自定义标签，支持颜色，可按标签筛选 |
| **任务模板** | 将常用任务保存为模板，一键创建 |

### 🔐 用户与权限
| 角色 | 权限 |
|------|------|
| **admin** | 全部权限：管理用户/所有任务/系统设置 |
| **member** | 创建任务/管理自己的任务/协作 |
| **guest** | 仅查看被分配的任务 |

### 🎨 用户体验
- **12 套主题**一键切换（`theme.css`）
- **Toast 通知**统一消息提示
- **响应式布局**适配桌面/平板/手机
- **草稿自动保存**防丢失
- **撤销管理器**操作可回退
- **操作历史**完整审计日志

---

## 🚀 快速开始

### 环境要求

| 软件 | 版本 |
|------|------|
| JDK | 21+ |
| MySQL | 8.0+ |
| Maven | 3.3+ |
| Servlet 容器 | Tomcat 10+ / Jetty 11+ |

### 1. 数据库初始化

创建数据库并导入表结构（联系项目管理员获取建表脚本）：

```sql
CREATE DATABASE taskmanager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

配置数据库连接 — 编辑 `src/main/java/com/taskmanager/util/DBUtil.java`：

```java
private static final String URL = "jdbc:mysql://localhost:3306/taskmanager?...";
private static final String USER = "root";
private static final String PASSWORD = "123456";
```

### 2. 编译部署

```bash
# 编译 WAR 包
mvn clean package

# 部署到 Tomcat
cp target/TaskManager-1.0-SNAPSHOT.war $TOMCAT_HOME/webapps/taskmanager.war

# 启动 Tomcat
$TOMCAT_HOME/bin/startup.sh
```

### 3. 访问

```
http://localhost:8080/taskmanager
```

如需开发模式，可直接在 IDE（IntelliJ IDEA）中配置 Tomcat 运行。

---

## 📁 项目结构

```
TaskManager源代码/
├── pom.xml                          # Maven 项目配置
└── src/main/
    ├── java/com/taskmanager/
    │   ├── servlet/                 # 13 个 Servlet 控制器
    │   │   ├── TaskServlet.java     # 任务 CRUD + 批量操作
    │   │   ├── UserServlet.java     # 用户注册/登录/管理
    │   │   ├── AdminServlet.java    # 管理员功能
    │   │   ├── CommentServlet.java  # 评论管理
    │   │   ├── AttachmentServlet.java # 附件上传
    │   │   ├── TagServlet.java      # 标签管理
    │   │   ├── TemplateServlet.java # 任务模板
    │   │   ├── NotificationServlet.java # 通知系统
    │   │   ├── StatisticsServlet.java   # 统计数据
    │   │   ├── ExportServlet.java   # 导出功能
    │   │   ├── OperationHistoryServlet.java # 操作历史
    │   │   ├── ProfileServlet.java  # 个人资料
    │   │   └── SettingsServlet.java # 系统设置
    │   ├── dao/                     # 8 个数据访问对象
    │   │   ├── TaskDAO.java
    │   │   ├── UserDAO.java
    │   │   ├── CommentDAO.java
    │   │   ├── AttachmentDAO.java
    │   │   ├── TagDAO.java
    │   │   ├── TaskTemplateDAO.java
    │   │   ├── NotificationDAO.java
    │   │   └── OperationHistoryDAO.java
    │   ├── model/                   # 8 个数据实体
    │   │   ├── Task.java            # 核心任务模型
    │   │   ├── User.java            # 用户模型
    │   │   ├── Comment.java
    │   │   ├── Attachment.java
    │   │   ├── Tag.java
    │   │   ├── TaskTemplate.java
    │   │   ├── Notification.java
    │   │   └── OperationHistory.java
    │   ├── filter/                  # 3 个过滤器
    │   │   ├── AuthFilter.java      # 登录认证拦截
    │   │   ├── EncodingFilter.java  # UTF-8 编码
    │   │   └── PermissionFilter.java # 权限控制
    │   ├── util/                    # 8 个工具类
    │   │   ├── DBUtil.java          # 数据库连接池
    │   │   ├── JsonUtil.java        # JSON 序列化
    │   │   ├── PasswordUtil.java    # 密码工具
    │   │   ├── DateUtil.java        # 日期格式化
    │   │   ├── LogUtil.java         # 日志工具
    │   │   ├── PropertiesUtil.java  # 配置读取
    │   │   └── OperationHistoryUtil.java # 操作记录
    │   └── test/                    # 性能测试
    │       ├── PerformanceTest.java
    │       └── WebLoadTest.java
    └── webapp/
        ├── index.jsp                # 主页面（含看板/列表/甘特图）
        ├── login.jsp                # 登录页
        ├── register.jsp             # 注册页
        ├── css/                     # 5 个样式文件
        │   ├── style.css            # 主样式
        │   ├── theme.css            # 12 套主题
        │   ├── responsive.css       # 响应式
        │   ├── mobile-responsive.css # 移动端
        │   └── toast.css            # 消息提示
        ├── js/                      # 15+ 个前端脚本
        │   ├── main.js              # 页面初始化
        │   ├── login.js             # 登录逻辑
        │   ├── register.js          # 注册逻辑
        │   ├── task-list.js         # 任务列表
        │   ├── task-detail.js       # 任务详情弹窗
        │   ├── kanban.js            # 看板视图
        │   ├── notifications.js     # 通知组件
        │   ├── statistics.js        # 统计图表
        │   ├── profile.js           # 个人资料
        │   ├── template.js          # 模板管理
        │   ├── tag-manager.js       # 标签管理
        │   ├── theme.js             # 主题切换
        │   ├── toast.js             # Toast 组件
        │   ├── draft.js             # 草稿保存
        │   └── undo-manager.js      # 撤销管理
        ├── lib/frappe-gantt/        # 甘特图库
        └── WEB-INF/web.xml          # Servlet 部署描述符
```

---

## 🏗️ 技术架构

```
┌─────────────────────────────────────────┐
│          前端 (JSP + Vanilla JS)          │
│   index.jsp / login.jsp / register.jsp   │
│   Kanban / Gantt / List View             │
└──────────────────┬──────────────────────┘
                   │ HTTP + JSON
                   ▼
┌─────────────────────────────────────────┐
│          Filter 层 (Servlet Filter)       │
│   AuthFilter → EncodingFilter → Permission│
└──────────────────┬──────────────────────┘
                   ▼
┌─────────────────────────────────────────┐
│        Servlet 层 (13 个 Controller)      │
│   接收 JSON → 调用 DAO → 返回 JSON        │
└──────────────────┬──────────────────────┘
                   ▼
┌─────────────────────────────────────────┐
│          DAO 层 (8 个 Data Access)        │
│   原生 JDBC + SQL 预编译语句              │
└──────────────────┬──────────────────────┘
                   ▼
┌─────────────────────────────────────────┐
│              MySQL 8.0 数据库              │
└─────────────────────────────────────────┘
```

| 层级 | 技术 |
|------|------|
| 构建 | Maven 3.x |
| 后端框架 | Jakarta Servlet 5.0 |
| 数据库 | MySQL 8.0 + JDBC |
| 前端 | JSP + Vanilla JavaScript (Fetch API) |
| 甘特图 | Frappe Gantt |
| JSON | Gson |
| 密码 | SHA-256（`PasswordUtil` 预留接口） |
| 日志 | 自定义 `LogUtil` |

---

## 📄 许可证

[MIT License](./LICENSE)
