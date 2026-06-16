/**
 * 标签管理功能
 * 处理标签的创建、编辑、删除和任务关联
 */

class TagManager {
    constructor() {
        this.tags = [];
        this.taskTags = [];
        this.init();
    }

    /**
     * 初始化标签管理器
     */
    async init() {
        await this.loadAllTags();
        this.setupEventListeners();
    }

    /**
     * 加载所有标签
     */
    async loadAllTags() {
        try {
            const response = await fetch('tag/list');
            const result = await response.json();

            if (result.success) {
                this.tags = result.data;
                this.updateTagSelectors();
            }
        } catch (error) {
            console.error('加载标签失败:', error);
        }
    }

    /**
     * 加载任务的标签
     */
    async loadTaskTags(taskId) {
        try {
            const response = await fetch(`tag/task?id=${taskId}`);
            const result = await response.json();

            if (result.success) {
                this.taskTags = result.data;
                this.updateTaskTagDisplay();
            }
        } catch (error) {
            console.error('加载任务标签失败:', error);
        }
    }

    /**
     * 创建标签
     */
    async createTag(name, color) {
        try {
            const formData = new FormData();
            formData.append('tagName', name);
            formData.append('color', color || '#3498db');

            const response = await fetch('tag/create', {
                method: 'POST',
                body: formData
            });

            const result = await response.json();

            if (result.success) {
                await this.loadAllTags(); // 重新加载标签列表
                showToast('标签创建成功', 'success');
                return result.data;
            } else {
                showToast(result.message || '标签创建失败', 'error');
                return null;
            }
        } catch (error) {
            console.error('创建标签失败:', error);
            showToast('网络错误，请稍后重试', 'error');
            return null;
        }
    }

    /**
     * 更新标签
     */
    async updateTag(tagId, name, color) {
        try {
            const formData = new FormData();
            formData.append('tagId', tagId);
            formData.append('tagName', name);
            formData.append('color', color);

            const response = await fetch('tag/update', {
                method: 'POST',
                body: formData
            });

            const result = await response.json();

            if (result.success) {
                await this.loadAllTags(); // 重新加载标签列表
                showToast('标签更新成功', 'success');
                return true;
            } else {
                showToast(result.message || '标签更新失败', 'error');
                return false;
            }
        } catch (error) {
            console.error('更新标签失败:', error);
            showToast('网络错误，请稍后重试', 'error');
            return false;
        }
    }

    /**
     * 删除标签
     */
    async deleteTag(tagId) {
        try {
            const formData = new FormData();
            formData.append('tagId', tagId);

            const response = await fetch('tag/delete', {
                method: 'POST',
                body: formData
            });

            const result = await response.json();

            if (result.success) {
                await this.loadAllTags(); // 重新加载标签列表
                showToast('标签删除成功', 'success');
                return true;
            } else {
                showToast(result.message || '标签删除失败', 'error');
                return false;
            }
        } catch (error) {
            console.error('删除标签失败:', error);
            showToast('网络错误，请稍后重试', 'error');
            return false;
        }
    }

    /**
     * 为任务添加标签
     */
    async addTagToTask(taskId, tagId) {
        try {
            const formData = new FormData();
            formData.append('taskId', taskId);
            formData.append('tagId', tagId);

            const response = await fetch('tag/add-to-task', {
                method: 'POST',
                body: formData
            });

            const result = await response.json();

            if (result.success) {
                await this.loadTaskTags(taskId); // 重新加载任务标签
                showToast('标签添加成功', 'success');
                return true;
            } else {
                showToast(result.message || '标签添加失败', 'error');
                return false;
            }
        } catch (error) {
            console.error('添加标签失败:', error);
            showToast('网络错误，请稍后重试', 'error');
            return false;
        }
    }

