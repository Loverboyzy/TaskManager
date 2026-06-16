// 任务模板管理脚本
let templates = [];
let users = [];
let currentTemplateId = null;

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    loadTemplates();
    loadUsers();
    loadNotificationCount();
    setInterval(loadNotificationCount, 30000);

    // 绑定表单提交事件
    document.getElementById('createTemplateForm').addEventListener('submit', handleCreateTemplate);
    document.getElementById('useTemplateForm').addEventListener('submit', handleUseTemplate);
    document.getElementById('editTemplateForm').addEventListener('submit', handleEditTemplate);
});

/**
 * 加载所有模板
 */
async function loadTemplates() {
    try {
        const response = await fetch('../template/list');
        const result = await response.json();

        if (result.success && result.data) {
            templates = result.data;
            renderTemplates();
        }
    } catch (error) {
        console.error('加载模板失败:', error);
        alert('加载模板失败,请刷新重试');
    }
}

/**
 * 加载用户列表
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
    const select = document.getElementById('useAssignees');
    select.innerHTML = users.map(user =>
        `<option value="${user.userId}">${user.nickname}</option>`
    ).join('');
}

/**
 * 渲染模板列表
 */
function renderTemplates() {
    const grid = document.getElementById('templateGrid');

    if (templates.length === 0) {
        grid.innerHTML = `
            <div class="empty-state">
                <p>暂无任务模板</p>
                <p class="empty-hint">点击"新建模板"创建您的第一个任务模板</p>
            </div>
        `;
        return;
    }

    grid.innerHTML = templates.map(template => createTemplateCard(template)).join('');
}

/**
 * 创建模板卡片HTML
 */
function createTemplateCard(template) {
    const priorityClass = `priority-${template.priority}`;
    const priorityText = template.priority === 'high' ? '高' : template.priority === 'medium' ? '中' : '低';
    const estimatedText = template.estimatedDays ? `${template.estimatedDays} 天` : '未设置';

    return `
        <div class="template-card">
            <div class="template-card-header">
                <h3 class="template-card-title">${escapeHtml(template.templateName)}</h3>
                <span class="template-priority ${priorityClass}">${priorityText}</span>
            </div>
            <div class="template-card-body">
                <div class="template-field">
                    <label>任务标题：</label>
                    <p>${escapeHtml(template.title)}</p>
                </div>
                <div class="template-field">
                    <label>任务描述：</label>
                    <p class="template-description">${escapeHtml(template.description || '无描述')}</p>
                </div>
                <div class="template-meta">
                    <span>⏱️ 预计 ${estimatedText}</span>
                    <span>👤 ${template.creatorName || '未知'}</span>
                </div>
            </div>
            <div class="template-card-footer">
                <button class="btn btn-sm btn-primary" onclick="showUseTemplateModal(${template.templateId})">
                    ✨ 使用模板
                </button>
                <button class="btn btn-sm btn-secondary" onclick="showEditTemplateModal(${template.templateId})">
                    ✏️ 编辑
                </button>
                <button class="btn btn-sm btn-danger" onclick="deleteTemplate(${template.templateId})">
                    🗑️ 删除
                </button>
            </div>
        </div>
    `;
}

/**
 * 显示创建模板模态框
 */
function showCreateTemplateModal() {
    document.getElementById('createTemplateModal').style.display = 'block';
}

/**
 * 关闭创建模板模态框
 */
function closeCreateTemplateModal() {
    document.getElementById('createTemplateModal').style.display = 'none';
    document.getElementById('createTemplateForm').reset();
}

/**
 * 处理创建模板表单提交
 */
