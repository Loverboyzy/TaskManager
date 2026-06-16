/**
 * 任务草稿自动保存功能
 * 防止用户在编辑任务时因意外退出而丢失数据
 */

// 草稿保存配置
const DRAFT_CONFIG = {
    KEY_PREFIX: 'task_draft_',
    AUTO_SAVE_INTERVAL: 3000, // 3秒自动保存一次
    EXPIRY_DAYS: 7 // 草稿保留7天
};

// 草稿管理类
class TaskDraftManager {
    constructor() {
        this.draftKey = null;
        this.autoSaveTimer = null;
        this.formElements = [];
        this.isDirty = false;
    }

    /**
     * 初始化草稿管理器
     * @param {string} formId - 表单ID
     * @param {string} draftType - 草稿类型 (create/edit)
     * @param {number} taskId - 任务ID (编辑时使用)
     */
    init(formId, draftType = 'create', taskId = null) {
        // 生成草稿key
        if (draftType === 'edit' && taskId) {
            this.draftKey = `${DRAFT_CONFIG.KEY_PREFIX}edit_${taskId}`;
        } else {
            // 创建新任务时使用时间戳
            this.draftKey = `${DRAFT_CONFIG.KEY_PREFIX}create_${Date.now()}`;
        }

        // 获取表单元素
        const form = document.getElementById(formId);
        if (!form) {
            console.error(`表单 ${formId} 不存在`);
            return;
        }

        // 收集需要保存的表单元素
        this.formElements = [
            ...form.querySelectorAll('input:not([type="submit"]):not([type="button"])'),
            ...form.querySelectorAll('textarea'),
            ...form.querySelectorAll('select')
        ];

        // 尝试恢复草稿
        this.restoreDraft();

        // 监听表单变化
        this.setupAutoSave();

        // 监听表单提交
        form.addEventListener('submit', () => {
            this.clearDraft();
        });

        // 监听页面卸载
        window.addEventListener('beforeunload', (e) => {
            if (this.isDirty) {
                this.saveDraft();
                // 提示用户
                e.preventDefault();
                e.returnValue = '';
            }
        });
    }

    /**
     * 设置自动保存
     */
    setupAutoSave() {
        this.formElements.forEach(element => {
            element.addEventListener('input', () => {
                this.isDirty = true;

                // 清除之前的定时器
                if (this.autoSaveTimer) {
                    clearTimeout(this.autoSaveTimer);
                }

                // 设置新的定时器
                this.autoSaveTimer = setTimeout(() => {
                    this.saveDraft();
                }, DRAFT_CONFIG.AUTO_SAVE_INTERVAL);
            });
        });
    }

    /**
     * 保存草稿
     */
    saveDraft() {
        const draftData = {
            timestamp: Date.now(),
            expiryTime: Date.now() + (DRAFT_CONFIG.EXPIRY_DAYS * 24 * 60 * 60 * 1000),
            data: {}
        };

        // 收集表单数据
        this.formElements.forEach(element => {
            if (element.type === 'checkbox') {
                draftData.data[element.id || element.name] = element.checked;
            } else if (element.type === 'radio') {
                if (element.checked) {
                    draftData.data[element.name] = element.value;
                }
            } else {
                draftData.data[element.id || element.name] = element.value;
            }
        });

        // 保存到localStorage
        try {
            localStorage.setItem(this.draftKey, JSON.stringify(draftData));
            this.isDirty = false;

            // 显示保存提示
            this.showDraftStatus('草稿已自动保存', 'success');
        } catch (e) {
            console.error('保存草稿失败:', e);
            this.showDraftStatus('草稿保存失败', 'error');
        }
    }

    /**
     * 自定义日期格式化函数，避免locale兼容性问题
     */
    formatDateTime(timestamp) {
        const date = new Date(timestamp);
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const hour = String(date.getHours()).padStart(2, '0');
        const minute = String(date.getMinutes()).padStart(2, '0');
        return `${year}-${month}-${day} ${hour}:${minute}`;
    }

    /**
     * 恢复草稿
     */
    restoreDraft() {
        try {
            // 查找最新的草稿
            const draft = this.findLatestDraft();

            if (!draft) {
                return;
            }

            // 检查是否过期
            if (draft.expiryTime < Date.now()) {
                localStorage.removeItem(this.draftKey);
                return;
            }

            // 询问用户是否恢复
            const restore = confirm(
                `检测到未保存的草稿（保存于 ${this.formatDateTime(draft.timestamp)}），是否恢复？`
            );

            if (restore) {
                // 恢复表单数据
                this.formElements.forEach(element => {
                    const key = element.id || element.name;
                    if (draft.data.hasOwnProperty(key)) {
                        if (element.type === 'checkbox') {
                            element.checked = draft.data[key];
                        } else if (element.type === 'radio') {
                            if (element.value === draft.data[key]) {
                                element.checked = true;
                            }
                        } else {
                            element.value = draft.data[key];
                        }
                    }
                });

                this.showDraftStatus('草稿已恢复', 'success');
                this.isDirty = true;
            } else {
                // 用户不恢复，删除草稿
                this.clearDraft();
            }
        } catch (e) {
            console.error('恢复草稿失败:', e);
        }
    }

