// 任务详情页面逻辑
let currentTaskId = null;

document.addEventListener('DOMContentLoaded', function() {
    // 从URL获取任务ID
    const urlParams = new URLSearchParams(window.location.search);
    currentTaskId = urlParams.get('id');

    if (!currentTaskId) {
        alert('任务ID缺失');
        goBack();
        return;
    }

    // 加载任务详情
    loadTask(currentTaskId);

    // 加载未读通知数
    loadNotificationCount();
    // 每30秒自动刷新未读通知数
    setInterval(loadNotificationCount, 30000);
});

/**
 * 加载任务详情 - 统一入口函数
 */
async function loadTask(taskId) {
    // 更新当前任务ID
    currentTaskId = taskId;
    try {
        const response = await fetch(`../task/detail?taskId=${currentTaskId}`);
        const result = await response.json();

        if (result.success && result.data) {
            renderTaskDetail(result.data);
            // detail接口已经返回了assignees,直接渲染
            if (result.data.assignees) {
                renderAssignees(result.data.assignees);
            }
            // 加载评论
            loadComments();
            // 加载附件
            loadAttachments();
        } else {
            alert('任务不存在或已被删除');
            goBack();
        }
    } catch (error) {
        console.error('加载任务详情失败:', error);
        alert('加载失败，请稍后再试');
    }
}

/**
 * 渲染任务详情
 */
function renderTaskDetail(task) {
    // 标题
    document.getElementById('taskTitle').textContent = task.title;

    // 状态
    document.getElementById('taskStatus').value = task.status;

    // 优先级
    const priorityText = {
        'high': '高',
        'medium': '中',
        'low': '低'
    }[task.priority] || task.priority;
    const priorityEl = document.getElementById('taskPriority');
    priorityEl.textContent = priorityText;
    priorityEl.className = `badge priority-${task.priority}`;

    // 其他信息
    document.getElementById('taskCreator').textContent = task.creatorName || '未知';
    document.getElementById('taskDeadline').textContent = task.deadline ? formatDateTime(task.deadline) : '无';
    document.getElementById('taskCreatedAt').textContent = formatDateTime(task.createdAt);
    document.getElementById('taskUpdatedAt').textContent = formatDateTime(task.updatedAt);

    // 描述
    document.getElementById('taskDescription').textContent = task.description || '无描述';
}


/**
 * 渲染负责人列表
 */
function renderAssignees(assignees) {
    const container = document.getElementById('assigneesList');

    let html = '<div class="assignees-header"><button class="btn btn-secondary btn-sm" onclick="manageAssignees()">管理负责人</button></div>';

    if (!assignees || assignees.length === 0) {
        html += '<p class="empty-message">暂无负责人</p>';
    } else {
        html += '<div class="assignees-grid">' + assignees.map(user => `
            <div class="assignee-item">
                <span class="assignee-avatar">👤</span>
                <span class="assignee-name">${escapeHtml(user.nickname || user.username)}</span>
                <span class="assignee-email">${escapeHtml(user.email)}</span>
            </div>
        `).join('') + '</div>';
    }

    container.innerHTML = html;

    // 添加负责人管理样式
    if (!document.getElementById('assignee-styles')) {
        const style = document.createElement('style');
        style.id = 'assignee-styles';
        style.textContent = `
            .assignees-header {
                margin-bottom: 15px;
            }
            .assignees-grid {
                display: grid;
                gap: 10px;
            }
            .btn-sm {
                font-size: 13px;
                padding: 6px 12px;
            }
            .user-select-item {
                display: flex;
                align-items: center;
                padding: 10px;
                border: 1px solid #ddd;
                border-radius: 4px;
                margin-bottom: 8px;
                cursor: pointer;
                transition: background 0.2s;
            }
            .user-select-item:hover {
                background: #f5f5f5;
            }
            .user-select-item input[type="checkbox"] {
                margin-right: 10px;
            }
            .user-info {
                flex: 1;
            }
            .user-info-name {
                font-weight: 500;
                margin-bottom: 2px;
            }
            .user-info-email {
                font-size: 12px;
                color: #666;
            }
        `;
        document.head.appendChild(style);
    }
}

