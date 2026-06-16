<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>任务详情 - 任务管理系统</title>
    <link rel="stylesheet" href="../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/mobile-responsive.css" charset="UTF-8">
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
        <div class="task-detail-container">
            <!-- 任务标题和操作 -->
            <div class="task-detail-header">
                <h2 id="taskTitle">加载中...</h2>
                <div class="task-actions">
                    <button class="btn btn-secondary" onclick="editTask()">编辑</button>
                    <button class="btn btn-danger" onclick="deleteTask()">删除</button>
                    <button class="btn btn-secondary" onclick="goBack()">返回</button>
                </div>
            </div>

            <!-- 任务基本信息 -->
            <div class="task-detail-card">
                <h3>基本信息</h3>
                <div class="task-info-grid">
                    <div class="info-item">
                        <label>状态:</label>
                        <select id="taskStatus" onchange="updateTaskStatus()">
                            <option value="pending">待办</option>
                            <option value="in_progress">进行中</option>
                            <option value="completed">已完成</option>
                        </select>
                    </div>
                    <div class="info-item">
                        <label>优先级:</label>
                        <span id="taskPriority" class="badge"></span>
                    </div>
                    <div class="info-item">
                        <label>创建人:</label>
                        <span id="taskCreator"></span>
                    </div>
                    <div class="info-item">
                        <label>截止日期:</label>
                        <span id="taskDeadline"></span>
                    </div>
                    <div class="info-item">
                        <label>创建时间:</label>
                        <span id="taskCreatedAt"></span>
                    </div>
                    <div class="info-item">
                        <label>更新时间:</label>
                        <span id="taskUpdatedAt"></span>
                    </div>
                </div>
            </div>

            <!-- 任务标签 -->
            <div class="task-detail-card">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px;">
                    <h3 style="margin: 0;">标签</h3>
                    <button class="btn btn-sm btn-secondary" onclick="showTagSelector()">
                        <i class="fas fa-plus"></i> 添加标签
                    </button>
                </div>
                <div id="taskTags" class="task-tags-container">
                    <span style="color: var(--text-secondary);">加载中...</span>
                </div>
            </div>

            <!-- 任务描述 -->
            <div class="task-detail-card">
                <h3>任务描述</h3>
                <div id="taskDescription" class="task-description-content">
                    加载中...
                </div>
            </div>

            <!-- 负责人列表 -->
            <div class="task-detail-card">
                <h3>负责人</h3>
                <div id="assigneesList" class="assignees-list">
                    加载中...
                </div>
            </div>

            <!-- 附件区域 -->
            <div class="task-detail-card">
                <h3>附件 (<span id="attachmentCount">0</span>)</h3>

                <!-- 文件上传 -->
                <div class="attachment-upload-area">
                    <input type="file" id="fileInput" style="display:none" onchange="handleFileSelect(event)">
                    <button class="btn btn-secondary" onclick="document.getElementById('fileInput').click()">
                        📎 上传附件
                    </button>
                    <span id="uploadStatus" class="upload-status"></span>
                </div>

                <!-- 附件列表 -->
                <div id="attachmentsList" class="attachments-list">
                    <p class="empty-message">暂无附件</p>
                </div>
            </div>

            <!-- 评论区域 -->
            <div class="task-detail-card">
                <h3>评论 (<span id="commentCount">0</span>)</h3>

                <!-- 评论输入框 -->
                <div class="comment-input-area">
                    <textarea id="commentInput" class="comment-textarea" placeholder="添加评论..." rows="3"></textarea>
                    <div class="comment-actions">
                        <button class="btn btn-primary" onclick="submitComment()">发表评论</button>
                    </div>
                </div>

                <!-- 评论列表 -->
                <div id="commentsList" class="comments-list">
                    <p class="empty-message">暂无评论</p>
                </div>
            </div>
        </div>
    </div>

    <!-- 标签选择器模态框 -->
    <div id="tagSelectorModal" class="modal">
        <div class="modal-content" style="max-width: 500px;">
            <div class="modal-header">
                <h3>选择标签</h3>
                <button class="close-btn" onclick="hideTagSelector()">&times;</button>
            </div>
            <div style="margin-bottom: 15px;">
                <label style="display: block; margin-bottom: 8px; color: var(--text-primary);">选择要添加的标签：</label>
                <select id="tagSelect" multiple style="width: 100%; min-height: 120px; padding: 10px; border: 1px solid var(--border-color); border-radius: 8px;">
                    <!-- 标签选项将通过JavaScript动态加载 -->
                </select>
                <small style="color: var(--text-secondary);">按住Ctrl键可选择多个标签</small>
            </div>
            <div style="display: flex; gap: 10px; justify-content: flex-end;">
                <button class="btn btn-secondary" onclick="hideTagSelector()">取消</button>
                <button class="btn btn-primary" onclick="addSelectedTags()">添加</button>
            </div>
        </div>
    </div>

    <script src="../js/task-detail.js" charset="UTF-8"></script>
    <script src="../js/tag-manager.js" charset="UTF-8"></script>
    <script>
        // 任务详情页的标签管理功能
        // currentTaskId 已在 task-detail.js 中声明

        // 显示标签选择器
        async function showTagSelector() {
            const modal = document.getElementById('tagSelectorModal');
            const tagSelect = document.getElementById('tagSelect');

            if (!modal || !tagSelect) {
                console.error('找不到标签选择器元素');
                return;
            }

            modal.classList.add('show');
            tagSelect.innerHTML = '<option disabled>加载中...</option>';

            try {
                // 加载所有标签
                const tagsResponse = await fetch('../tag/list');
                const tagsResult = await tagsResponse.json();

                if (!tagsResult.success) {
                    showToast('加载标签列表失败', 'error');
                    tagSelect.innerHTML = '<option disabled>加载失败</option>';
                    return;
                }

                const allTags = tagsResult.data || [];

                // 获取当前任务的标签
                const currentTags = await getCurrentTaskTags();
                const currentTagIds = currentTags.map(tag => tag.tagId);

                // 清空并重新填充选择器
                tagSelect.innerHTML = '';

                if (allTags.length === 0) {
                    tagSelect.innerHTML = '<option disabled>暂无可用标签</option>';
                    return;
                }

                allTags.forEach(tag => {
                    const option = document.createElement('option');
                    option.value = tag.tagId;
                    option.textContent = tag.tagName || tag.name;
                    option.style.backgroundColor = tag.color + '20';
                    option.style.borderLeft = '4px solid ' + tag.color;
                    option.style.paddingLeft = '8px';
                    option.style.marginBottom = '2px';

                    // 如果标签已经被添加到当前任务，则禁用
                    if (currentTagIds.includes(tag.tagId)) {
                        option.disabled = true;
                        option.textContent += ' (已添加)';
                    }

                    tagSelect.appendChild(option);
                });

            } catch (error) {
                console.error('加载标签列表出错:', error);
                showToast('网络错误，请稍后重试', 'error');
                tagSelect.innerHTML = '<option disabled>加载失败</option>';
            }
        }

        // 隐藏标签选择器
        function hideTagSelector() {
            document.getElementById('tagSelectorModal').classList.remove('show');
        }

        // 获取当前任务的标签
        async function getCurrentTaskTags() {
            if (!currentTaskId) return [];

            try {
                const response = await fetch(`../tag/task?id=${currentTaskId}`);
                const result = await response.json();
                return result.success ? result.data : [];
            } catch (error) {
                console.error('获取任务标签失败:', error);
                return [];
            }
        }

        // 添加选中的标签到任务
        async function addSelectedTags() {
            const tagSelect = document.getElementById('tagSelect');
            const selectedTagIds = Array.from(tagSelect.selectedOptions).map(option => option.value);

            if (selectedTagIds.length === 0) {
                showToast('请选择至少一个标签', 'warning');
                return;
            }

            if (!currentTaskId) {
                showToast('任务ID无效', 'error');
                return;
            }

            let successCount = 0;
            let failCount = 0;

            // 逐个添加标签
            for (const tagId of selectedTagIds) {
                try {
                    const formData = new FormData();
                    formData.append('taskId', currentTaskId);
                    formData.append('tagId', tagId);

                    const response = await fetch('../tag/add-to-task', {
                        method: 'POST',
                        body: formData
                    });

                    const result = await response.json();

                    if (result.success) {
                        successCount++;
                    } else {
                        failCount++;
                        console.error('添加标签失败:', result.message);
                    }
                } catch (error) {
                    failCount++;
                    console.error('添加标签出错:', error);
                }
            }

            // 显示结果提示
            if (successCount > 0) {
                showToast('成功添加 ' + successCount + ' 个标签', 'success');
            }
            if (failCount > 0) {
                showToast('有 ' + failCount + ' 个标签添加失败', 'error');
            }

            // 关闭选择器并重新加载标签
            hideTagSelector();
            await loadTaskTags();
        }

        // 加载并显示任务标签
        async function loadTaskTags() {
            const container = document.getElementById('taskTags');
            if (!container) {
                return;
            }

            if (!currentTaskId) {
                container.innerHTML = '<span style="color: var(--text-secondary);">任务ID未设置</span>';
                return;
            }

            container.innerHTML = '<span style="color: var(--text-secondary);">加载中...</span>';

            try {
                const url = '../tag/task?id=' + currentTaskId;

                const response = await fetch(url);
                const result = await response.json();

                if (result.success && result.data) {
                    const tags = result.data;

                    if (tags.length > 0) {
                        container.innerHTML = tags.map(tag => {
                            const tagName = tag.tagName || tag.name;
                            const tagColor = tag.color || '#3498db';

                            return '<span class="task-tag" style="background-color: ' + tagColor + '20; color: ' + tagColor + '; border: 1px solid ' + tagColor + '; padding: 6px 12px; border-radius: 6px; margin-right: 8px; margin-bottom: 8px; display: inline-flex; align-items: center; gap: 8px; font-size: 14px;"><i class="fas fa-tag"></i>' + tagName + '<i class="fas fa-times" style="cursor: pointer; font-size: 12px;" onclick="removeTaskTag(' + tag.tagId + ')" title="移除标签"></i></span>';
                        }).join('');
                    } else {
                        container.innerHTML = '<span style="color: var(--text-secondary);">暂无标签</span>';
                    }
                } else {
                    container.innerHTML = '<span style="color: var(--danger-color);">加载失败: ' + (result.message || '未知错误') + '</span>';
                }
            } catch (error) {
                console.error('[标签加载] 发生错误:', error);
                container.innerHTML = '<span style="color: var(--danger-color);">加载失败</span>';
            }
        }

        // 移除任务标签
        async function removeTaskTag(tagId) {
            if (!confirm('确定要移除此标签吗？')) {
                return;
            }

            if (!currentTaskId) {
                showToast('任务ID无效', 'error');
                return;
            }

            try {
                const formData = new FormData();
                formData.append('taskId', currentTaskId);
                formData.append('tagId', tagId);

                const response = await fetch('../tag/remove-from-task', {
                    method: 'POST',
                    body: formData
                });

                const result = await response.json();

                if (result.success) {
                    showToast('标签移除成功', 'success');
                    await loadTaskTags(); // 重新加载任务标签
                } else {
                    showToast(result.message || '标签移除失败', 'error');
                }
            } catch (error) {
                console.error('移除标签出错:', error);
                showToast('网络错误，请稍后重试', 'error');
            }
        }

        // 重写页面加载函数，添加标签加载
        const originalLoadTask = window.loadTask;
        window.loadTask = async function(taskId) {
            // 设置当前任务ID
            currentTaskId = taskId;

            // 调用原始函数
            if (originalLoadTask) {
                await originalLoadTask(taskId);
            }

            // 加载标签
            loadTaskTags();
        };

        // 显示提示信息（需要实现或引入toast函数）
        function showToast(message, type = 'info') {
            // 简单的实现，可以根据项目需要替换为更好的toast组件
            const toast = document.createElement('div');
            toast.className = `toast toast-${type}`;
            toast.style.cssText = `
                position: fixed;
                top: 20px;
                right: 20px;
                padding: 12px 20px;
                background: ${type == 'success' ? '#28a745' : type == 'error' ? '#dc3545' : type == 'warning' ? '#ffc107' : '#17a2b8'};
                color: white;
                border-radius: 4px;
                box-shadow: 0 2px 8px rgba(0,0,0,0.1);
                z-index: 9999;
            `;
            toast.textContent = message;
            document.body.appendChild(toast);

            setTimeout(() => {
                toast.remove();
            }, 3000);
        }
    </script>
</body>
</html>
