/**
 * 深色/浅色模式切换功能
 * 支持本地存储，自动记住用户偏好
 */

// 主题切换功能
function toggleTheme() {
    const html = document.documentElement;
    const currentTheme = html.getAttribute('data-theme');
    const newTheme = currentTheme === 'dark' ? 'light' : 'dark';

    // 设置新主题
    html.setAttribute('data-theme', newTheme);
    localStorage.setItem('theme', newTheme);

    // 更新主题图标
    updateThemeIcon(newTheme);

    // 显示提示
    if (typeof Toast !== 'undefined') {
        Toast.show({
            type: 'success',
            message: newTheme === 'dark' ? '已切换到深色模式' : '已切换到浅色模式',
            duration: 2000
        });
    }
}

// 更新主题图标
function updateThemeIcon(theme) {
    const themeIcon = document.querySelector('.theme-icon');
    if (themeIcon) {
        if (theme === 'dark') {
            themeIcon.textContent = '☀️'; // 深色模式显示太阳图标
            themeIcon.setAttribute('title', '切换到浅色模式');
        } else {
            themeIcon.textContent = '🌙'; // 浅色模式显示月亮图标
            themeIcon.setAttribute('title', '切换到深色模式');
        }
    }
}

// 初始化主题
function initTheme() {
    // 从本地存储读取主题设置
    const savedTheme = localStorage.getItem('theme');

    // 如果没有保存的主题，尝试使用系统偏好
    let theme = savedTheme;

    if (!theme) {
        // 检测系统是否使用深色模式
        if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
            theme = 'dark';
        } else {
            theme = 'light';
        }
    }

    // 应用主题
    document.documentElement.setAttribute('data-theme', theme);

    // 更新图标
    updateThemeIcon(theme);
}

// 监听系统主题变化
if (window.matchMedia) {
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', e => {
        // 如果用户没有手动设置主题，跟随系统变化
        if (!localStorage.getItem('theme')) {
            const newTheme = e.matches ? 'dark' : 'light';
            document.documentElement.setAttribute('data-theme', newTheme);
            updateThemeIcon(newTheme);
        }
    });
}

// 页面加载时初始化主题
document.addEventListener('DOMContentLoaded', initTheme);

// 如果页面已经加载完成，立即初始化
if (document.readyState === 'complete' || document.readyState === 'interactive') {
    initTheme();
}
