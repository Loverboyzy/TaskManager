/**
 * 任务详情页面 - 标签功能模块
 * 此文件包含任务详情页面的标签加载、显示和管理功能
 */

/**
 * 加载任务的标签
 */
async function loadTaskTags(taskId) {
    console.log('[标签加载] 开始加载任务标签, taskId:', taskId);

    try {
        const response = await fetch(`../tag/task?id=${taskId}`);
        const result = await response.json();

        console.log('[标签加载] API响应:', result);

        if (result.success) {
            const tags = result.data || [];
            console.log('[标签加载] 成功加载', tags.length, '个标签');
            renderTaskTags(tags, taskId);
        } else {
            console.error('[标签加载] 加载失败:', result.message);
            renderTaskTags([], taskId);
        }
    } catch (error) {
        console.error('[标签加载] 发生错误:', error);
        const taskTagsContainer = document.getElementById('taskTags');
        if (taskTagsContainer) {
            taskTagsContainer.innerHTML = '<span style="color: red;">加载标签失败</span>';
        }
    }
}

/**
 * 渲染任务标签
 */
function renderTaskTags(tags, taskId) {
    console.log('[标签渲染] 开始渲染标签, 数量:', tags.length);

    const taskTagsContainer = document.getElementById('taskTags');
    if (!taskTagsContainer) {
        console.error('[标签渲染] 找不到taskTags容器');
        return;
    }

    // 清空容器
    taskTagsContainer.innerHTML = '';

    if (!tags || tags.length === 0) {
        taskTagsContainer.innerHTML = '<span style="color: var(--text-secondary);">暂无标签</span>';
        console.log('[标签渲染] 没有标签可显示');
        return;
    }

    // 为每个标签创建元素
    tags.forEach(tag => {
        const tagElement = document.createElement('span');
        tagElement.className = 'task-tag';
        tagElement.style.backgroundColor = tag.color + '20'; // 20% 透明度
        tagElement.style.color = tag.color;
        tagElement.style.border = '1px solid ' + tag.color;
        tagElement.style.borderRadius = '4px';
        tagElement.style.padding = '4px 8px';
        tagElement.style.marginRight = '8px';
        tagElement.style.marginBottom = '8px';
        tagElement.style.display = 'inline-flex';
        tagElement.style.alignItems = 'center';
        tagElement.style.gap = '6px';
        tagElement.style.fontSize = '13px';
        tagElement.style.fontWeight = '500';

        // 标签名称
        const tagName = document.createElement('span');
        tagName.textContent = tag.tagName;
        tagElement.appendChild(tagName);

        // 删除按钮
        const deleteBtn = document.createElement('span');
        deleteBtn.innerHTML = '&times;';
        deleteBtn.style.cursor = 'pointer';
        deleteBtn.style.fontSize = '16px';
        deleteBtn.style.lineHeight = '1';
        deleteBtn.title = '移除标签';
        deleteBtn.onclick = function() {
            removeTaskTag(taskId, tag.tagId, tag.tagName);
        };
        tagElement.appendChild(deleteBtn);

        taskTagsContainer.appendChild(tagElement);

        console.log('[标签渲染] 渲染标签:', tag.tagName, '颜色:', tag.color);
    });
}

/**
 * 从任务中移除标签
 */
async function removeTaskTag(taskId, tagId, tagName) {
    if (!confirm('确定要移除标签"' + tagName + '"吗？')) {
        return;
    }

    console.log('[标签删除] 移除标签 - taskId:', taskId, 'tagId:', tagId);

    try {
        const formData = new FormData();
        formData.append('taskId', taskId);
        formData.append('tagId', tagId);

        const response = await fetch('../tag/remove-from-task', {
            method: 'POST',
            body: formData
        });

        const result = await response.json();

        if (result.success) {
            console.log('[标签删除] 删除成功');
            // 重新加载标签
            loadTaskTags(taskId);
        } else {
            alert('移除标签失败: ' + result.message);
            console.error('[标签删除] 删除失败:', result.message);
        }
    } catch (error) {
        console.error('[标签删除] 发生错误:', error);
        alert('移除标签失败，请稍后再试');
    }
}

/**
 * 显示添加标签选择器
 */
