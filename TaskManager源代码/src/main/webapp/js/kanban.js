// 看板视图脚本
let allTasks = [];
let filteredTasks = [];
let currentDraggedTask = null;
let users = [];
let currentTaskId = null;

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    loadUsers();
    loadAllTasks();
    loadNotificationCount();
    setInterval(loadNotificationCount, 30000);

    // 绑定筛选和搜索事件
    document.getElementById('priorityFilter').addEventListener('change', filterTasks);
    document.getElementById('searchInput').addEventListener('input', filterTasks);

    // 绑定创建任务表单提交事件
    document.getElementById('createTaskForm').addEventListener('submit', handleCreateTask);
});

/**
 * 加载所有用户
 */
async function loadUsers() {
    try {
        const response = await fetch('../user/list');
        const result = await response.json();

        if (result.success && result.data) {
            users = result.data;
            renderUserOptions();
        }
    } catch (error) {
        console.error('加载用户列表失败:', error);
    }
}

/**
 * 渲染用户选项
 */
function renderUserOptions() {
    const select = document.getElementById('assignees');
    select.innerHTML = users.map(user =>
        `<option value="${user.userId}">${user.nickname}</option>`
    ).join('');
}

/**
 * 加载所有任务
 */
async function loadAllTasks() {
    try {
        const response = await fetch('../task/list');
        const result = await response.json();

        if (result.success && result.data) {
            allTasks = result.data;
            filteredTasks = [...allTasks];
            renderKanban();
        }
    } catch (error) {
        console.error('加载任务失败:', error);
        alert('加载任务失败,请刷新重试');
    }
}

/**
 * 筛选任务
 */
function filterTasks() {
    const priority = document.getElementById('priorityFilter').value;
    const searchText = document.getElementById('searchInput').value.toLowerCase();

    filteredTasks = allTasks.filter(task => {
        const matchPriority = !priority || task.priority === priority;
        const matchSearch = !searchText ||
            task.title.toLowerCase().includes(searchText) ||
            (task.description && task.description.toLowerCase().includes(searchText));

        return matchPriority && matchSearch;
    });

    renderKanban();
}

/**
 * 渲染看板
 */
function renderKanban() {
    // 按状态分组任务
    const tasksByStatus = {
        pending: filteredTasks.filter(t => t.status === 'pending'),
        in_progress: filteredTasks.filter(t => t.status === 'in_progress'),
        completed: filteredTasks.filter(t => t.status === 'completed')
    };

    // 更新计数
    document.getElementById('pendingCount').textContent = tasksByStatus.pending.length;
    document.getElementById('inProgressCount').textContent = tasksByStatus.in_progress.length;
    document.getElementById('completedCount').textContent = tasksByStatus.completed.length;

    // 渲染各列
    renderColumn('pendingColumn', tasksByStatus.pending);
    renderColumn('inProgressColumn', tasksByStatus.in_progress);
    renderColumn('completedColumn', tasksByStatus.completed);
}

/**
 * 渲染列
 */
function renderColumn(columnId, tasks) {
    const column = document.getElementById(columnId);

    if (tasks.length === 0) {
        column.innerHTML = '<div class="empty-column">暂无任务</div>';
        return;
    }

    column.innerHTML = tasks.map(task => createTaskCard(task)).join('');
}

/**
 * 创建任务卡片HTML
 */
function createTaskCard(task) {
    const priorityClass = `priority-${task.priority}`;
    const priorityText = task.priority === 'high' ? '高' : task.priority === 'medium' ? '中' : '低';

    // 格式化截止日期
    const deadlineText = task.deadline ? formatDate(task.deadline) : '无截止日期';
    const isOverdue = task.deadline && new Date(task.deadline) < new Date() && task.status !== 'completed';

    // 负责人显示
    const assigneesText = task.assignees && task.assignees.length > 0
        ? task.assignees.map(a => a.nickname).join(', ')
        : '未分配';

    return `
        <div class="task-card ${isOverdue ? 'overdue' : ''}"
             draggable="true"
             data-task-id="${task.taskId}"
             ondragstart="dragStart(event)"
             ondragend="dragEnd(event)"
             onclick="showTaskDetail(${task.taskId})">
            <div class="task-card-header">
                <span class="task-priority ${priorityClass}">${priorityText}</span>
                ${isOverdue ? '<span class="task-badge overdue-badge">逾期</span>' : ''}
            </div>
            <div class="task-card-title">${escapeHtml(task.title)}</div>
            <div class="task-card-description">${escapeHtml(task.description || '无描述')}</div>
            <div class="task-card-footer">
                <div class="task-meta">
                    <span>📅 ${deadlineText}</span>
                    <span>👤 ${assigneesText}</span>
                </div>
            </div>
        </div>
    `;
}

/**
 * 拖拽开始
 */
function dragStart(event) {
    currentDraggedTask = event.target;
    event.target.classList.add('dragging');
    event.dataTransfer.effectAllowed = 'move';
    event.dataTransfer.setData('text/html', event.target.innerHTML);
}

/**
 * 拖拽结束
 */
function dragEnd(event) {
    event.target.classList.remove('dragging');
}

/**
 * 允许放置
 */
function allowDrop(event) {
    event.preventDefault();
    event.dataTransfer.dropEffect = 'move';

    // 添加视觉反馈
    const column = event.target.closest('.column-content');
    if (column && !column.classList.contains('drag-over')) {
        column.classList.add('drag-over');
    }
}

/**
 * 放置任务
 */
