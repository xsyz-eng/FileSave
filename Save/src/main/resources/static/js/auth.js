// 登录
function login() {
    const username = $('#login-username').val();
    const password = $('#login-password').val();
    
    if (!username || !password) {
        $('#login-error').text('请输入用户名和密码').removeClass('d-none');
        return;
    }
    
    $.ajax({
        url: API_BASE_URL + '/auth/login',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({ username, password }),
        success: function(response) {
            if (response.code === 0) {
                token = response.token;
                localStorage.setItem('token', token);
                
                // 模拟获取用户信息
                userInfo = { username };
                localStorage.setItem('userInfo', JSON.stringify(userInfo));
                
                $('#loginModal').modal('hide');
                checkLoginStatus();
                loadDashboardData();
            } else {
                $('#login-error').text(response.msg).removeClass('d-none');
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            $('#login-error').text(error.msg || '登录失败').removeClass('d-none');
        }
    });
}

// 注册
function register() {
    const username = $('#register-username').val();
    const password = $('#register-password').val();
    
    if (!username || !password) {
        $('#register-error').text('请输入用户名和密码').removeClass('d-none');
        return;
    }
    
    $.ajax({
        url: API_BASE_URL + '/auth/register',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify({ username, password }),
        success: function(response) {
            if (response.code === 0) {
                $('#register-success').text('注册成功，请登录').removeClass('d-none');
                $('#register-error').addClass('d-none');
                
                // 3秒后关闭模态框
                setTimeout(function() {
                    $('#registerModal').modal('hide');
                    $('#loginModal').modal('show');
                }, 3000);
            } else {
                $('#register-error').text(response.msg).removeClass('d-none');
                $('#register-success').addClass('d-none');
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            $('#register-error').text(error.msg || '注册失败').removeClass('d-none');
            $('#register-success').addClass('d-none');
        }
    });
}

// 退出登录
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('userInfo');
    token = null;
    userInfo = null;
    checkLoginStatus();
}