async function showTagSelector() {
    console.log('[添加标签] 打开标签选择器');

    try {
        // 加载所有标签
        const allTagsResponse = await fetch('../tag/list');
        const allTagsResult = await allTagsResponse.json();

        if (!allTagsResult.success || !allTagsResult.data) {
            alert('无法加载标签列表');
            return;
        }

        // 加载当前任务已有的标签
        const taskTagsResponse = await fetch('../tag/task?id=' + currentTaskId);
        const taskTagsResult = await taskTagsResponse.json();

        const allTags = allTagsResult.data;
        const taskTags = taskTagsResult.success ? (taskTagsResult.data || []) : [];
        const taskTagIds = new Set(taskTags.map(tag => tag.tagId));

        // 创建对话框
        const dialog = document.createElement('div');
        dialog.className = 'modal-overlay';
        dialog.style.position = 'fixed';
        dialog.style.top = '0';
        dialog.style.left = '0';
        dialog.style.width = '100%';
        dialog.style.height = '100%';
        dialog.style.backgroundColor = 'rgba(0, 0, 0, 0.5)';
        dialog.style.display = 'flex';
        dialog.style.justifyContent = 'center';
        dialog.style.alignItems = 'center';
        dialog.style.zIndex = '1000';

        const dialogContent = document.createElement('div');
        dialogContent.style.backgroundColor = 'var(--bg-primary)';
        dialogContent.style.borderRadius = '8px';
        dialogContent.style.padding = '20px';
        dialogContent.style.maxWidth = '500px';
        dialogContent.style.width = '90%';
        dialogContent.style.maxHeight = '80vh';
        dialogContent.style.overflow = 'auto';

        // 标题
        const title = document.createElement('h3');
        title.textContent = '添加标签';
        title.style.marginTop = '0';
        dialogContent.appendChild(title);

        // 标签列表
        const tagsList = document.createElement('div');
        tagsList.style.maxHeight = '400px';
        tagsList.style.overflowY = 'auto';
        tagsList.style.marginBottom = '20px';

        allTags.forEach(tag => {
            // 如果任务已有此标签，跳过
            if (taskTagIds.has(tag.tagId)) {
                return;
            }

            const tagItem = document.createElement('div');
            tagItem.style.padding = '10px';
            tagItem.style.marginBottom = '8px';
            tagItem.style.border = '1px solid var(--border-color)';
            tagItem.style.borderRadius = '4px';
            tagItem.style.cursor = 'pointer';
            tagItem.style.display = 'flex';
            tagItem.style.justifyContent = 'space-between';
            tagItem.style.alignItems = 'center';
            tagItem.style.transition = 'background 0.2s';

            tagItem.onmouseover = function() {
                this.style.backgroundColor = 'var(--hover-bg)';
            };
            tagItem.onmouseout = function() {
                this.style.backgroundColor = 'transparent';
            };

            // 标签信息
            const tagInfo = document.createElement('div');
            tagInfo.style.display = 'flex';
            tagInfo.style.alignItems = 'center';
            tagInfo.style.gap = '10px';

            const tagDot = document.createElement('span');
            tagDot.style.width = '12px';
            tagDot.style.height = '12px';
            tagDot.style.borderRadius = '50%';
            tagDot.style.backgroundColor = tag.color;
            tagDot.style.display = 'inline-block';

            const tagName = document.createElement('span');
            tagName.textContent = tag.tagName;

            tagInfo.appendChild(tagDot);
            tagInfo.appendChild(tagName);

            // 添加按钮
            const addBtn = document.createElement('button');
            addBtn.textContent = '添加';
            addBtn.className = 'btn btn-sm btn-primary';
            addBtn.onclick = async function(e) {
                e.stopPropagation();
                await addTagToTask(currentTaskId, tag.tagId, tag.tagName);
                dialog.remove();
            };

            tagItem.appendChild(tagInfo);
            tagItem.appendChild(addBtn);

            // 点击整个区域也可以添加
            tagItem.onclick = async function() {
                await addTagToTask(currentTaskId, tag.tagId, tag.tagName);
                dialog.remove();
            };

            tagsList.appendChild(tagItem);
        });

        if (tagsList.children.length === 0) {
            tagsList.innerHTML = '<p style="text-align:center;color:var(--text-secondary);">所有标签都已添加或没有可用标签</p>';
        }

        dialogContent.appendChild(tagsList);

        // 按钮组
        const buttonGroup = document.createElement('div');
        buttonGroup.style.display = 'flex';
        buttonGroup.style.justifyContent = 'flex-end';
        buttonGroup.style.gap = '10px';

        const cancelBtn = document.createElement('button');
        cancelBtn.textContent = '取消';
        cancelBtn.className = 'btn btn-secondary';
        cancelBtn.onclick = function() {
            dialog.remove();
        };

        buttonGroup.appendChild(cancelBtn);
        dialogContent.appendChild(buttonGroup);

        dialog.appendChild(dialogContent);
        document.body.appendChild(dialog);

        // 点击背景关闭
        dialog.onclick = function(e) {
            if (e.target === dialog) {
                dialog.remove();
            }
        };

    } catch (error) {
        console.error('[添加标签] 发生错误:', error);
        alert('加载标签列表失败，请稍后再试');
    }
}

/**
 * 添加标签到任务
 */
async function addTagToTask(taskId, tagId, tagName) {
    console.log('[添加标签] 添加标签到任务 - taskId:', taskId, 'tagId:', tagId);

    try {
        const formData = new FormData();
        formData.append('taskId', taskId);
        formData.append('tagId', tagId);

        const response = await fetch('../tag/add-to-task', {
            method: 'POST',
            body: formData
        });

        const result = await response.json();

        if (result.success) {
            console.log('[添加标签] 添加成功');
            // 重新加载标签
            loadTaskTags(taskId);
        } else {
            alert('添加标签失败: ' + result.message);
            console.error('[添加标签] 添加失败:', result.message);
        }
    } catch (error) {
        console.error('[添加标签] 发生错误:', error);
        alert('添加标签失败，请稍后再试');
    }
}

// 全局变量：当前任务ID（如果未定义）
if (typeof currentTaskId === 'undefined') {
    var currentTaskId = null;
}

console.log('[标签模块] task-detail-tags.js 已加载');
