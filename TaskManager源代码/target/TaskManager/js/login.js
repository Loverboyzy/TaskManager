// 登录表单处理
document.getElementById('loginForm').addEventListener('submit', async function(e) {
    e.preventDefault();

    const formData = new FormData(this);
    // 转换为URLSearchParams以确保正确的Content-Type
    const urlParams = new URLSearchParams(formData);

    try {
        const response = await fetch('user/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            alert('登录成功！');
            window.location.href = 'index.jsp';
        } else {
            alert('登录失败：' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('登录失败，请稍后再试');
    }
});
