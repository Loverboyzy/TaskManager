// 注册表单处理
document.getElementById('registerForm').addEventListener('submit', async function(e) {
    e.preventDefault();

    const password = document.getElementById('password').value;
    const confirmPassword = document.getElementById('confirmPassword').value;

    // 验证密码
    if (password.length < 6) {
        alert('密码长度至少6位');
        return;
    }

    if (password !== confirmPassword) {
        alert('两次输入的密码不一致');
        return;
    }

    const formData = new FormData(this);
    formData.delete('confirmPassword'); // 移除确认密码字段

    // 转换为URLSearchParams以确保正确的Content-Type
    const urlParams = new URLSearchParams(formData);

    try {
        const response = await fetch('user/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: urlParams
        });

        const result = await response.json();

        if (result.success) {
            alert('注册成功！请登录');
            window.location.href = 'login.jsp';
        } else {
            alert('注册失败：' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('注册失败，请稍后再试');
    }
});
