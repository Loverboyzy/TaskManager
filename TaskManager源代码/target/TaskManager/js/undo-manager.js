/**
 * 操作撤销管理器
 * 提供撤销操作的UI和功能
 */

class UndoManager {
    constructor() {
        this.undoableOperations = [];
        this.maxUndoCount = 20; // 最多显示20个可撤销操作
        this.init();
    }

    /**
     * 初始化撤销管理器
     */
    async init() {
        await this.loadUndoableOperations();
        this.setupEventListeners();
        this.renderUndoList();
    }

    /**
     * 加载可撤销的操作列表
     */
    async loadUndoableOperations() {
        try {
            const response = await fetch('../api/operation-history/undoable');
            const result = await response.json();

            if (result.success) {
                this.undoableOperations = result.data || [];
            } else {
                console.error('加载可撤销操作失败:', result.message);
            }
        } catch (error) {
            console.error('网络错误:', error);
        }
    }

    /**
     * 设置事件监听器
     */
    setupEventListeners() {
        // 创建撤销按钮
        this.createUndoButton();

        // 监听页面操作事件
        document.addEventListener('taskCreated', (e) => this.onTaskCreated(e));
        document.addEventListener('taskUpdated', (e) => this.onTaskUpdated(e));
        document.addEventListener('taskDeleted', (e) => this.onTaskDeleted(e));

        // 定期刷新可撤销操作列表
        setInterval(() => {
            this.loadUndoableOperations().then(() => {
                this.renderUndoList();
                this.updateUndoButton();
            });
        }, 30000); // 每30秒刷新一次
    }

    /**
     * 创建撤销按钮
     */
    createUndoButton() {
        const undoButton = document.createElement('button');
        undoButton.id = 'undoButton';
        undoButton.className = 'btn btn-secondary';
        undoButton.innerHTML = '<i class="fas fa-undo"></i> 撤销';
        undoButton.style.display = 'none';
        undoButton.onclick = () => this.showUndoDialog();

        // 将按钮添加到导航栏或页面头部
        const headerActions = document.querySelector('.page-header .task-actions, .quick-actions');
        if (headerActions) {
            headerActions.appendChild(undoButton);
        } else {
            // 如果没有合适的位置，创建浮动按钮
            undoButton.style.position = 'fixed';
            undoButton.style.bottom = '20px';
            undoButton.style.right = '20px';
            undoButton.style.zIndex = '1000';
            document.body.appendChild(undoButton);
        }

        this.undoButton = undoButton;
    }

    /**
     * 显示撤销对话框
     */
    showUndoDialog() {
        if (this.undoableOperations.length === 0) {
            showToast('暂无可撤销的操作', 'info');
            return;
        }

        const dialog = document.createElement('div');
        dialog.className = 'modal';
        dialog.innerHTML = `
            <div class="modal-content" style="max-width: 600px;">
                <div class="modal-header">
                    <h3>撤销操作</h3>
                    <button type="button" class="close-btn" onclick="this.closest('.modal').remove()">&times;</button>
                </div>
                <div class="modal-body">
                    <p style="margin-bottom: 15px; color: var(--text-secondary);">
                        选择要撤销的操作（仅支持24小时内的操作）：
                    </p>
                    <div class="undo-list">
                        ${this.renderUndoOperations()}
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" onclick="this.closest('.modal').remove()">取消</button>
                </div>
            </div>
        `;

        document.body.appendChild(dialog);
        dialog.classList.add('show');

        // 设置事件监听
        dialog.querySelectorAll('.undo-item').forEach(item => {
            item.addEventListener('click', (e) => {
                const historyId = e.currentTarget.dataset.historyId;
                this.undoOperation(historyId, dialog);
            });
        });

        // 点击外部关闭
        dialog.addEventListener('click', (e) => {
            if (e.target === dialog) {
                dialog.remove();
            }
        });
    }

