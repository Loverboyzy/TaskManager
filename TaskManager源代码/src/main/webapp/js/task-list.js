// 任务列表页面脚本
let allTasks = [];
let filteredTasks = [];

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    loadTasks();
    loadNotificationCount();
    // 每30秒自动刷新未读通知数
    setInterval(loadNotificationCount, 30000);
});

// 加载任务列表
async function loadTasks() {
    try {
        const showDeleted = document.getElementById('showDeleted')?.value || 'false';
        const response = await fetch(`../task/list?showDeleted=${showDeleted}`);
        const result = await response.json();

        if (result.success && result.data) {
            allTasks = result.data;
            applyFilters();
        } else {
            showEmptyState('加载失败');
        }
    } catch (error) {
        console.error('加载任务列表失败:', error);
        showEmptyState('加载失败,请稍后再试');
    }
}

/**
 * 应用筛选条件
 */
function applyFilters() {
    const statusFilter = document.getElementById('statusFilter').value;
    const priorityFilter = document.getElementById('priorityFilter').value;
    const tagFilter = document.getElementById('filterTag').value;
    const searchQuery = document.getElementById('searchInput').value.trim().toLowerCase();

    filteredTasks = allTasks.filter(task => {
        // 状态筛选
        if (statusFilter && task.status !== statusFilter) {
            return false;
        }

        // 优先级筛选
        if (priorityFilter && task.priority !== priorityFilter) {
            return false;
        }

        // 标签筛选
        if (tagFilter && (!task.tags || !task.tags.some(tag => tag.tagId == tagFilter))) {
            return false;
        }

        // 搜索筛选
        if (searchQuery) {
            const titleMatch = task.title && task.title.toLowerCase().includes(searchQuery);
            const descMatch = task.description && task.description.toLowerCase().includes(searchQuery);
            if (!titleMatch && !descMatch) {
                return false;
            }
        }

        return true;
    });

    renderTasks();
}

/**
 * 搜索处理(防抖)
 */
let searchTimeout;
function handleSearch() {
    clearTimeout(searchTimeout);
    searchTimeout = setTimeout(() => {
        applyFilters();
    }, 300);
}

/**
 * 渲染任务列表
 */
function renderTasks() {
    const tbody = document.getElementById('tasksTableBody');
    const showDeleted = document.getElementById('showDeleted')?.value === 'true';

    if (!filteredTasks || filteredTasks.length === 0) {
        showEmptyState('暂无任务');
        return;
    }

    tbody.innerHTML = filteredTasks.map(task => {
        // 检查任务是否已删除
        const isDeleted = task.deletedAt !== null;
        
        // 渲染任务标题，只有当任务被删除时才显示删除线
        const taskTitle = isDeleted ? `<del>${escapeHtml(task.title)}</del>` : escapeHtml(task.title);
        
        // 渲染截止日期，即将逾期的任务显示为红色
        const urgentClass = isUrgent(task.deadline) ? 'deadline-urgent' : 'deadline-cell';
        const deadlineDisplay = task.deadline ? formatDateTime(task.deadline) : '无';
        
        // 渲染创建时间
        const createdAtDisplay = formatDateTime(task.createdAt);
        
        // 渲染恢复按钮，只有在显示已删除任务时才显示
        const restoreButton = showDeleted ? `
            <td>
                <button class="btn btn-sm btn-success" onclick="restoreTask(${task.taskId})" title="恢复任务">
                    恢复
                </button>
            </td>
        ` : '';
        
        return `
        <tr class="${isDeleted ? 'deleted-task' : ''}">
            <td data-label="选择">
                <input type="checkbox" class="task-checkbox" data-task-id="${task.taskId}" onchange="updateBatchActionButton()">
            </td>
            <td class="task-title-cell" data-label="标题" onclick="viewTask(${task.taskId})">${taskTitle}</td>
            <td data-label="标签" onclick="viewTask(${task.taskId})">${renderTaskTags(task.tags || [])}</td>
            <td data-label="状态" onclick="viewTask(${task.taskId})"><span class="task-status-badge status-${task.status}">
                \${getStatusText(task.status)}
            </span></td>
            <td data-label="优先级" onclick="viewTask(${task.taskId})"><span class="task-priority-badge priority-${task.priority}">
                \${getPriorityText(task.priority)}
            </span></td>
            <td data-label="创建人" onclick="viewTask(${task.taskId})"><span>${task.creatorName || '未知'}</span></td>
            <td data-label="截止日期" onclick="viewTask(${task.taskId})" class="${urgentClass}">
                ${deadlineDisplay}
            </td>
            <td data-label="创建时间" onclick="viewTask(${task.taskId})" class="deadline-cell">${createdAtDisplay}</td>
            ${restoreButton}
        </tr>
    `}).join('');
    
    // 更新批量操作按钮状态
    updateBatchActionButton();
    
    // 更新批量操作选择事件监听器
    updateBatchActionListener();
}