async function handleCreateTemplate(e) {
    e.preventDefault();

    const formData = new FormData(e.target);
    const urlParams = new URLSearchParams(formData);

    try {
        const response = await fetch('../template/create', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            alert('模板创建成功!');
            closeCreateTemplateModal();
            loadTemplates();
        } else {
            alert('创建失败: ' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('创建失败,请稍后再试');
    }
}

/**
 * 显示使用模板模态框
 */
async function showUseTemplateModal(templateId) {
    const template = templates.find(t => t.templateId === templateId);
    if (!template) return;

    currentTemplateId = templateId;
    document.getElementById('useTemplateId').value = templateId;

    // 渲染模板预览
    const priorityText = template.priority === 'high' ? '高' : template.priority === 'medium' ? '中' : '低';
    const estimatedText = template.estimatedDays ? `${template.estimatedDays} 天` : '未设置';

    document.getElementById('templatePreview').innerHTML = `
        <div class="preview-item">
            <label>模板名称：</label>
            <span>${escapeHtml(template.templateName)}</span>
        </div>
        <div class="preview-item">
            <label>任务标题：</label>
            <span>${escapeHtml(template.title)}</span>
        </div>
        <div class="preview-item">
            <label>任务描述：</label>
            <p>${escapeHtml(template.description || '无描述')}</p>
        </div>
        <div class="preview-row">
            <div class="preview-item">
                <label>优先级：</label>
                <span>${priorityText}</span>
            </div>
            <div class="preview-item">
                <label>预计完成：</label>
                <span>${estimatedText}</span>
            </div>
        </div>
    `;

    document.getElementById('useTemplateModal').style.display = 'block';
}

/**
 * 关闭使用模板模态框
 */
function closeUseTemplateModal() {
    document.getElementById('useTemplateModal').style.display = 'none';
    document.getElementById('useTemplateForm').reset();
    currentTemplateId = null;
}

/**
 * 处理使用模板表单提交
 */
async function handleUseTemplate(e) {
    e.preventDefault();

    const templateId = document.getElementById('useTemplateId').value;
    const assignees = Array.from(document.getElementById('useAssignees').selectedOptions)
        .map(option => option.value);

    const params = new URLSearchParams();
    params.append('templateId', templateId);
    if (assignees.length > 0) {
        params.append('assignees', assignees.join(','));
    }

    try {
        const response = await fetch('../template/use', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: params
        });

        const result = await response.json();

        if (result.success) {
            alert('任务创建成功!');
            closeUseTemplateModal();
            // 跳转到任务详情页面
            if (result.data) {
                window.location.href = `task-detail.jsp?id=${result.data}`;
            } else {
                window.location.href = 'task-list.jsp';
            }
        } else {
            alert('创建失败: ' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('创建失败,请稍后再试');
    }
}

/**
 * 显示编辑模板模态框
 */
function showEditTemplateModal(templateId) {
    const template = templates.find(t => t.templateId === templateId);
    if (!template) return;

    currentTemplateId = templateId;

    // 填充表单
    document.getElementById('editTemplateId').value = template.templateId;
    document.getElementById('editTemplateName').value = template.templateName;
    document.getElementById('editTitle').value = template.title;
    document.getElementById('editDescription').value = template.description || '';
    document.getElementById('editPriority').value = template.priority;
    document.getElementById('editEstimatedDays').value = template.estimatedDays || '';

    document.getElementById('editTemplateModal').style.display = 'block';
}

/**
 * 关闭编辑模板模态框
 */
function closeEditTemplateModal() {
    document.getElementById('editTemplateModal').style.display = 'none';
    document.getElementById('editTemplateForm').reset();
    currentTemplateId = null;
}

/**
 * 处理编辑模板表单提交
 */
async function handleEditTemplate(e) {
    e.preventDefault();

    const formData = new FormData(e.target);
    const urlParams = new URLSearchParams(formData);

    try {
        const response = await fetch('../template/update', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            alert('模板更新成功!');
            closeEditTemplateModal();
            loadTemplates();
        } else {
            alert('更新失败: ' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('更新失败,请稍后再试');
    }
}

/**
 * 删除模板
 */
async function deleteTemplate(templateId) {
    if (!confirm('确定要删除这个模板吗？此操作不可恢复！')) {
        return;
    }

    try {
        const response = await fetch('../template/delete', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: `templateId=${templateId}`
        });

        const result = await response.json();

        if (result.success) {
            alert('模板删除成功!');
            loadTemplates();
        } else {
            alert('删除失败: ' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('删除失败,请稍后再试');
    }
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
    const createModal = document.getElementById('createTemplateModal');
    const useModal = document.getElementById('useTemplateModal');
    const editModal = document.getElementById('editTemplateModal');

    if (event.target === createModal) {
        closeCreateTemplateModal();
    }
    if (event.target === useModal) {
        closeUseTemplateModal();
    }
    if (event.target === editModal) {
        closeEditTemplateModal();
    }
}