async function drop(event) {
    event.preventDefault();

    const column = event.target.closest('.column-content');
    if (!column) return;

    // 移除视觉反馈
    column.classList.remove('drag-over');

    if (!currentDraggedTask) return;

    // 获取任务ID和新状态
    const taskId = currentDraggedTask.dataset.taskId;
    const newStatus = column.parentElement.dataset.status;

    // 更新任务状态
    try {
        const response = await fetch('../task/updateStatus', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: `taskId=${taskId}&status=${newStatus}`
        });

        const result = await response.json();

        if (result.success) {
            // 更新本地任务数据
            const task = allTasks.find(t => t.taskId == taskId);
            if (task) {
                task.status = newStatus;
            }

            // 重新渲染看板
            filterTasks();
        } else {
            alert('更新失败: ' + result.message);
            // 刷新看板以恢复原状
            loadAllTasks();
        }
    } catch (error) {
        console.error('更新任务状态失败:', error);
        alert('更新失败,请稍后重试');
        loadAllTasks();
    }

    currentDraggedTask = null;
}

/**
 * 显示创建任务模态框
 */
function showCreateTaskModal() {
    document.getElementById('createTaskModal').style.display = 'block';
}

/**
 * 关闭创建任务模态框
 */
function closeCreateTaskModal() {
    document.getElementById('createTaskModal').style.display = 'none';
    document.getElementById('createTaskForm').reset();
}

/**
 * 处理创建任务表单提交
 */
async function handleCreateTask(e) {
    e.preventDefault();

    const formData = new FormData(e.target);

    // 处理多选的负责人
    const assignees = Array.from(document.getElementById('assignees').selectedOptions)
        .map(option => option.value);

    // 移除原有的assignees字段
    formData.delete('assignees');

    // 添加每个负责人
    assignees.forEach(userId => {
        formData.append('assignees', userId);
    });

    const urlParams = new URLSearchParams(formData);

    try {
        const response = await fetch('../task/create', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            alert('任务创建成功!');
            closeCreateTaskModal();
            loadAllTasks();
        } else {
            alert('创建失败: ' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('创建失败,请稍后再试');
    }
}

/**
 * 显示任务详情
 */
async function showTaskDetail(taskId) {
    currentTaskId = taskId;

    try {
        const response = await fetch(`../task/detail?taskId=${taskId}`);
        const result = await response.json();

        if (result.success && result.data) {
            const task = result.data;

            document.getElementById('detailTitle').textContent = task.title;

            const statusText = task.status === 'pending' ? '待处理' :
                             task.status === 'in_progress' ? '进行中' : '已完成';
            const priorityText = task.priority === 'high' ? '高' :
                               task.priority === 'medium' ? '中' : '低';

            const assigneesText = task.assignees && task.assignees.length > 0
                ? task.assignees.map(a => a.nickname).join(', ')
                : '未分配';

            document.getElementById('taskDetailContent').innerHTML = `
                <div class="detail-section">
                    <label>描述:</label>
                    <p>${escapeHtml(task.description || '无描述')}</p>
                </div>
                <div class="detail-row">
                    <div class="detail-section">
                        <label>状态:</label>
                        <p>${statusText}</p>
                    </div>
                    <div class="detail-section">
                        <label>优先级:</label>
                        <p>${priorityText}</p>
                    </div>
                </div>
                <div class="detail-row">
                    <div class="detail-section">
                        <label>创建人:</label>
                        <p>${task.creatorName || '未知'}</p>
                    </div>
                    <div class="detail-section">
                        <label>负责人:</label>
                        <p>${assigneesText}</p>
                    </div>
                </div>
                <div class="detail-row">
                    <div class="detail-section">
                        <label>创建时间:</label>
                        <p>\${task.createdAt ? formatDate(task.createdAt) : '未知'}</p>
                    </div>
                    <div class="detail-section">
                        <label>截止日期:</label>
                        <p>\${task.deadline ? formatDate(task.deadline) : '无'}</p>
                    </div>
                </div>
            `;

            document.getElementById('taskDetailModal').style.display = 'block';
        }
    } catch (error) {
        console.error('加载任务详情失败:', error);
        alert('加载失败,请稍后重试');
    }
}

/**
 * 关闭任务详情模态框
 */
function closeTaskDetailModal() {
    document.getElementById('taskDetailModal').style.display = 'none';
    currentTaskId = null;
}

/**
 * 编辑任务
 */
function editTask() {
    if (currentTaskId) {
        window.location.href = `task-detail.jsp?id=${currentTaskId}`;
    }
}

/**
 * 格式化日期
 */
function formatDate(dateString) {
    const date = new Date(dateString);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}`;
}

/**
 * HTML转义
 */
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * 加载未读通知数
 */
async function loadNotificationCount() {
    try {
        const response = await fetch('../notification/count');
        const result = await response.json();

        if (result.success) {
            const count = result.data || 0;
            const badge = document.getElementById('notificationBadge');
            if (badge) {
                badge.textContent = count;
                badge.style.display = count > 0 ? 'inline-block' : 'none';
            }
        }
    } catch (error) {
        console.error('加载未读通知数失败:', error);
    }
}

// 点击模态框外部关闭
window.onclick = function(event) {
    const createModal = document.getElementById('createTaskModal');
    const detailModal = document.getElementById('taskDetailModal');

    if (event.target === createModal) {
        closeCreateTaskModal();
    }
    if (event.target === detailModal) {
        closeTaskDetailModal();
    }
}

// 移除拖拽视觉反馈(当拖拽离开时)
document.addEventListener('dragleave', function(event) {
    if (event.target.classList.contains('column-content')) {
        event.target.classList.remove('drag-over');
    }
});
