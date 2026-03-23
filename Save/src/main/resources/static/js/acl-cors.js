// 创建ACL规则
function createAclRule() {
    const resourceType = $('#acl-resource-type').val();
    const resourceId = $('#acl-resource-id').val();
    const granteeType = $('#acl-grantee-type').val();
    const granteeId = $('#acl-grantee-id').val();
    const permission = $('#acl-permission').val();
    
    if (!resourceType || !resourceId || !granteeType || !permission) {
        alert('请填写必要字段');
        return;
    }
    
    $.ajax({
        url: API_BASE_URL + '/acl/rules/create',
        type: 'POST',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        },
        data: JSON.stringify({ resourceType, resourceId, granteeType, granteeId, permission }),
        success: function(response) {
            if (response.code === 0) {
                $('#createAclModal').modal('hide');
                loadAclRules();
                alert('ACL规则创建成功');
            } else {
                alert(response.msg || '创建失败');
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            alert(error.msg || '创建失败');
        }
    });
}

// 加载ACL规则
function loadAclRules() {
    if (!token) return;
    
    $.ajax({
        url: API_BASE_URL + '/acl/rules/list',
        type: 'GET',
        headers: {
            'Authorization': 'Bearer ' + token
        },
        success: function(response) {
            if (response.code === 0) {
                const rules = response.data || [];
                let html = '';
                
                if (rules.length === 0) {
                    html = '<tr><td colspan="6" class="text-center text-muted">暂无访问控制规则</td></tr>';
                } else {
                    rules.forEach(rule => {
                        html += `
                            <tr>
                                <td>${rule.resourceType === 'bucket' ? '桶' : '对象'}</td>
                                <td>${rule.resourceId}</td>
                                <td>${getGranteeTypeText(rule.granteeType)}</td>
                                <td>${rule.granteeId}</td>
                                <td>${getPermissionText(rule.permission)}</td>
                                <td>
                                    <button class="btn btn-sm btn-outline-danger" onclick="deleteAclRule(${rule.id})"><i class="fa fa-trash"></i> 删除</button>
                                </td>
                            </tr>
                        `;
                    });
                }
                
                $('#acl-list').html(html);
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            $('#acl-info').text(error.msg || '加载失败').removeClass('d-none');
        }
    });
}

// 删除ACL规则
function deleteAclRule(ruleId) {
    if (confirm('确定要删除这个访问控制规则吗？')) {
        $.ajax({
            url: API_BASE_URL + `/acl/rules/${ruleId}/delete`,
            type: 'POST',
            headers: {
                'Authorization': 'Bearer ' + token
            },
            success: function(response) {
                if (response.code === 0) {
                    loadAclRules();
                } else {
                    alert(response.msg || '删除失败');
                }
            },
            error: function(xhr) {
                const error = JSON.parse(xhr.responseText);
                alert(error.msg || '删除失败');
            }
        });
    }
}

// 加载CORS配置
function loadCorsConfigs(bucketId) {
    if (!token || !bucketId) {
        $('#cors-list').html('<tr><td colspan="5" class="text-center text-muted">请先选择桶</td></tr>');
        return;
    }
    
    // 获取桶名称
    const bucketName = $('#cors-bucket-select option:selected').text();
    
    $.ajax({
        url: API_BASE_URL + '/corsconfigs/list',
        type: 'POST',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        data: { bucketName: bucketName },
        success: function(response) {
            if (response.code === 0) {
                const configs = response.data || [];
                let html = '';
                
                if (configs.length === 0) {
                    html = '<tr><td colspan="5" class="text-center text-muted">暂无跨域配置</td></tr>';
                } else {
                    configs.forEach(config => {
                        html += `
                            <tr>
                                <td>${config.allowedOrigins}</td>
                                <td>${config.allowedMethods}</td>
                                <td>${config.allowedHeaders}</td>
                                <td>${config.maxAgeSeconds || 0}秒</td>
                                <td>
                                    <button class="btn btn-sm btn-outline-danger" onclick="deleteCorsConfig(${config.id})">删除</button>
                                </td>
                            </tr>
                        `;
                    });
                }
                
                $('#cors-list').html(html);
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            $('#cors-list').html(`<tr><td colspan="5" class="text-center text-danger">${error.msg || '加载失败'}</td></tr>`);
        }
    });
}

// 创建CORS配置
function createCorsConfig() {
    const bucketSelect = $('#cors-bucket-id');
    const bucketId = bucketSelect.val();
    const bucketName = bucketSelect.find('option:selected').text();
    const allowedOrigins = $('#cors-allowed-origins').val();
    const allowedMethods = $('#cors-allowed-methods').val();
    const allowedHeaders = $('#cors-allowed-headers').val();
    const maxAgeSeconds = $('#cors-max-age').val();
    
    if (!bucketId || !allowedOrigins || !allowedMethods) {
        alert('请填写必要字段');
        return;
    }
    
    $.ajax({
        url: API_BASE_URL + '/corsconfigs/add',
        type: 'POST',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        },
        data: JSON.stringify({ bucketName, allowedOrigins, allowedMethods, allowedHeaders, maxAgeSeconds }),
        success: function(response) {
            if (response.code === 0) {
                $('#createCorsModal').modal('hide');
                loadCorsConfigs($('#cors-bucket-select').val());
                alert('CORS配置创建成功');
            } else {
                alert(response.msg || '创建失败');
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            alert(error.msg || '创建失败');
        }
    });
}

// 删除CORS配置
function deleteCorsConfig(configId) {
    if (confirm('确定要删除这个跨域配置吗？')) {
        $.ajax({
            url: API_BASE_URL + `/corsconfigs/delete/${configId}`,
            type: 'POST',
            headers: {
                'Authorization': 'Bearer ' + token
            },
            success: function(response) {
                if (response.code === 0) {
                    loadCorsConfigs($('#cors-bucket-select').val());
                } else {
                    alert(response.msg || '删除失败');
                }
            },
            error: function(xhr) {
                const error = JSON.parse(xhr.responseText);
                alert(error.msg || '删除失败');
            }
        });
    }
}