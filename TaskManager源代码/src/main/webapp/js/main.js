// 主页面脚本
let tasks = [];

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    loadDashboardData();
    loadTodoTasks();
    loadUrgentTasks();
    loadNotificationCount();
    // 每30秒自动刷新未读通知数
    setInterval(loadNotificationCount, 30000);
});

// 加载工作台数据
async function loadDashboardData() {
    try {
        const response = await fetch('task/statistics');
        const result = await response.json();

        if (result.success && result.data) {
            const stats = result.data;
            document.getElementById('pendingCount').textContent = stats.pending || 0;
            document.getElementById('inProgressCount').textContent = stats.in_progress || 0;
            document.getElementById('completedCount').textContent = stats.completed || 0;
            document.getElementById('urgentCount').textContent = stats.urgent || 0;
        }
    } catch (error) {
        console.error('加载统计数据失败:', error);
    }
}

// 加载待办任务
async function loadTodoTasks() {
    try {
        const response = await fetch('task/my?status=pending');
        const result = await response.json();

        if (result.success && result.data) {
            renderTaskList('todoList', result.data);
        }
    } catch (error) {
        console.error('加载待办任务失败:', error);
    }
}

// 加载即将逾期任务
async function loadUrgentTasks() {
    try {
        const response = await fetch('task/urgent');
        const result = await response.json();

        if (result.success && result.data) {
            renderTaskList('urgentList', result.data);
        }
    } catch (error) {
        console.error('加载逾期任务失败:', error);
    }
}

// 渲染任务列表
function renderTaskList(containerId, tasks) {
    const container = document.getElementById(containerId);

    if (!tasks || tasks.length === 0) {
        container.innerHTML = '<p style="text-align:center;color:#999;">暂无任务</p>';
        return;
    }

    container.innerHTML = tasks.map(task => `
        <div class="task-item" onclick="viewTask(${task.taskId})">
            <div class="task-header">
                <h4 class="task-title">${task.title}</h4>
                <span class="task-priority priority-${task.priority}">
                    ${task.priority === 'high' ? '高' : task.priority === 'medium' ? '中' : '低'}
                </span>
            </div>
            <p class="task-description">${task.description || '无描述'}</p>
            <div class="task-meta">
                <span>📅 \${task.deadline ? formatDate(task.deadline) : '无截止日期'}</span>
                <span>👤 ${task.creatorName || '未知'}</span>
            </div>
        </div>
    `).join('');
}

// 显示创建任务模态框
async function showCreateTaskModal() {
    console.log('[创建任务] 打开模态框');
    document.getElementById('createTaskModal').style.display = 'block';

    // 加载标签到选择器
    await loadTagsToSelector();

    // 恢复草稿
    restoreTaskDraft();
    // 开始定时保存草稿
    startAutoSave();
}

// 加载标签到选择器
async function loadTagsToSelector() {
    console.log('[标签加载] 开始加载标签');
    try {
        const response = await fetch('tag/list');
        const result = await response.json();

        console.log('[标签加载] API响应:', result);

        if (result.success && result.data) {
            const tagSelect = document.getElementById('taskTags');
            if (!tagSelect) {
                console.error('[标签加载] 找不到taskTags选择器');
                return;
            }

            // 清空现有选项
            tagSelect.innerHTML = '';

            // 添加标签选项
            result.data.forEach(tag => {
                const option = document.createElement('option');
                option.value = tag.tagId;
                option.textContent = tag.tagName;
                option.style.backgroundColor = tag.color + '20';
                option.style.borderLeft = '4px solid ' + tag.color;
                option.style.paddingLeft = '8px';
                option.style.marginBottom = '2px';
                tagSelect.appendChild(option);
            });

            console.log('[标签加载] 成功加载 ' + result.data.length + ' 个标签');
        } else {
            console.warn('[标签加载] 没有可用的标签');
        }
    } catch (error) {
        console.error('[标签加载] 加载失败:', error);
    }
}

// 关闭创建任务模态框
function closeCreateTaskModal() {
    // 保存草稿
    saveTaskDraft();
    document.getElementById('createTaskModal').style.display = 'none';
    // 停止定时保存
    stopAutoSave();
}

