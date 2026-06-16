<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="com.taskmanager.model.User" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("../login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>标签管理 - TaskManager</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <link rel="stylesheet" href="../css/style.css">
    <link rel="stylesheet" href="../css/responsive.css">
    <link rel="stylesheet" href="../css/mobile-responsive.css">
    <link rel="stylesheet" href="../css/theme.css">
    <script src="../js/theme.js"></script>
    <style>
        .tag-manager {
            padding: 20px;
        }
        .tag-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 25px;
        }
        .tag-header h2 {
            margin: 0;
            color: var(--text-primary);
        }
        .btn {
            padding: 10px 20px;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-size: 14px;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            transition: all 0.3s;
        }
        .btn-primary {
            background: var(--primary-color);
            color: white;
        }
        .btn-primary:hover {
            background: var(--primary-dark);
        }
        .btn-info {
            background: #3498db;
            color: white;
        }
        .btn-info:hover {
            background: #2980b9;
        }
        .btn-danger {
            background: #e74c3c;
            color: white;
        }
        .btn-danger:hover {
            background: #c0392b;
        }
        .tag-list {
            display: grid;
            gap: 15px;
        }
        .tag-item {
            background: var(--card-bg);
            border-radius: 12px;
            padding: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            border: 1px solid var(--border-color);
            transition: transform 0.2s;
        }
        .tag-item:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(0,0,0,0.1);
        }
        .tag-info {
            display: flex;
            align-items: center;
            gap: 15px;
        }
        .tag-dot {
            width: 12px;
            height: 12px;
            border-radius: 50%;
        }
        .tag-name {
            font-size: 16px;
            font-weight: 500;
        }
        .tag-actions {
            display: flex;
            gap: 10px;
        }
        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: var(--text-secondary);
        }
        .empty-state i {
            font-size: 64px;
            margin-bottom: 20px;
            opacity: 0.5;
        }
        .modal {
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0,0,0,0.5);
            z-index: 1000;
        }
        .modal.show {
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .modal-content {
            background: var(--card-bg);
            border-radius: 12px;
            padding: 30px;
            max-width: 500px;
            width: 90%;
        }
        .modal-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20px;
        }
        .modal-header h3 {
            margin: 0;
        }
        .close-btn {
            background: none;
            border: none;
            font-size: 24px;
            cursor: pointer;
            color: var(--text-secondary);
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            display: block;
            margin-bottom: 8px;
            font-weight: 500;
        }
        .form-group input {
            width: 100%;
            padding: 10px;
            border: 1px solid var(--border-color);
            border-radius: 6px;
            font-size: 14px;
            background: var(--input-bg);
            color: var(--text-primary);
        }
        .form-group input:focus {
            outline: none;
            border-color: var(--primary-color);
        }
        .color-picker {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
        }
        .color-option {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            cursor: pointer;
            border: 3px solid transparent;
            transition: all 0.2s;
        }
        .color-option:hover {
            transform: scale(1.1);
        }
        .color-option.selected {
            border-color: var(--primary-color);
        }
        .modal-footer {
            display: flex;
            justify-content: flex-end;
            gap: 10px;
            margin-top: 30px;
        }
        .toast {
            position: fixed;
            top: 20px;
            right: 20px;
            padding: 12px 20px;
            border-radius: 8px;
            color: white;
            font-size: 14px;
            z-index: 9999;
            animation: slideIn 0.3s ease;
        }
        .toast-success {
            background: #27ae60;
        }
        .toast-error {
            background: #e74c3c;
        }
        @keyframes slideIn {
            from {
                transform: translateX(100%);
                opacity: 0;
            }
            to {
                transform: translateX(0);
                opacity: 1;
            }
        }
    </style>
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
                <a href="template-list.jsp" class="navbar-item">任务模板</a>
                <a href="tag-list.jsp" class="navbar-item active">标签管理</a>
                <a href="notifications.jsp" class="navbar-item">通知中心</a>
                <button class="theme-toggle" onclick="toggleTheme()">
                    <span class="theme-icon">🌙</span>
                </button>
            </div>
        </div>
    </nav>

    <!-- 主内容区 -->
    <div class="container">
        <div class="content">
            <div class="tag-manager">
                <div class="tag-header">
                    <h2><i class="fas fa-tags"></i> 标签管理</h2>
                    <button class="btn btn-primary" onclick="showCreateModal()">
                        <i class="fas fa-plus"></i> 新建标签
                    </button>
                </div>

                <div id="tagListContainer" class="tag-list">
                    <!-- 标签列表将在这里动态加载 -->
                </div>

                <div id="emptyState" class="empty-state" style="display: none;">
                    <i class="fas fa-tags"></i>
                    <h3>暂无标签</h3>
                    <p>创建您的第一个标签</p>
                </div>
            </div>
        </div>
    </div>

    <!-- 标签编辑模态框 -->
    <div id="tagModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h3 id="modalTitle">新建标签</h3>
                <button class="close-btn" onclick="hideModal()">&times;</button>
            </div>
            <form id="tagForm">
                <input type="hidden" id="tagId" name="tagId" value="">
                <div class="form-group">
                    <label for="tagName">标签名称</label>
                    <input type="text" id="tagName" name="tagName" required maxlength="50" placeholder="请输入标签名称">
                </div>
                <div class="form-group">
                    <label>标签颜色</label>
                    <div class="color-picker">
                        <div class="color-option selected" style="background-color: #e74c3c;" data-color="#e74c3c" onclick="selectColor(this)"></div>
                        <div class="color-option" style="background-color: #3498db;" data-color="#3498db" onclick="selectColor(this)"></div>
                        <div class="color-option" style="background-color: #2ecc71;" data-color="#2ecc71" onclick="selectColor(this)"></div>
                        <div class="color-option" style="background-color: #f39c12;" data-color="#f39c12" onclick="selectColor(this)"></div>
                        <div class="color-option" style="background-color: #9b59b6;" data-color="#9b59b6" onclick="selectColor(this)"></div>
                        <div class="color-option" style="background-color: #1abc9c;" data-color="#1abc9c" onclick="selectColor(this)"></div>
                    </div>
                    <input type="hidden" id="tagColor" name="tagColor" value="#e74c3c">
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn" onclick="hideModal()">取消</button>
                    <button type="submit" class="btn btn-primary">保存</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        let tags = [];
        let selectedColor = '#e74c3c';

        // 页面加载时获取标签
        document.addEventListener('DOMContentLoaded', function() {
            loadTags();
        });

        // 加载标签列表
        async function loadTags() {
            try {
                const response = await fetch('../tag/list', {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json'
                    }
                });

                const result = await response.json();

                if (result.success) {
                    tags = result.data || [];
                    renderTags();
                } else {
                    showToast('加载标签失败: ' + result.message, 'error');
                }
            } catch (error) {
                console.error('加载标签失败:', error);
                showToast('网络错误，请稍后重试', 'error');
            }
        }

        // 渲染标签列表
        function renderTags() {
            const tagListContainer = document.getElementById('tagListContainer');
            const emptyState = document.getElementById('emptyState');

            if (tags.length === 0) {
                tagListContainer.style.display = 'none';
                emptyState.style.display = 'block';
            } else {
                tagListContainer.style.display = 'grid';
                emptyState.style.display = 'none';

                // 重新构建标签HTML
                tagListContainer.innerHTML = '';

                tags.forEach(tag => {
                    const tagDiv = document.createElement('div');
                    tagDiv.className = 'tag-item';

                    // 创建标签信息
                    const tagInfo = document.createElement('div');
                    tagInfo.className = 'tag-info';

                    const tagDot = document.createElement('div');
                    tagDot.className = 'tag-dot';
                    tagDot.style.backgroundColor = tag.color;

                    const tagNameSpan = document.createElement('span');
                    tagNameSpan.className = 'tag-name';
                    tagNameSpan.textContent = tag.tagName;

                    tagInfo.appendChild(tagDot);
                    tagInfo.appendChild(tagNameSpan);

                    // 创建操作按钮
                    const tagActions = document.createElement('div');
                    tagActions.className = 'tag-actions';

                    const editBtn = document.createElement('button');
                    editBtn.className = 'btn btn-info';
                    editBtn.innerHTML = '<i class="fas fa-edit"></i> 编辑';
                    editBtn.onclick = () => editTag(tag.tagId, tag.tagName, tag.color);

                    const deleteBtn = document.createElement('button');
                    deleteBtn.className = 'btn btn-danger';
                    deleteBtn.innerHTML = '<i class="fas fa-trash"></i> 删除';
                    deleteBtn.onclick = () => deleteTag(tag.tagId, tag.tagName);

                    tagActions.appendChild(editBtn);
                    tagActions.appendChild(deleteBtn);

                    tagDiv.appendChild(tagInfo);
                    tagDiv.appendChild(tagActions);

                    tagListContainer.appendChild(tagDiv);
                });
            }
        }

        // HTML转义
        function escapeHtml(text) {
            const div = document.createElement('div');
            div.textContent = text;
            return div.innerHTML;
        }

        // 显示创建标签模态框
        function showCreateModal() {
            document.getElementById('modalTitle').textContent = '新建标签';
            document.getElementById('tagForm').reset();
            document.getElementById('tagId').value = '';
            selectedColor = '#e74c3c';
            document.getElementById('tagColor').value = selectedColor;

            // 重置颜色选择
            document.querySelectorAll('.color-option').forEach(option => {
                option.classList.remove('selected');
            });
            document.querySelector('.color-option[data-color="#e74c3c"]').classList.add('selected');

            document.getElementById('tagModal').classList.add('show');
        }

        // 显示编辑标签模态框
        function editTag(id, name, color) {
            document.getElementById('modalTitle').textContent = '编辑标签';
            document.getElementById('tagId').value = id;
            document.getElementById('tagName').value = name;
            document.getElementById('tagColor').value = color;
            selectedColor = color;

            // 设置颜色选择
            document.querySelectorAll('.color-option').forEach(option => {
                option.classList.remove('selected');
                if (option.dataset.color === color) {
                    option.classList.add('selected');
                }
            });

            document.getElementById('tagModal').classList.add('show');
        }

        // 隐藏模态框
        function hideModal() {
            document.getElementById('tagModal').classList.remove('show');
        }

        // 选择颜色
        function selectColor(element) {
            document.querySelectorAll('.color-option').forEach(option => {
                option.classList.remove('selected');
            });
            element.classList.add('selected');
            selectedColor = element.dataset.color;
            document.getElementById('tagColor').value = selectedColor;
        }

        // 保存标签
        document.getElementById('tagForm').addEventListener('submit', async function(e) {
            e.preventDefault();

            const tagId = document.getElementById('tagId').value;
            const tagName = document.getElementById('tagName').value.trim();
            const tagColor = document.getElementById('tagColor').value;
            const isEdit = tagId && tagId !== '';

            if (!tagName) {
                showToast('请输入标签名称', 'error');
                return;
            }

            try {
                const formData = new FormData();
                formData.append('tagName', tagName);
                formData.append('color', tagColor);
                if (isEdit) {
                    formData.append('tagId', tagId);
                }

                const url = isEdit ? '../tag/update' : '../tag/create';

                const response = await fetch(url, {
                    method: 'POST',
                    body: formData
                });

                const result = await response.json();

                if (result.success) {
                    showToast(isEdit ? '标签更新成功' : '标签创建成功', 'success');
                    hideModal();
                    loadTags(); // 重新加载标签列表
                } else {
                    showToast(result.message || (isEdit ? '标签更新失败' : '标签创建失败'), 'error');
                }
            } catch (error) {
                console.error('保存标签失败:', error);
                showToast('网络错误，请稍后重试', 'error');
            }
        });

        // 删除标签
        async function deleteTag(id, name) {
            if (!confirm('确定要删除标签"' + name + '"吗？此操作不可恢复。')) {
                return;
            }

            try {
                const formData = new FormData();
                formData.append('tagId', id);

                const response = await fetch('../tag/delete', {
                    method: 'POST',
                    body: formData
                });

                const result = await response.json();

                if (result.success) {
                    showToast('标签删除成功', 'success');
                    loadTags(); // 重新加载标签列表
                } else {
                    showToast(result.message || '标签删除失败', 'error');
                }
            } catch (error) {
                console.error('删除标签失败:', error);
                showToast('网络错误，请稍后重试', 'error');
            }
        }

        // 点击模态框外部关闭
        document.getElementById('tagModal').addEventListener('click', function(e) {
            if (e.target === this) {
                hideModal();
            }
        });

        // ESC键关闭模态框
        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                hideModal();
            }
        });

        // 显示提示消息
        function showToast(message, type = 'success') {
            const toast = document.createElement('div');
            toast.className = 'toast toast-' + type;
            toast.textContent = message;

            document.body.appendChild(toast);

            setTimeout(() => {
                toast.remove();
            }, 3000);
        }
    </script>
</body>
</html>