/**
 * 显示空状态
 */
function showEmptyState(message) {
    const tbody = document.getElementById('tasksTableBody');
    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="empty-state">
                <div class="empty-state-icon">📭</div>
                <div class="empty-state-text">${message}</div>
            </td>
        </tr>
    `;
}

/**
 * 全选/取消全选任务
 */
function selectAllTasks(checked) {
    const checkboxes = document.querySelectorAll('.task-checkbox');
    checkboxes.forEach(checkbox => {
        checkbox.checked = checked;
    });
    updateBatchActionButton();
}

/**
 * 获取选中的任务ID列表
 */
function getSelectedTaskIds() {
    const selectedIds = [];
    const checkboxes = document.querySelectorAll('.task-checkbox:checked');
    checkboxes.forEach(checkbox => {
        selectedIds.push(checkbox.getAttribute('data-task-id'));
    });
    return selectedIds;
}

/**
 * 更新批量操作按钮状态
 */
function updateBatchActionButton() {
    const selectedIds = getSelectedTaskIds();
    const batchActionBtn = document.getElementById('batchActionBtn');
    batchActionBtn.disabled = selectedIds.length === 0;
}

/**
 * 更新批量操作监听器
 */
function updateBatchActionListener() {
    const batchActionSelect = document.getElementById('batchAction');
    const batchStatusSelect = document.getElementById('batchStatus');
    
    batchActionSelect.onchange = function() {
        if (this.value === 'update-status') {
            batchStatusSelect.style.display = 'block';
        } else {
            batchStatusSelect.style.display = 'none';
        }
    };
}

/**
 * 执行批量操作
 */
async function performBatchAction() {
    const selectedIds = getSelectedTaskIds();
    if (selectedIds.length === 0) {
        alert('请先选择要操作的任务');
        return;
    }
    
    const batchAction = document.getElementById('batchAction').value;
    if (!batchAction) {
        alert('请选择要执行的批量操作');
        return;
    }
    
    let confirmMessage = '';
    let actionUrl = '';
    let requestData = {};
    
    switch (batchAction) {
        case 'update-status':
            const status = document.getElementById('batchStatus').value;
            if (!status) {
                alert('请选择要修改的状态');
                return;
            }
            confirmMessage = `确定要将选中的${selectedIds.length}个任务的状态修改为"${getStatusText(status)}"吗？`;
            actionUrl = '../task/batchUpdate';
            requestData = {
                taskIds: selectedIds.join(','),
                status: status
            };
            break;
            
        case 'delete':
            confirmMessage = `确定要删除选中的${selectedIds.length}个任务吗？`;
            actionUrl = '../task/batchDelete';
            requestData = {
                taskIds: selectedIds.join(',')
            };
            break;
            
        case 'restore':
            confirmMessage = `确定要恢复选中的${selectedIds.length}个任务吗？`;
            actionUrl = '../task/batchRestore';
            requestData = {
                taskIds: selectedIds.join(',')
            };
            break;
            
        default:
            alert('无效的批量操作');
            return;
    }
    
    if (!confirm(confirmMessage)) {
        return;
    }
    
    try {
        const response = await fetch(actionUrl, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: new URLSearchParams(requestData)
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert(result.message || '批量操作成功');
            // 重新加载任务列表
            loadTasks();
        } else {
            alert(result.message || '批量操作失败');
        }
    } catch (error) {
        console.error('批量操作失败:', error);
        alert('批量操作失败，请稍后再试');
    }
}

/**
 * 恢复单个任务
 */
async function restoreTask(taskId) {
    if (!confirm('确定要恢复该任务吗？')) {
        return;
    }
    
    try {
        const response = await fetch('../task/restore', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: new URLSearchParams({
                taskId: taskId
            })
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert(result.message || '任务恢复成功');
            // 重新加载任务列表
            loadTasks();
        } else {
            alert(result.message || '任务恢复失败');
        }
    } catch (error) {
        console.error('恢复任务失败:', error);
        alert('恢复任务失败，请稍后再试');
    }
}

/**
 * 重置筛选条件
 */
function resetFilters() {
    document.getElementById('statusFilter').value = '';
    document.getElementById('priorityFilter').value = '';
    document.getElementById('searchInput').value = '';
    applyFilters();
}

/**
 * 查看任务详情
 */
function viewTask(taskId) {
    window.location.href = `task-detail.jsp?id=${taskId}`;
}

/**
 * 工具函数: 获取状态文本
 */
function getStatusText(status) {
    const statusMap = {
        'pending': '待办',
        'in_progress': '进行中',
        'completed': '已完成'
    };
    return statusMap[status] || status;
}

/**
 * 工具函数: 获取优先级文本
 */
function getPriorityText(priority) {
    const priorityMap = {
        'high': '高',
        'medium': '中',
        'low': '低'
    };
    return priorityMap[priority] || priority;
}

/**
 * 工具函数: 判断是否即将逾期
 */
function isUrgent(deadlineStr) {
    if (!deadlineStr) return false;

    const deadline = new Date(deadlineStr);
    const now = new Date();
    const threeDays = 3 * 24 * 60 * 60 * 1000;

    return deadline.getTime() - now.getTime() <= threeDays && deadline.getTime() > now.getTime();
}

/**
 * 工具函数: HTML转义
 */
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * 工具函数: 格式化日期时间
 */
function formatDateTime(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}`;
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

/**
 * 导出任务数据为Excel
 */
function exportToExcel() {
    // 获取当前筛选条件
    const status = document.getElementById('statusFilter').value;
    const priority = document.getElementById('priorityFilter').value;
    const tag = document.getElementById('filterTag').value;

    // 构建导出URL
    let url = '../export/excel?';
    const params = [];

    if (status) {
        params.push(`status=${encodeURIComponent(status)}`);
    }
    if (priority) {
        params.push(`priority=${encodeURIComponent(priority)}`);
    }
    if (tag) {
        params.push(`tag=${encodeURIComponent(tag)}`);
    }

    url += params.join('&');

    // 打开新窗口下载
    window.open(url, '_blank');
}

/**
 * 渲染任务标签
 */
function renderTaskTags(tags) {
    if (!tags || tags.length === 0) {
        return '<span style="color: var(--text-secondary);">无标签</span>';
    }

    return tags.map(tag => `
        <span class="task-tag" style="
            background-color: ${tag.color}20;
            color: ${tag.color};
            border: 1px solid ${tag.color};
            padding: 2px 6px;
            border-radius: 3px;
            font-size: 11px;
            margin-right: 3px;
            display: inline-block;
            cursor: pointer;
            title="${tag.name}";
        " onclick="event.stopPropagation(); filterByTag(${tag.tagId})">${tag.name}</span>
    `).join('');
}

/**
 * 按标签筛选
 */
function filterByTag(tagId) {
    document.getElementById('filterTag').value = tagId;
    applyFilters();
}

/**
 * 初始化标签管理器
 */
document.addEventListener('DOMContentLoaded', function() {
    // 延迟初始化标签管理器，确保TagManager类已经加载
    setTimeout(() => {
        if (typeof tagManager !== 'undefined') {
            tagManager.loadAllTags();
        }
    }, 100);
});