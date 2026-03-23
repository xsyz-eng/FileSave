
const API_BASE_URL = '/api';

// 存储 Token
let token = localStorage.getItem('token');
let userInfo = JSON.parse(localStorage.getItem('userInfo'));

// 页面加载完成后初始化
$(document).ready(function() {
    // 检查登录状态
    checkLoginStatus();
    
    // 导航切换
    $('.sidebar .nav-link').on('click', function(e) {
        e.preventDefault();
        const target = $(this).data('target');
        
        // 更新导航状态
        $('.sidebar .nav-link').removeClass('active');
        $(this).addClass('active');
        
        // 显示对应内容
        $('.content-section').addClass('d-none');
        $('#' + target).removeClass('d-none');
        
        // 加载对应内容
        if (target === 'buckets') {
            loadBuckets();
        } else if (target === 'files') {
            loadBucketsForSelect('files-bucket-select');
        } else if (target === 'upload') {
            loadBucketsForSelect('bucket-select');
            loadBucketsForSelect('multipart-bucket-select');
        } else if (target === 'cors') {
            loadBucketsForSelect('cors-bucket-select');
            loadBucketsForSelect('cors-bucket-id');
        } else if (target === 'acl') {
            loadAclRules();
        }
    });
    
    // 登录按钮点击事件
    $('#login-btn').on('click', function() {
        login();
    });
    
    // 注册按钮点击事件
    $('#register-btn').on('click', function() {
        register();
    });
    
    // 退出登录按钮点击事件
    $('#logout-btn').on('click', function() {
        logout();
    });
    
    // 创建桶按钮点击事件
    $('#create-bucket-btn').on('click', function() {
        createBucket();
    });
    
    // 简单上传按钮点击事件
    $('#simple-upload-btn').on('click', function() {
        simpleUpload();
    });
    
    // 分片上传按钮点击事件
    $('#multipart-upload-btn').on('click', function() {
        multipartUpload();
    });
    
    // 刷新文件列表按钮点击事件
    $('#refresh-files-btn').on('click', function() {
        loadFiles($('#files-bucket-select').val());
    });
    
    // 文件桶选择变化事件
    $('#files-bucket-select').on('change', function() {
        loadFiles($(this).val());
    });
    
    // 跨域配置桶选择变化事件
    $('#cors-bucket-select').on('change', function() {
        loadCorsConfigs($(this).val());
    });
    
    // 创建ACL规则按钮点击事件
    $('#create-acl-btn').on('click', function() {
        createAclRule();
    });
    
    // 创建CORS配置按钮点击事件
    $('#create-cors-btn').on('click', function() {
        createCorsConfig();
    });
});

// 检查登录状态
function checkLoginStatus() {
    if (token) {
        // 已登录
        $('#login-nav').addClass('d-none');
        $('#register-nav').addClass('d-none');
        $('#user-nav').removeClass('d-none');
        $('#username').text(userInfo ? userInfo.username : '用户');
        
        // 加载控制台数据
        loadDashboardData();
    } else {
        // 未登录
        $('#login-nav').removeClass('d-none');
        $('#register-nav').removeClass('d-none');
        $('#user-nav').addClass('d-none');
    }
}

// 加载控制台数据
function loadDashboardData() {
    if (!token) return;
    
    // 模拟数据
    $('#bucket-count').text('5');
    $('#file-count').text('128');
    $('#storage-usage').text('2.5 GB');
    
    // 模拟最近文件
    const recentFiles = [
        { name: 'document.pdf', size: '1.2 MB', date: '2026-03-20' },
        { name: 'image.jpg', size: '500 KB', date: '2026-03-19' },
        { name: 'video.mp4', size: '10 MB', date: '2026-03-18' }
    ];
    
    let html = '';
    recentFiles.forEach(file => {
        html += `
            <li class="file-item">
                <div>
                    <i class="fa fa-file"></i> ${file.name}
                    <span class="text-muted small">${file.size} • ${file.date}</span>
                </div>
                <div class="file-actions">
                    <a href="#" class="btn btn-sm btn-outline-primary"><i class="fa fa-download"></i></a>
                    <a href="#" class="btn btn-sm btn-outline-danger"><i class="fa fa-trash"></i></a>
                </div>
            </li>
        `;
    });
    
    $('#recent-files').html(html);
}

// 加载桶选择列表
function loadBucketsForSelect(selectId) {
    if (!token) return;
    
    $.ajax({
        url: API_BASE_URL + '/user/buckets/list',
        type: 'GET',
        headers: {
            'Authorization': 'Bearer ' + token
        },
        success: function(response) {
            if (response.code === 0) {
                const buckets = response.list || [];
                let html = '<option value="">选择桶</option>';
                
                buckets.forEach(bucket => {
                    html += `<option value="${bucket.id}">${bucket.name}</option>`;
                });
                
                $('#' + selectId).html(html);
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            console.error('加载桶列表失败:', error.msg || '未知错误');
        }
    });
}

// 格式化文件大小
function formatFileSize(bytes) {
    if (bytes === 0) return '0 B';
    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

// 获取授权类型文本
function getGranteeTypeText(type) {
    const types = {
        'user': '用户',
        'group': '组',
        '*': '所有人'
    };
    return types[type] || type;
}

// 获取权限文本
function getPermissionText(permission) {
    const permissions = {
        'READ': '读取',
        'WRITE': '写入',
        'FULL_CONTROL': '完全控制'
    };
    return permissions[permission] || permission;
}