/**
 * 管理任务负责人
 */
async function manageAssignees() {
    try {
        // 获取所有用户列表
        const usersResponse = await fetch('../user/list');
        const usersResult = await usersResponse.json();

        if (!usersResult.success || !usersResult.data) {
            alert('无法获取用户列表');
            return;
        }

        // 获取当前任务的负责人
        const taskResponse = await fetch(`../task/detail?taskId=${currentTaskId}`);
        const taskResult = await taskResponse.json();

        if (!taskResult.success || !taskResult.data) {
            alert('无法获取任务信息');
            return;
        }

        const allUsers = usersResult.data;
        const currentAssignees = taskResult.data.assignees || [];
        const currentAssigneeIds = currentAssignees.map(a => a.userId);

        // 创建管理对话框
        const dialog = document.createElement('div');
        dialog.className = 'modal-overlay';
        dialog.innerHTML = `
            <div class="modal-content">
                <div class="modal-header">
                    <h3>管理负责人</h3>
                    <button class="modal-close" onclick="this.closest('.modal-overlay').remove()">&times;</button>
                </div>
                <div class="modal-body">
                    <div id="userSelectList">
                        ${allUsers.map(user => `
                            <label class="user-select-item">
                                <input type="checkbox"
                                    value="${user.userId}"
                                    ${currentAssigneeIds.includes(user.userId) ? 'checked' : ''}>
                                <div class="user-info">
                                    <div class="user-info-name">${escapeHtml(user.nickname || user.username)}</div>
                                    <div class="user-info-email">${escapeHtml(user.email)}</div>
                                </div>
                            </label>
                        `).join('')}
                    </div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-secondary" onclick="this.closest('.modal-overlay').remove()">取消</button>
                    <button class="btn btn-primary" onclick="saveAssignees()">保存</button>
                </div>
            </div>
        `;

        document.body.appendChild(dialog);

    } catch (error) {
        console.error('加载用户列表失败:', error);
        alert('加载失败，请稍后再试');
    }
}

/**
 * 保存负责人设置
 */
async function saveAssignees() {
    const checkboxes = document.querySelectorAll('#userSelectList input[type="checkbox"]:checked');
    const selectedUserIds = Array.from(checkboxes).map(cb => cb.value);

    if (selectedUserIds.length === 0) {
        alert('请至少选择一个负责人');
        return;
    }

    try {
        // 依次分配任务给选中的用户
        let successCount = 0;
        for (const userId of selectedUserIds) {
            const urlParams = new URLSearchParams();
            urlParams.append('taskId', currentTaskId);
            urlParams.append('userId', userId);

            const response = await fetch('../task/assign', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: urlParams
            });

            const result = await response.json();
            if (result.success) {
                successCount++;
            }
        }

        if (successCount > 0) {
            alert('负责人设置成功');
            document.querySelector('.modal-overlay').remove();
            loadTask(currentTaskId);
        } else {
            alert('设置失败，请稍后再试');
        }
    } catch (error) {
        console.error('保存负责人失败:', error);
        alert('保存失败，请稍后再试');
    }
}

/**
 * 更新任务状态
 */
async function updateTaskStatus() {
    const newStatus = document.getElementById('taskStatus').value;

    const urlParams = new URLSearchParams();
    urlParams.append('taskId', currentTaskId);
    urlParams.append('status', newStatus);

    try {
        const response = await fetch('../task/updateStatus', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            alert('状态更新成功');
            loadTask(currentTaskId);
        } else {
            alert('更新失败: ' + result.message);
        }
    } catch (error) {
        console.error('更新状态失败:', error);
        alert('更新失败，请稍后再试');
    }
}

/**
 * 编辑任务
 */
