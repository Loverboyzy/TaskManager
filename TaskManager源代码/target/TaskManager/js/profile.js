// profile.js - 个人信息页面逻辑

// 页面加载时初始化
document.addEventListener('DOMContentLoaded', function() {
    loadUserStats();
    loadUrgentTasks();
    loadRecentTasks();
    loadNotificationCount();
});

// 加载未读通知数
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

// 加载即将逾期任务
function loadUrgentTasks() {
    fetch('../task/urgent')
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                renderTasksList('urgentTasksList', data.data || []);
            }
        })
        .catch(error => {
            console.error('加载即将逾期任务失败:', error);
            document.getElementById('urgentTasksList').innerHTML = '<p style="text-align:center;color:#999;">加载失败</p>';
        });
}

// 加载最近参与的任务
function loadRecentTasks() {
    fetch('../task/recent')
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                renderTasksList('recentTasksList', data.data || []);
            }
        })
        .catch(error => {
            console.error('加载最近参与的任务失败:', error);
            document.getElementById('recentTasksList').innerHTML = '<p style="text-align:center;color:#999;">加载失败</p>';
        });
}

// 渲染任务列表
function renderTasksList(containerId, tasks) {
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
                <span>📅 ${task.deadline ? formatDate(task.deadline) : '无截止日期'}</span>
                <span>👤 ${task.creatorName || '未知'}</span>
            </div>
        </div>
    `).join('');
}

// 查看任务详情
function viewTask(taskId) {
    window.location.href = `task-detail.jsp?id=${taskId}`;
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

// 加载用户统计数据
function loadUserStats() {
    fetch('../profile/stats')
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                document.getElementById('totalTasks').textContent = data.data.totalTasks || 0;
                document.getElementById('completedTasks').textContent = data.data.completedTasks || 0;
                const rate = data.data.totalTasks > 0
                    ? Math.round((data.data.completedTasks / data.data.totalTasks) * 100)
                    : 0;
                document.getElementById('completionRate').textContent = rate + '%';
            }
        })
        .catch(error => {
            console.error('加载统计数据失败:', error);
        });
}

// 切换编辑模式
function toggleEditMode() {
    const viewMode = document.getElementById('viewMode');
    const editMode = document.getElementById('editMode');

    if (viewMode.classList.contains('hidden')) {
        viewMode.classList.remove('hidden');
        editMode.classList.remove('active');
    } else {
        viewMode.classList.add('hidden');
        editMode.classList.add('active');
    }
}

// 预览头像
function previewAvatar(event) {
    const file = event.target.files[0];
    if (file) {
        // 验证文件大小
        if (file.size > 2 * 1024 * 1024) {
            alert('图片大小不能超过2MB');
            event.target.value = '';
            return;
        }

        // 验证文件类型
        if (!file.type.match('image.*')) {
            alert('请选择图片文件');
            event.target.value = '';
            return;
        }

        const reader = new FileReader();
        reader.onload = function(e) {
            document.getElementById('avatarPreview').src = e.target.result;
        };
        reader.readAsDataURL(file);
    }
}

// 更新个人资料表单提交
document.getElementById('updateProfileForm').addEventListener('submit', function(e) {
    e.preventDefault();

    const formData = new FormData();
    formData.append('nickname', document.getElementById('nickname').value);
    formData.append('email', document.getElementById('email').value);

    const avatarFile = document.getElementById('avatarFile').files[0];
    if (avatarFile) {
        formData.append('avatar', avatarFile);
    }

    fetch('../profile/updateWithAvatar', {
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            alert('资料更新成功！');
            location.reload();
        } else {
            alert(data.message || '更新失败，请重试');
        }
    })
    .catch(error => {
        console.error('更新失败:', error);
        alert('更新失败，请检查网络连接');
    });
});

// 显示修改密码模态框
function showChangePasswordModal() {
    document.getElementById('changePasswordModal').style.display = 'block';
}

// 关闭修改密码模态框
function closeChangePasswordModal() {
    document.getElementById('changePasswordModal').style.display = 'none';
    document.getElementById('changePasswordForm').reset();
}

// 修改密码表单提交
document.getElementById('changePasswordForm').addEventListener('submit', function(e) {
    e.preventDefault();

    const newPassword = document.getElementById('newPassword').value;
    const confirmPassword = document.getElementById('confirmPassword').value;

    if (newPassword !== confirmPassword) {
        alert('两次输入的新密码不一致！');
        return;
    }

    const formData = new FormData(this);

    fetch('../user/changePassword', {
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            alert('密码修改成功，请重新登录');
            window.location.href = '../login.jsp';
        } else {
            alert(data.message || '密码修改失败');
        }
    })
    .catch(error => {
        console.error('修改密码失败:', error);
        alert('修改密码失败，请检查网络连接');
    });
});

// 点击模态框外部关闭
window.addEventListener('click', function(event) {
    const modal = document.getElementById('changePasswordModal');
    if (event.target === modal) {
        closeChangePasswordModal();
    }
});