    /**
     * 渲染可撤销操作列表
     */
    renderUndoOperations() {
        if (this.undoableOperations.length === 0) {
            return '<p style="text-align: center; color: var(--text-secondary);">暂无可撤销的操作</p>';
        }

        return this.undoableOperations.map(op => {
            const operationTypeText = this.getOperationTypeText(op.operationType);
            const resourceTypeText = this.getResourceTypeText(op.resourceType);
            const timeAgo = this.getTimeAgo(new Date(op.createdAt));

            // 解析newValue获取相关信息
            let resourceInfo = '';
            try {
                if (op.newValue) {
                    const data = JSON.parse(op.newValue);
                    if (data.title) {
                        resourceInfo = `: ${data.title}`;
                    }
                }
            } catch (e) {
                // 忽略解析错误
            }

            return `
                <div class="undo-item" data-history-id="${op.historyId}" style="
                    padding: 12px 15px;
                    margin-bottom: 8px;
                    border: 1px solid var(--border-color);
                    border-radius: 8px;
                    cursor: pointer;
                    transition: all 0.2s;
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                " onmouseover="this.style.backgroundColor='var(--bg-secondary)'"
                   onmouseout="this.style.backgroundColor='transparent'">
                    <div>
                        <div style="font-weight: 500; margin-bottom: 4px;">
                            ${operationTypeText} ${resourceTypeText}${resourceInfo}
                        </div>
                        <div style="font-size: 13px; color: var(--text-secondary);">
                            ${timeAgo}
                        </div>
                    </div>
                    <button class="btn btn-sm btn-danger" onclick="event.stopPropagation(); undoManager.undoOperation(${op.historyId}, this.closest('.modal'))">
                        撤销
                    </button>
                </div>
            `;
        }).join('');
    }

    /**
     * 渲染撤销列表（用于侧边栏或专门页面）
     */
    renderUndoList() {
        const undoListContainer = document.getElementById('undoList');
        if (undoListContainer) {
            undoListContainer.innerHTML = this.renderUndoOperations();
        }
    }

    /**
     * 更新撤销按钮状态
     */
    updateUndoButton() {
        if (this.undoButton) {
            this.undoButton.style.display = this.undoableOperations.length > 0 ? 'inline-flex' : 'none';

            // 更新按钮文本显示数量
            if (this.undoableOperations.length > 0) {
                this.undoButton.innerHTML = `<i class="fas fa-undo"></i> 撤销 (${this.undoableOperations.length})`;
            }
        }
    }

    /**
     * 执行撤销操作
     */
    async undoOperation(historyId, dialog) {
        if (!confirm('确定要撤销此操作吗？此操作不可恢复。')) {
            return;
        }

        try {
            const response = await fetch('../api/operation-history/undo', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: `historyId=${historyId}`
            });

            const result = await response.json();

            if (result.success) {
                showToast(result.message || '撤销成功', 'success');

                // 从列表中移除已撤销的操作
                this.undoableOperations = this.undoableOperations.filter(op => op.historyId !== parseInt(historyId));

                // 刷新页面显示
                setTimeout(() => {
                    window.location.reload();
                }, 1000);

                if (dialog) {
                    dialog.remove();
                }
            } else {
                showToast(result.message || '撤销失败', 'error');
            }
        } catch (error) {
            console.error('撤销操作失败:', error);
            showToast('网络错误，请稍后重试', 'error');
        }
    }

    /**
     * 获取操作类型文本
     */
    getOperationTypeText(type) {
        const typeMap = {
            'CREATE': '创建',
            'UPDATE': '更新',
            'DELETE': '删除'
        };
        return typeMap[type] || type;
    }

    /**
     * 获取资源类型文本
     */
    getResourceTypeText(type) {
        const typeMap = {
            'TASK': '任务',
            'TAG': '标签',
            'COMMENT': '评论',
            'ATTACHMENT': '附件'
        };
        return typeMap[type] || type;
    }

    /**
     * 计算时间差
     */
    getTimeAgo(date) {
        const seconds = Math.floor((new Date() - date) / 1000);

        if (seconds < 60) {
            return '刚刚';
        } else if (seconds < 3600) {
            return Math.floor(seconds / 60) + '分钟前';
        } else if (seconds < 86400) {
            return Math.floor(seconds / 3600) + '小时前';
        } else {
            return Math.floor(seconds / 86400) + '天前';
        }
    }

    /**
     * 监听任务创建事件
     */
    onTaskCreated(event) {
        // 刷新可撤销操作列表
        setTimeout(() => {
            this.loadUndoableOperations().then(() => {
                this.updateUndoButton();
            });
        }, 100);
    }

    /**
     * 监听任务更新事件
     */
    onTaskUpdated(event) {
        // 刷新可撤销操作列表
        setTimeout(() => {
            this.loadUndoableOperations().then(() => {
                this.updateUndoButton();
            });
        }, 100);
    }

    /**
     * 监听任务删除事件
     */
    onTaskDeleted(event) {
        // 刷新可撤销操作列表
        setTimeout(() => {
            this.loadUndoableOperations().then(() => {
                this.updateUndoButton();
            });
        }, 100);
    }
}

// 创建全局撤销管理器实例
let undoManager;

// DOM加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    undoManager = new UndoManager();
});

// 导出供其他脚本使用
if (typeof module !== 'undefined' && module.exports) {
    module.exports = UndoManager;
}