async function editTask() {
    // 获取当前任务数据
    try {
        const response = await fetch(`../task/detail?taskId=${currentTaskId}`);
        const result = await response.json();

        if (!result.success || !result.data) {
            alert('无法获取任务信息');
            return;
        }

        const task = result.data;

        // 创建编辑对话框
        const dialog = document.createElement('div');
        dialog.className = 'modal-overlay';
        dialog.innerHTML = `
            <div class="modal-content">
                <div class="modal-header">
                    <h3>编辑任务</h3>
                    <button class="modal-close" onclick="this.closest('.modal-overlay').remove()">&times;</button>
                </div>
                <div class="modal-body">
                    <form id="editTaskForm">
                        <div class="form-group">
                            <label for="editTitle">任务标题 <span style="color: red;">*</span></label>
                            <input type="text" id="editTitle" class="form-control" value="${escapeHtml(task.title)}" required>
                        </div>

                        <div class="form-group">
                            <label for="editDescription">任务描述</label>
                            <textarea id="editDescription" class="form-control" rows="4">${escapeHtml(task.description || '')}</textarea>
                        </div>

                        <div class="form-row">
                            <div class="form-group">
                                <label for="editPriority">优先级</label>
                                <select id="editPriority" class="form-control">
                                    <option value="low" ${task.priority === 'low' ? 'selected' : ''}>低</option>
                                    <option value="medium" ${task.priority === 'medium' ? 'selected' : ''}>中</option>
                                    <option value="high" ${task.priority === 'high' ? 'selected' : ''}>高</option>
                                </select>
                            </div>

                            <div class="form-group">
                                <label for="editDeadline">截止日期</label>
                                <input type="datetime-local" id="editDeadline" class="form-control"
                                    value="${task.deadline ? formatDateTimeForInput(task.deadline) : ''}">
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="editTags">标签</label>
                            <div style="display: flex; gap: 10px; align-items: flex-start;">
                                <select id="editTags" name="tags" multiple class="form-control" style="flex: 1; min-height: 100px;">
                                    <!-- 标签选项将通过JavaScript动态加载 -->
                                </select>
                                <button type="button" class="btn btn-secondary btn-sm" onclick="tagManager.showCreateTagDialog()" style="white-space: nowrap;">
                                    <i class="fas fa-plus"></i> 新建
                                </button>
                            </div>
                            <small style="color: #666; display: block; margin-top: 5px;">按住Ctrl键可选择多个标签</small>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-secondary" onclick="this.closest('.modal-overlay').remove()">取消</button>
                    <button class="btn btn-primary" onclick="saveTaskEdit()">保存</button>
                </div>
            </div>
        `;

        document.body.appendChild(dialog);

        // 添加样式
        if (!document.getElementById('modal-styles')) {
            const style = document.createElement('style');
            style.id = 'modal-styles';
            style.textContent = `
                .modal-overlay {
                    position: fixed;
                    top: 0;
                    left: 0;
                    width: 100%;
                    height: 100%;
                    background: rgba(0, 0, 0, 0.5);
                    display: flex;
                    justify-content: center;
                    align-items: center;
                    z-index: 1000;
                }
                .modal-content {
                    background: white;
                    border-radius: 8px;
                    width: 90%;
                    max-width: 600px;
                    max-height: 90vh;
                    overflow-y: auto;
                    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
                }
                .modal-header {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    padding: 20px;
                    border-bottom: 1px solid #eee;
                }
                .modal-header h3 {
                    margin: 0;
                }
                .modal-close {
                    background: none;
                    border: none;
                    font-size: 24px;
                    cursor: pointer;
                    color: #999;
                }
                .modal-close:hover {
                    color: #333;
                }
                .modal-body {
                    padding: 20px;
                }
                .modal-footer {
                    padding: 20px;
                    border-top: 1px solid #eee;
                    display: flex;
                    justify-content: flex-end;
                    gap: 10px;
                }
                .form-group {
                    margin-bottom: 15px;
                }
                .form-group label {
                    display: block;
                    margin-bottom: 5px;
                    font-weight: 500;
                }
                .form-control {
                    width: 100%;
                    padding: 8px 12px;
                    border: 1px solid #ddd;
                    border-radius: 4px;
                    font-size: 14px;
                }
                .form-control:focus {
                    outline: none;
                    border-color: #3498db;
                }
                .form-row {
                    display: grid;
                    grid-template-columns: 1fr 1fr;
                    gap: 15px;
                }
            `;
            document.head.appendChild(style);
        }

        // 加载所有标签并设置任务的标签
        await loadTagsForEdit(currentTaskId);

    } catch (error) {
        console.error('编辑任务失败:', error);
        alert('加载任务信息失败，请稍后再试');
    }
}

