<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>任务模板 - 任务管理系统</title>
    <link rel="stylesheet" href="../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/theme.css" charset="UTF-8">
    <script src="../js/theme.js" charset="UTF-8"></script>
</head>
<body>
    <!-- 导航栏 -->
    <nav class="navbar">
        <div class="navbar-container">
            <div class="navbar-brand">
                <h1>任务管理系统</h1>
            </div>
            <div class="navbar-menu">
                <a href="../index.jsp" class="navbar-item">首页</a>
                <a href="task-list.jsp" class="navbar-item">任务列表</a>
                <a href="kanban.jsp" class="navbar-item">看板视图</a>
                <a href="statistics.jsp" class="navbar-item">统计分析</a>
                <a href="template-list.jsp" class="navbar-item active">任务模板</a>
                <a href="notifications.jsp" class="navbar-item">
                    通知中心 <span id="notificationBadge" class="unread-badge" style="display:none;">0</span>
                </a>
                <button class="theme-toggle" onclick="toggleTheme()" title="切换主题">
                    <span class="theme-icon">🌙</span>
                </button>
                <div class="navbar-item dropdown">
                    <span id="userMenuBtn">
                        ${sessionScope.user.nickname}
                    </span>
                    <div class="dropdown-menu">
                        <a href="../user/logout">退出登录</a>
                    </div>
                </div>
            </div>
        </div>
    </nav>

    <!-- 主内容区 -->
    <div class="container">
        <div class="template-container">
            <div class="template-header">
                <h2>📋 任务模板管理</h2>
                <p class="template-subtitle">创建可复用的任务模板，快速生成标准化任务</p>
                <button class="btn btn-primary" onclick="showCreateTemplateModal()">+ 新建模板</button>
            </div>

            <!-- 模板列表 -->
            <div class="template-grid" id="templateGrid">
                <!-- 模板卡片将通过JavaScript动态生成 -->
                <div class="empty-state">
                    <p>暂无任务模板</p>
                    <p class="empty-hint">点击"新建模板"创建您的第一个任务模板</p>
                </div>
            </div>
        </div>
    </div>

    <!-- 创建模板模态框 -->
    <div id="createTemplateModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>创建任务模板</h2>
                <span class="close" onclick="closeCreateTemplateModal()">&times;</span>
            </div>
            <form id="createTemplateForm">
                <div class="form-group">
                    <label for="templateName">模板名称 *</label>
                    <input type="text" id="templateName" name="templateName" class="form-control"
                           placeholder="例如：周报任务、需求评审、Bug修复" required>
                </div>
                <div class="form-group">
                    <label for="title">任务标题 *</label>
                    <input type="text" id="title" name="title" class="form-control"
                           placeholder="例如：提交本周工作周报" required>
                </div>
                <div class="form-group">
                    <label for="description">任务描述</label>
                    <textarea id="description" name="description" class="form-control" rows="4"
                              placeholder="描述任务的详细内容和要求..."></textarea>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="priority">优先级</label>
                        <select id="priority" name="priority" class="form-control">
                            <option value="low">低</option>
                            <option value="medium" selected>中</option>
                            <option value="high">高</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="estimatedDays">预计完成天数</label>
                        <input type="number" id="estimatedDays" name="estimatedDays"
                               class="form-control" min="1" placeholder="例如：7">
                        <small class="form-hint">创建任务时将自动设置截止日期</small>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" onclick="closeCreateTemplateModal()">取消</button>
                    <button type="submit" class="btn btn-primary">创建模板</button>
                </div>
            </form>
        </div>
    </div>

    <!-- 使用模板模态框 -->
    <div id="useTemplateModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>使用模板创建任务</h2>
                <span class="close" onclick="closeUseTemplateModal()">&times;</span>
            </div>
            <form id="useTemplateForm">
                <input type="hidden" id="useTemplateId" name="templateId">
                <div class="template-preview" id="templatePreview">
                    <!-- 模板预览将在这里显示 -->
                </div>
                <div class="form-group">
                    <label for="useAssignees">指定负责人（可选）</label>
                    <select id="useAssignees" name="assignees" class="form-control" multiple>
                        <!-- 用户列表将动态加载 -->
                    </select>
                    <small class="form-hint">按住Ctrl/Cmd可多选</small>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" onclick="closeUseTemplateModal()">取消</button>
                    <button type="submit" class="btn btn-primary">创建任务</button>
                </div>
            </form>
        </div>
    </div>

    <!-- 编辑模板模态框 -->
    <div id="editTemplateModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>编辑任务模板</h2>
                <span class="close" onclick="closeEditTemplateModal()">&times;</span>
            </div>
            <form id="editTemplateForm">
                <input type="hidden" id="editTemplateId" name="templateId">
                <div class="form-group">
                    <label for="editTemplateName">模板名称 *</label>
                    <input type="text" id="editTemplateName" name="templateName" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="editTitle">任务标题 *</label>
                    <input type="text" id="editTitle" name="title" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="editDescription">任务描述</label>
                    <textarea id="editDescription" name="description" class="form-control" rows="4"></textarea>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="editPriority">优先级</label>
                        <select id="editPriority" name="priority" class="form-control">
                            <option value="low">低</option>
                            <option value="medium">中</option>
                            <option value="high">高</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="editEstimatedDays">预计完成天数</label>
                        <input type="number" id="editEstimatedDays" name="estimatedDays" class="form-control" min="1">
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" onclick="closeEditTemplateModal()">取消</button>
                    <button type="submit" class="btn btn-primary">保存修改</button>
                </div>
            </form>
        </div>
    </div>

    <script src="../js/main.js" charset="UTF-8"></script>
    <script src="../js/template.js" charset="UTF-8"></script>
</body>
</html>