    /**
     * 从任务移除标签
     */
    async removeTagFromTask(taskId, tagId) {
        try {
            const formData = new FormData();
            formData.append('taskId', taskId);
            formData.append('tagId', tagId);

            const response = await fetch('tag/remove-from-task', {
                method: 'POST',
                body: formData
            });

            const result = await response.json();

            if (result.success) {
                await this.loadTaskTags(taskId); // 重新加载任务标签
                showToast('标签移除成功', 'success');
                return true;
            } else {
                showToast(result.message || '标签移除失败', 'error');
                return false;
            }
        } catch (error) {
            console.error('移除标签失败:', error);
            showToast('网络错误，请稍后重试', 'error');
            return false;
        }
    }

    /**
     * 更新标签选择器
     */
    updateTagSelectors() {
        // 更新任务创建表单的标签选择器
        const taskTagSelector = document.getElementById('taskTags');
        if (taskTagSelector) {
            taskTagSelector.innerHTML = '';

            this.tags.forEach(tag => {
                const option = document.createElement('option');
                option.value = tag.tagId;
                option.textContent = tag.tagName;
                option.style.backgroundColor = tag.color + '20';
                option.style.borderLeft = `4px solid ${tag.color}`;
                option.style.paddingLeft = '8px';
                taskTagSelector.appendChild(option);
            });
        }

        // 更新任务筛选器的标签选择器
        const filterTagSelector = document.getElementById('filterTag');
        if (filterTagSelector) {
            filterTagSelector.innerHTML = '<option value="">所有标签</option>';

            this.tags.forEach(tag => {
                const option = document.createElement('option');
                option.value = tag.tagId;
                option.textContent = tag.tagName;
                option.style.backgroundColor = tag.color + '20';
                option.style.borderLeft = `4px solid ${tag.color}`;
                option.style.paddingLeft = '8px';
                filterTagSelector.appendChild(option);
            });
        }
    }

    /**
     * 更新任务标签显示
     */
    updateTaskTagDisplay() {
        const taskTagContainer = document.getElementById('taskTagContainer');
        const taskIdInput = document.getElementById('taskId');

        if (taskTagContainer && taskIdInput && this.taskTags.length > 0) {
            taskTagContainer.innerHTML = '';
            this.taskTags.forEach(taskTag => {
                const tagElement = document.createElement('span');
                tagElement.className = 'task-tag';
                tagElement.style.backgroundColor = taskTag.color + '20';
                tagElement.style.color = taskTag.color;
                tagElement.style.border = `1px solid ${taskTag.color}`;
                tagElement.style.padding = '4px 8px';
                tagElement.style.borderRadius = '4px';
                tagElement.style.fontSize = '12px';
                tagElement.style.marginRight = '5px';
                tagElement.style.display = 'inline-flex';
                tagElement.style.alignItems = 'center';
                tagElement.style.gap = '5px';

                tagElement.innerHTML = `
                    ${taskTag.name}
                    <i class="fas fa-times" style="cursor: pointer;" onclick="tagManager.removeTagFromTask(${taskIdInput.value}, ${taskTag.tagId})"></i>
                `;

                taskTagContainer.appendChild(tagElement);
            });
        }
    }