/**
 * 加载标签并设置选中状态
 */
async function loadTagsForEdit(taskId) {
    try {
        // 获取所有标签
        const tagsResponse = await fetch('../tag/list');
        const tagsResult = await tagsResponse.json();

        // 获取任务当前的标签
        const taskTagsResponse = await fetch('../tag/task?id=' + taskId);
        const taskTagsResult = await taskTagsResponse.json();

        if (tagsResult.success && taskTagsResult.success) {
            const allTags = tagsResult.data || [];
            const taskTags = taskTagsResult.data || [];
            const taskTagIds = new Set(taskTags.map(tag => tag.tagId));

            const editTagsSelect = document.getElementById('editTags');
            if (editTagsSelect) {
                editTagsSelect.innerHTML = '';

                allTags.forEach(tag => {
                    const option = document.createElement('option');
                    option.value = tag.tagId;
                    option.textContent = tag.tagName;
                    option.style.backgroundColor = tag.color + '20';
                    option.style.borderLeft = '4px solid ' + tag.color;
                    option.style.paddingLeft = '8px';

                    // 如果任务已有此标签，设置为选中
                    if (taskTagIds.has(tag.tagId)) {
                        option.selected = true;
                    }

                    editTagsSelect.appendChild(option);
                });
            }
        }
    } catch (error) {
        console.error('加载标签失败:', error);
    }
}

/**
 * 保存任务编辑
 */
async function saveTaskEdit() {
    const title = document.getElementById('editTitle').value.trim();
    const description = document.getElementById('editDescription').value.trim();
    const priority = document.getElementById('editPriority').value;
    const deadline = document.getElementById('editDeadline').value;

    // 获取选中的标签
    const tagSelect = document.getElementById('editTags');
    const selectedTags = Array.from(tagSelect.selectedOptions).map(option => option.value);

    if (!title) {
        alert('任务标题不能为空');
        return;
    }

    const formData = new FormData();
    formData.append('taskId', currentTaskId);
    formData.append('title', title);
    formData.append('description', description);
    formData.append('priority', priority);
    if (deadline) {
        formData.append('deadline', deadline.replace('T', ' '));
    }

    // 添加标签
    selectedTags.forEach(tagId => {
        formData.append('tags', tagId);
    });

    try {
        const response = await fetch('../task/update', {
            method: 'POST',
            body: formData
        });

        const result = await response.json();

        if (result.success) {
            alert('任务更新成功');
            document.querySelector('.modal-overlay').remove();
            loadTask(currentTaskId);
        } else {
            alert('更新失败: ' + result.message);
        }
    } catch (error) {
        console.error('保存任务失败:', error);
        alert('保存失败，请稍后再试');
    }
}

/**
 * 工具函数: 格式化日期时间为input控件所需格式
 */
