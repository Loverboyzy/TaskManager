// 通知中心页面逻辑
let currentFilter = 'all';
let allNotifications = [];

document.addEventListener('DOMContentLoaded', function() {
    loadNotifications();
    loadUnreadCount();
    // 每30秒自动刷新未读数
    setInterval(loadUnreadCount, 30000);
});

/**
 * 加载通知列表
 */
async function loadNotifications() {
    try {
        const response = await fetch('../notification/list?limit=100');
        const result = await response.json();

        if (result.success && result.data) {
            allNotifications = result.data;
            filterNotifications(currentFilter);
        }
    } catch (error) {
        console.error('加载通知失败:', error);
        alert('加载失败,请稍后再试');
    }
}

/**
 * 加载未读通知数
 */
async function loadUnreadCount() {
    try {
        const response = await fetch('../notification/count');
        const result = await response.json();

        if (result.success) {
            const count = result.data || 0;
            document.getElementById('unreadCount').textContent = count;
            if (count === 0) {
                document.getElementById('unreadCount').style.display = 'none';
            } else {
                document.getElementById('unreadCount').style.display = 'inline-block';
            }
        }
    } catch (error) {
        console.error('加载未读数失败:', error);
    }
}

/**
 * 过滤通知
 */
function filterNotifications(filter) {
    currentFilter = filter;

    // 更新按钮状态
    document.querySelectorAll('.filter-btn').forEach(btn => {
        btn.classList.remove('active');
        if (btn.dataset.filter === filter) {
            btn.classList.add('active');
        }
    });

    // 过滤通知
    let filtered = allNotifications;
    if (filter === 'unread') {
        filtered = allNotifications.filter(n => !n.isRead);
    } else if (filter !== 'all') {
        filtered = allNotifications.filter(n => n.type === filter);
    }

    renderNotifications(filtered);
}

/**
 * 渲染通知列表
 */
function renderNotifications(notifications) {
    const container = document.getElementById('notificationsList');

    if (!notifications || notifications.length === 0) {
        container.innerHTML = '<p class="empty-message">暂无通知</p>';
        return;
    }

    container.innerHTML = notifications.map(notification => {
        const icon = getNotificationIcon(notification.type);
        const timeAgo = getTimeAgo(notification.createdAt);
        const unreadClass = notification.isRead ? '' : 'unread';

        return `
            <div class="notification-item ${unreadClass} ${notification.type}"
                 data-notification-id="${notification.notificationId}"
                 onclick="handleNotificationClick(${notification.notificationId}, ${notification.relatedTaskId})">
                <div class="notification-icon ${notification.type}">
                    ${icon}
                </div>
                <div class="notification-content">
                    <div class="notification-title">${escapeHtml(notification.title)}</div>
                    <div class="notification-text">${escapeHtml(notification.content)}</div>
                    <div class="notification-meta">
                        <span>${timeAgo}</span>
                        ${notification.taskTitle ?
                            `<a href="task-detail.jsp?id=${notification.relatedTaskId}"
                                class="notification-task"
                                onclick="event.stopPropagation()">
                                ${escapeHtml(notification.taskTitle)}
                            </a>` : ''}
                    </div>
                </div>
                <div class="notification-actions">
                    ${!notification.isRead ? '<div class="notification-dot"></div>' : ''}
                    <span class="notification-delete"
                          onclick="event.stopPropagation(); deleteNotification(${notification.notificationId})">
                        删除
                    </span>
                </div>
            </div>
        `;
    }).join('');
}

/**
 * 处理通知点击
 */
async function handleNotificationClick(notificationId, relatedTaskId) {
    // 标记为已读
    await markAsRead(notificationId);

    // 如果有关联任务,跳转到任务详情
    if (relatedTaskId) {
        window.location.href = `task-detail.jsp?id=${relatedTaskId}`;
    }
}

/**
 * 标记通知为已读
 */
async function markAsRead(notificationId) {
    const urlParams = new URLSearchParams();
    urlParams.append('notificationId', notificationId);

    try {
        const response = await fetch('../notification/markRead', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            // 更新本地数据
            const notification = allNotifications.find(n => n.notificationId === notificationId);
            if (notification) {
                notification.isRead = true;
            }
            // 重新渲染
            filterNotifications(currentFilter);
            loadUnreadCount();
        }
    } catch (error) {
        console.error('标记已读失败:', error);
    }
}

/**
 * 全部标记为已读
 */
async function markAllAsRead() {
    if (!confirm('确定要标记所有通知为已读吗?')) {
        return;
    }

    try {
        const response = await fetch('../notification/markAllRead', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        });

        const result = await response.json();

        if (result.success) {
            // 重新加载通知
            loadNotifications();
            loadUnreadCount();
        } else {
            alert('操作失败: ' + result.message);
        }
    } catch (error) {
        console.error('标记失败:', error);
        alert('操作失败,请稍后再试');
    }
}

/**
 * 删除通知
 */
async function deleteNotification(notificationId) {
    if (!confirm('确定要删除这条通知吗?')) {
        return;
    }

    const urlParams = new URLSearchParams();
    urlParams.append('notificationId', notificationId);

    try {
        const response = await fetch('../notification/delete', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            // 重新加载通知
            loadNotifications();
            loadUnreadCount();
        } else {
            alert('删除失败: ' + result.message);
        }
    } catch (error) {
        console.error('删除失败:', error);
        alert('删除失败,请稍后再试');
    }
}

/**
 * 获取通知图标
 */
function getNotificationIcon(type) {
    const icons = {
        'mention': '@',
        'assignment': '📋',
        'deadline': '⏰',
        'status_change': '🔄'
    };
    return icons[type] || '📢';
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