    /**
     * 显示创建标签对话框
     */
    showCreateTagDialog() {
        const dialog = document.createElement('div');
        dialog.className = 'modal';
        dialog.innerHTML = `
            <div class="modal-content" style="max-width: 400px;">
                <div class="modal-header">
                    <h3>创建新标签</h3>
                    <button type="button" class="close-btn" onclick="this.closest('.modal').remove()">&times;</button>
                </div>
                <form id="createTagForm" onsubmit="tagManager.handleCreateTag(event)">
                    <div class="form-group">
                        <label for="newTagName">标签名称 *</label>
                        <input type="text" id="newTagName" required maxlength="50" placeholder="请输入标签名称">
                    </div>
                    <div class="form-group">
                        <label>选择颜色</label>
                        <div class="color-picker">
                            <div class="color-option" style="background-color: #e74c3c;" data-color="#e74c3c"></div>
                            <div class="color-option" style="background-color: #e67e22;" data-color="#e67e22"></div>
                            <div class="color-option" style="background-color: #f39c12;" data-color="#f39c12"></div>
                            <div class="color-option" style="background-color: #2ecc71;" data-color="#2ecc71"></div>
                            <div class="color-option" style="background-color: #1abc9c;" data-color="#1abc9c"></div>
                            <div class="color-option selected" style="background-color: #3498db;" data-color="#3498db"></div>
                            <div class="color-option" style="background-color: #9b59b6;" data-color="#9b59b6"></div>
                            <div class="color-option" style="background-color: #34495e;" data-color="#34495e"></div>
                        </div>
                        <input type="hidden" id="newTagColor" value="#3498db">
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" onclick="this.closest('.modal').remove()">取消</button>
                        <button type="submit" class="btn btn-primary">创建</button>
                    </div>
                </form>
            </div>
        `;

        document.body.appendChild(dialog);
        dialog.classList.add('show');

        // 设置颜色选择事件
        dialog.querySelectorAll('.color-option').forEach(option => {
            option.addEventListener('click', function() {
                dialog.querySelectorAll('.color-option').forEach(opt => opt.classList.remove('selected'));
                this.classList.add('selected');
                document.getElementById('newTagColor').value = this.dataset.color;
            });
        });

        // 点击外部关闭
        dialog.addEventListener('click', function(e) {
            if (e.target === dialog) {
                dialog.remove();
            }
        });
    }

    /**
     * 处理创建标签表单提交
     */
    async handleCreateTag(event) {
        event.preventDefault();

        const name = document.getElementById('newTagName').value;
        const color = document.getElementById('newTagColor').value;

        const newTag = await this.createTag(name, color);
        if (newTag) {
            // 如果是在任务创建页面，自动选择新创建的标签
            const taskTagSelector = document.getElementById('taskTags');
            if (taskTagSelector) {
                const option = document.createElement('option');
                option.value = newTag.tagId;
                option.selected = true;
                option.textContent = newTag.name;
                option.style.backgroundColor = newTag.color + '20';
                option.style.borderLeft = `4px solid ${newTag.color}`;
                option.style.paddingLeft = '8px';
                taskTagSelector.appendChild(option);
            }

            event.target.closest('.modal').remove();
        }
    }

    /**
     * 设置事件监听器
     */
    setupEventListeners() {
        // 创建标签按钮
        const createTagBtn = document.getElementById('createTagBtn');
        if (createTagBtn) {
            createTagBtn.addEventListener('click', () => this.showCreateTagDialog());
        }
    }

    /**
     * 渲染任务列表中的标签
     */
    renderTaskTags(taskId, tags, containerId) {
        const container = document.getElementById(containerId);
        if (!container) return;

        container.innerHTML = '';

        if (tags && tags.length > 0) {
            tags.forEach(tag => {
                const tagElement = document.createElement('span');
                tagElement.className = 'task-tag';
                tagElement.style.backgroundColor = tag.color + '20';
                tagElement.style.color = tag.color;
                tagElement.style.border = `1px solid ${tag.color}`;
                tagElement.style.padding = '2px 6px';
                tagElement.style.borderRadius = '3px';
                tagElement.style.fontSize = '11px';
                tagElement.style.marginRight = '3px';
                tagElement.style.display = 'inline-block';
                tagElement.title = tag.name;

                tagElement.textContent = tag.name;
                container.appendChild(tagElement);
            });
        }
    }
}

// 创建全局标签管理器实例let tagManager = null;// DOM加载完成后初始化document.addEventListener("DOMContentLoaded", function() {    tagManager = new TagManager();});// 立即创建实例（如果DOM已加载）if (document.readyState === "loading") {    // 等待DOM加载完成} else {    // DOM已经加载完成    tagManager = new TagManager();}

// 导出供其他脚本使用
if (typeof module !== 'undefined' && module.exports) {
    module.exports = TagManager;
}