// 保存任务草稿到localStorage
function saveTaskDraft() {
    const form = document.getElementById('createTaskForm');
    const formData = {
        title: form.taskTitle.value,
        description: form.taskDescription.value,
        priority: form.taskPriority.value,
        startDate: form.taskStartDate.value,
        deadline: form.taskDeadline.value
    };

    // 只保存有内容的草稿
    if (formData.title || formData.description) {
        localStorage.setItem('taskDraft', JSON.stringify(formData));
        console.log('草稿已保存');
    }
}

// 从localStorage恢复任务草稿
function restoreTaskDraft() {
    const draft = localStorage.getItem('taskDraft');
    if (draft) {
        const formData = JSON.parse(draft);
        const form = document.getElementById('createTaskForm');

        form.taskTitle.value = formData.title || '';
        form.taskDescription.value = formData.description || '';
        form.taskPriority.value = formData.priority || 'medium';
        form.taskStartDate.value = formData.startDate || '';
        form.taskDeadline.value = formData.deadline || '';

        console.log('草稿已恢复');
    }
}

// 清除任务草稿
function clearTaskDraft() {
    localStorage.removeItem('taskDraft');
    console.log('草稿已清除');
}

// 定时保存草稿的定时器
let autoSaveTimer;

// 开始定时保存草稿（每3秒）
function startAutoSave() {
    if (autoSaveTimer) {
        clearInterval(autoSaveTimer);
    }
    autoSaveTimer = setInterval(saveTaskDraft, 3000);
}

// 停止定时保存草稿
function stopAutoSave() {
    if (autoSaveTimer) {
        clearInterval(autoSaveTimer);
        autoSaveTimer = null;
    }
}

// 创建任务表单提交
document.getElementById('createTaskForm').addEventListener('submit', async function(e) {
    e.preventDefault();
    console.log('\n========== [前端] 开始创建任务 ==========');

    const formData = new FormData(this);

    // 获取选中的标签
    const tagSelect = document.getElementById('taskTags');
    console.log('[前端] 标签选择器元素:', tagSelect);

    if (tagSelect) {
        const selectedOptions = tagSelect.selectedOptions;
        console.log('[前端] 选中的选项数量:', selectedOptions.length);

        const selectedTags = Array.from(selectedOptions).map(opt => {
            console.log('[前端] 选中的标签 - ID:', opt.value, '名称:', opt.textContent);
            return opt.value;
        });

        console.log('[前端] 选中的标签ID数组:', selectedTags);

        // 移除FormData中可能存在的旧的tags参数
        formData.delete('tags');

        // 将标签添加到formData（参数名使用 'tags' 与后端一致）
        if (selectedTags.length > 0) {
            selectedTags.forEach(tagId => {
                formData.append('tags', tagId);
                console.log('[前端] 添加标签到FormData - tagId:', tagId);
            });
        } else {
            console.warn('[前端] 警告：没有选择任何标签！');
        }
    } else {
        console.error('[前端] 错误：找不到标签选择器！');
    }

    // 打印FormData内容（调试用）
    console.log('[前端] FormData内容:');
    for (let pair of formData.entries()) {
        console.log('  ', pair[0] + ':', pair[1]);
    }

    try {
        console.log('[前端] 发送请求到 task/create...');
        const response = await fetch('task/create', {
            method: 'POST',
            body: formData
        });

        console.log('[前端] 收到响应，状态:', response.status);
        const result = await response.json();
        console.log('[前端] 响应内容:', result);

        if (result.success) {
            alert('任务创建成功！');
            console.log('[前端] 任务创建成功，任务ID:', result.data);
            closeCreateTaskModal();
            clearTaskDraft(); // 任务创建成功后清除草稿
            loadDashboardData();
            loadTodoTasks();
        } else {
            alert('创建失败：' + result.message);
            console.error('[前端] 创建失败:', result.message);
        }
    } catch (error) {
        console.error('[前端] Error:', error);
        alert('创建失败，请稍后再试');
    }

    console.log('========== [前端] 创建任务结束 ==========\n');
});

// 查看任务详情
function viewTask(taskId) {
    window.location.href = `views/task-detail.jsp?id=${taskId}`;
}

// 格式化日期
function formatDate(dateString) {
    const date = new Date(dateString);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}`;
}

// 点击模态框外部关闭
window.onclick = function(event) {
    const modal = document.getElementById('createTaskModal');
    if (event.target === modal) {
        closeCreateTaskModal();
    }
}

// 加载未读通知数
async function loadNotificationCount() {
    try {
        const response = await fetch('notification/count');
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