    /**
     * 查找最新的草稿
     */
    findLatestDraft() {
        // 先尝试精确匹配
        const exactMatch = localStorage.getItem(this.draftKey);
        if (exactMatch) {
            return JSON.parse(exactMatch);
        }

        // 如果是创建模式，查找所有创建草稿中最新的
        if (this.draftKey.includes('_create_')) {
            let latestDraft = null;
            let latestTime = 0;

            for (let i = 0; i < localStorage.length; i++) {
                const key = localStorage.key(i);
                if (key.startsWith(DRAFT_CONFIG.KEY_PREFIX + 'create_')) {
                    const draft = JSON.parse(localStorage.getItem(key));
                    if (draft.timestamp > latestTime) {
                        latestTime = draft.timestamp;
                        latestDraft = draft;
                        this.draftKey = key; // 更新key为最新的
                    }
                }
            }

            return latestDraft;
        }

        return null;
    }

    /**
     * 清除草稿
     */
    clearDraft() {
        try {
            localStorage.removeItem(this.draftKey);
            this.isDirty = false;
        } catch (e) {
            console.error('清除草稿失败:', e);
        }
    }

    /**
     * 显示草稿状态提示
     */
    showDraftStatus(message, type = 'info') {
        // 创建或更新状态提示元素
        let statusEl = document.getElementById('draft-status');

        if (!statusEl) {
            statusEl = document.createElement('div');
            statusEl.id = 'draft-status';
            statusEl.style.cssText = `
                position: fixed;
                bottom: 20px;
                right: 20px;
                padding: 10px 15px;
                border-radius: 4px;
                font-size: 14px;
                z-index: 9999;
                opacity: 0;
                transition: opacity 0.3s ease;
            `;
            document.body.appendChild(statusEl);
        }

        // 设置样式
        const colors = {
            success: '#10b981',
            error: '#ef4444',
            info: '#3b82f6'
        };
        statusEl.style.backgroundColor = colors[type] || colors.info;
        statusEl.style.color = 'white';
        statusEl.textContent = message;

        // 显示
        setTimeout(() => {
            statusEl.style.opacity = '1';
        }, 10);

        // 3秒后隐藏
        setTimeout(() => {
            statusEl.style.opacity = '0';
        }, 3000);
    }

    /**
     * 清理过期草稿（全局）
     */
    static cleanupExpiredDrafts() {
        const now = Date.now();
        const keysToRemove = [];

        for (let i = 0; i < localStorage.length; i++) {
            const key = localStorage.key(i);
            if (key.startsWith(DRAFT_CONFIG.KEY_PREFIX)) {
                try {
                    const draft = JSON.parse(localStorage.getItem(key));
                    if (draft.expiryTime < now) {
                        keysToRemove.push(key);
                    }
                } catch (e) {
                    // 无效的草稿数据，也删除
                    keysToRemove.push(key);
                }
            }
        }

        keysToRemove.forEach(key => {
            localStorage.removeItem(key);
        });

        if (keysToRemove.length > 0) {
            console.log(`已清理 ${keysToRemove.length} 个过期草稿`);
        }
    }
}

// 全局实例
let taskDraftManager = null;

/**
 * 启用任务草稿功能
 * @param {string} formId - 表单ID
 * @param {string} draftType - 草稿类型 (create/edit)
 * @param {number} taskId - 任务ID (编辑时)
 */
function enableTaskDraft(formId, draftType = 'create', taskId = null) {
    taskDraftManager = new TaskDraftManager();
    taskDraftManager.init(formId, draftType, taskId);
}

/**
 * 手动保存草稿
 */
function saveDraftManually() {
    if (taskDraftManager) {
        taskDraftManager.saveDraft();
    }
}

/**
 * 清除当前草稿
 */
function clearCurrentDraft() {
    if (taskDraftManager) {
        taskDraftManager.clearDraft();
        if (typeof Toast !== 'undefined') {
            Toast.show({
                type: 'success',
                message: '草稿已清除',
                duration: 2000
            });
        }
    }
}

// 页面加载时清理过期草稿
document.addEventListener('DOMContentLoaded', () => {
    TaskDraftManager.cleanupExpiredDrafts();
});
