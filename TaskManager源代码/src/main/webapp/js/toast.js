// toast.js - Toast通知组件
(function(window) {
    'use strict';

    // Toast管理器
    const Toast = {
        container: null,
        toasts: [],

        // 初始化Toast容器
        init: function() {
            if (this.container) return;

            this.container = document.createElement('div');
            this.container.className = 'toast-container';
            document.body.appendChild(this.container);
        },

        // 显示Toast
        show: function(options) {
            this.init();

            const defaults = {
                type: 'info',  // success, error, warning, info
                title: '',
                message: '',
                duration: 3000,
                closable: true
            };

            const config = Object.assign({}, defaults, options);

            // 创建Toast元素
            const toast = document.createElement('div');
            toast.className = `toast ${config.type}`;

            // 图标映射
            const icons = {
                success: '✓',
                error: '✕',
                warning: '⚠',
                info: 'ℹ'
            };

            let html = `
                <div class="toast-icon">${icons[config.type]}</div>
                <div class="toast-content">
                    ${config.title ? `<div class="toast-title">${config.title}</div>` : ''}
                    ${config.message ? `<div class="toast-message">${config.message}</div>` : ''}
                </div>
            `;

            if (config.closable) {
                html += '<button class="toast-close" onclick="Toast.close(this.parentElement)">×</button>';
            }

            toast.innerHTML = html;
            this.container.appendChild(toast);
            this.toasts.push(toast);

            // 自动关闭
            if (config.duration > 0) {
                setTimeout(() => {
                    this.close(toast);
                }, config.duration);
            }

            return toast;
        },

        // 关闭Toast
        close: function(toast) {
            toast.classList.add('hiding');
            setTimeout(() => {
                if (toast.parentElement) {
                    toast.parentElement.removeChild(toast);
                }
                const index = this.toasts.indexOf(toast);
                if (index > -1) {
                    this.toasts.splice(index, 1);
                }
            }, 300);
        },

        // 快捷方法
        success: function(message, title) {
            return this.show({
                type: 'success',
                title: title || '成功',
                message: message
            });
        },

        error: function(message, title) {
            return this.show({
                type: 'error',
                title: title || '错误',
                message: message
            });
        },

        warning: function(message, title) {
            return this.show({
                type: 'warning',
                title: title || '警告',
                message: message
            });
        },

        info: function(message, title) {
            return this.show({
                type: 'info',
                title: title || '提示',
                message: message
            });
        },

        // 清除所有Toast
        clearAll: function() {
            this.toasts.forEach(toast => this.close(toast));
        }
    };

    // Loading管理器
    const Loading = {
        overlay: null,
        count: 0,

        // 初始化Loading遮罩
        init: function() {
            if (this.overlay) return;

            this.overlay = document.createElement('div');
            this.overlay.className = 'loading-overlay';
            this.overlay.innerHTML = `
                <div class="loading-content">
                    <div class="loading-spinner"></div>
                    <div class="loading-text">加载中...</div>
                </div>
            `;
            document.body.appendChild(this.overlay);
        },

        // 显示Loading
        show: function(text) {
            this.init();
            this.count++;

            if (text) {
                const textEl = this.overlay.querySelector('.loading-text');
                if (textEl) textEl.textContent = text;
            }

            this.overlay.classList.add('active');
        },

        // 隐藏Loading
        hide: function() {
            if (this.count > 0) {
                this.count--;
            }

            if (this.count === 0 && this.overlay) {
                this.overlay.classList.remove('active');
            }
        },

        // 强制隐藏
        forceHide: function() {
            this.count = 0;
            if (this.overlay) {
                this.overlay.classList.remove('active');
            }
        }
    };

    // 按钮Loading状态
    const ButtonLoading = {
        // 设置按钮为loading状态
        start: function(button) {
            if (typeof button === 'string') {
                button = document.querySelector(button);
            }
            if (button) {
                button.classList.add('loading');
                button.disabled = true;
                button.setAttribute('data-original-text', button.textContent);
            }
        },

        // 恢复按钮状态
        stop: function(button) {
            if (typeof button === 'string') {
                button = document.querySelector(button);
            }
            if (button) {
                button.classList.remove('loading');
                button.disabled = false;
                const originalText = button.getAttribute('data-original-text');
                if (originalText) {
                    button.textContent = originalText;
                    button.removeAttribute('data-original-text');
                }
            }
        }
    };

    // 导出到全局
    window.Toast = Toast;
    window.Loading = Loading;
    window.ButtonLoading = ButtonLoading;

    // 替换原生alert（可选）
    window.showAlert = function(message, type) {
        type = type || 'info';
        Toast.show({
            type: type,
            message: message,
            duration: 3000
        });
    };

    // 替换原生confirm（返回Promise）
    window.showConfirm = function(message, title) {
        return new Promise((resolve, reject) => {
            // 创建确认对话框
            const modal = document.createElement('div');
            modal.className = 'modal';
            modal.style.display = 'block';

            modal.innerHTML = `
                <div class="modal-content" style="max-width: 400px;">
                    <div class="modal-header">
                        <h3>${title || '确认'}</h3>
                    </div>
                    <div class="modal-body">
                        <p>${message}</p>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" id="confirmCancel">取消</button>
                        <button class="btn btn-primary" id="confirmOk">确定</button>
                    </div>
                </div>
            `;

            document.body.appendChild(modal);

            document.getElementById('confirmOk').onclick = function() {
                document.body.removeChild(modal);
                resolve(true);
            };

            document.getElementById('confirmCancel').onclick = function() {
                document.body.removeChild(modal);
                resolve(false);
            };

            // 点击遮罩关闭
            modal.onclick = function(e) {
                if (e.target === modal) {
                    document.body.removeChild(modal);
                    resolve(false);
                }
            };
        });
    };

})(window);