function formatDateTimeForInput(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day}T${hours}:${minutes}`;
}

/**
 * 删除任务
 */
async function deleteTask() {
    if (!confirm('确定要删除这个任务吗？\n\n警告：此操作将永久删除任务及其相关的所有数据（评论、附件、通知等），无法恢复！')) {
        return;
    }

    const urlParams = new URLSearchParams();
    urlParams.append('taskId', currentTaskId);

    try {
        const response = await fetch('../task/delete', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            alert('任务已删除');
            window.location.href = '../index.jsp';
        } else {
            alert('删除失败: ' + result.message);
        }
    } catch (error) {
        console.error('删除任务失败:', error);
        alert('删除失败，请稍后再试');
    }
}

/**
 * 返回上一页
 */
function goBack() {
    window.history.back();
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
 * 加载评论列表
 */
async function loadComments() {
    try {
        const response = await fetch(`../comment/list?taskId=${currentTaskId}`);
        const result = await response.json();

        if (result.success && result.data) {
            renderComments(result.data);
            document.getElementById('commentCount').textContent = result.data.length;
        }
    } catch (error) {
        console.error('加载评论失败:', error);
    }
}

/**
 * 渲染评论列表
 */
function renderComments(comments) {
    const container = document.getElementById('commentsList');

    if (!comments || comments.length === 0) {
        container.innerHTML = '<p class="empty-message">暂无评论</p>';
        return;
    }

    container.innerHTML = comments.map(comment => {
        const initials = comment.userNickname ? comment.userNickname.charAt(0).toUpperCase() : '?';
        const timeAgo = getTimeAgo(comment.createdAt);

        return `
            <div class="comment-item" data-comment-id="${comment.commentId}">
                <div class="comment-avatar">${initials}</div>
                <div class="comment-content">
                    <div class="comment-header">
                        <div>
                            <span class="comment-author">${escapeHtml(comment.userNickname || comment.username)}</span>
                            <span class="comment-time">${timeAgo}</span>
                        </div>
                        <span class="comment-delete" onclick="deleteComment(${comment.commentId})" title="删除评论">删除</span>
                    </div>
                    <div class="comment-text">${escapeHtml(comment.content)}</div>
                </div>
            </div>
        `;
    }).join('');
}

/**
 * 提交评论
 */
async function submitComment() {
    const textarea = document.getElementById('commentInput');
    const content = textarea.value.trim();

    if (!content) {
        alert('请输入评论内容');
        return;
    }

    const urlParams = new URLSearchParams();
    urlParams.append('taskId', currentTaskId);
    urlParams.append('content', content);

    try {
        const response = await fetch('../comment/add', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            textarea.value = '';
            loadComments();
        } else {
            alert('评论失败: ' + result.message);
        }
    } catch (error) {
        console.error('提交评论失败:', error);
        alert('评论失败,请稍后再试');
    }
}

/**
 * 删除评论
 */
async function deleteComment(commentId) {
    if (!confirm('确定要删除这条评论吗?')) {
        return;
    }

    const urlParams = new URLSearchParams();
    urlParams.append('commentId', commentId);

    try {
        const response = await fetch('../comment/delete', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            loadComments();
        } else {
            alert('删除失败: ' + result.message);
        }
    } catch (error) {
        console.error('删除评论失败:', error);
        alert('删除失败,请稍后再试');
    }
}

/**
 * 工具函数: 相对时间显示
 */
function getTimeAgo(dateString) {
    const now = new Date();
    const past = new Date(dateString);
    const diffMs = now - past;
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return '刚刚';
    if (diffMins < 60) return `${diffMins}分钟前`;
    if (diffHours < 24) return `${diffHours}小时前`;
    if (diffDays < 7) return `${diffDays}天前`;
    return formatDateTime(dateString);
}

/**
 * 加载附件列表
 */
async function loadAttachments() {
    try {
        const response = await fetch(`../attachment/list?taskId=${currentTaskId}`);
        const result = await response.json();

        if (result.success && result.data) {
            renderAttachments(result.data);
            document.getElementById('attachmentCount').textContent = result.data.length;
        }
    } catch (error) {
        console.error('加载附件失败:', error);
    }
}

/**
 * 渲染附件列表
 */
function renderAttachments(attachments) {
    const container = document.getElementById('attachmentsList');

    if (!attachments || attachments.length === 0) {
        container.innerHTML = '<p class="empty-message">暂无附件</p>';
        return;
    }

    container.innerHTML = attachments.map(attachment => {
        const icon = getFileIcon(attachment.fileName);
        const size = formatFileSize(attachment.fileSize);
        const timeAgo = getTimeAgo(attachment.createdAt);

        return `
            <div class="attachment-item" data-attachment-id="${attachment.attachmentId}">
                <div class="attachment-info">
                    <div class="attachment-icon">${icon}</div>
                    <div class="attachment-details">
                        <div class="attachment-name">${escapeHtml(attachment.fileName)}</div>
                        <div class="attachment-meta">
                            ${size} · ${escapeHtml(attachment.uploaderName || '未知用户')} · ${timeAgo}
                        </div>
                    </div>
                </div>
                <div class="attachment-actions">
                    <button class="attachment-btn attachment-download" onclick="downloadAttachment(${attachment.attachmentId}, '${escapeHtml(attachment.fileName).replace(/'/g, "\\'")}')">
                        下载
                    </button>
                    <button class="attachment-btn attachment-delete-btn" onclick="deleteAttachment(${attachment.attachmentId})">
                        删除
                    </button>
                </div>
            </div>
        `;
    }).join('');
}

/**
 * 处理文件选择
 */
async function handleFileSelect(event) {
    const file = event.target.files[0];
    if (!file) return;

    const MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    if (file.size > MAX_FILE_SIZE) {
        alert('文件大小不能超过10MB');
        event.target.value = '';
        return;
    }

    const statusEl = document.getElementById('uploadStatus');
    statusEl.textContent = '上传中...';

    const formData = new FormData();
    formData.append('file', file);
    formData.append('taskId', currentTaskId);

    try {
        const response = await fetch('../attachment/upload', {
            method: 'POST',
            body: formData
        });

        const result = await response.json();

        if (result.success) {
            statusEl.textContent = '上传成功!';
            setTimeout(() => {
                statusEl.textContent = '';
            }, 3000);
            event.target.value = '';
            loadAttachments();
        } else {
            statusEl.textContent = '';
            alert('上传失败: ' + result.message);
        }
    } catch (error) {
        console.error('上传附件失败:', error);
        statusEl.textContent = '';
        alert('上传失败,请稍后再试');
    }
}

/**
 * 下载附件
 */
function downloadAttachment(attachmentId, fileName) {
    const url = `../attachment/download?attachmentId=${attachmentId}`;
    const link = document.createElement('a');
    link.href = url;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}

/**
 * 删除附件
 */
async function deleteAttachment(attachmentId) {
    if (!confirm('确定要删除这个附件吗?')) {
        return;
    }

    const urlParams = new URLSearchParams();
    urlParams.append('attachmentId', attachmentId);

    try {
        const response = await fetch('../attachment/delete', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            loadAttachments();
        } else {
            alert('删除失败: ' + result.message);
        }
    } catch (error) {
        console.error('删除附件失败:', error);
        alert('删除失败,请稍后再试');
    }
}

/**
 * 工具函数: 获取文件图标
 */
function getFileIcon(fileName) {
    const ext = fileName.split('.').pop().toLowerCase();
    const iconMap = {
        'pdf': '📄',
        'doc': '📝',
        'docx': '📝',
        'xls': '📊',
        'xlsx': '📊',
        'ppt': '📊',
        'pptx': '📊',
        'txt': '📄',
        'jpg': '🖼️',
        'jpeg': '🖼️',
        'png': '🖼️',
        'gif': '🖼️',
        'bmp': '🖼️',
        'zip': '📦',
        'rar': '📦',
        '7z': '📦',
        'mp4': '🎬',
        'avi': '🎬',
        'mov': '🎬',
        'mp3': '🎵',
        'wav': '🎵'
    };
    return iconMap[ext] || '📎';
}

/**
 * 工具函数: 格式化文件大小
 */
function formatFileSize(bytes) {
    if (bytes === 0) return '0 B';
    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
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

