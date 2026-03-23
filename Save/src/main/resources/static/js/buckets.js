// 加载桶列表
function loadBuckets() {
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
                let html = '';
                
                if (buckets.length === 0) {
                    html = `
                        <tr>
                            <td colspan="3" class="text-center text-muted">
                                暂无桶，请先创建
                            </td>
                        </tr>
                    `;
                } else {
                    buckets.forEach(bucket => {
                        html += `
                            <tr>
                                <td>${bucket.name}</td>
                                <td>${bucket.createdAt}</td>
                                <td>
                                    <button class="btn btn-sm btn-outline-primary" onclick="loadFiles(${bucket.id})" data-target="files"><i class="fa fa-files-o"></i> 文件</button>
                                    <button class="btn btn-sm btn-outline-danger" onclick="deleteBucket(${bucket.id})"><i class="fa fa-trash"></i> 删除</button>
                                </td>
                            </tr>
                        `;
                    });
                }
                
                $('#bucket-list').html(html);
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            $('#bucket-info').text(error.msg || '加载失败').removeClass('d-none');
        }
    });
}

// 创建桶
function createBucket() {
    const name = $('#bucket-name').val();
    const policy = $('#bucket-policy').val();
    
    if (!name) {
        $('#create-bucket-error').text('请输入桶名称').removeClass('d-none');
        return;
    }
    
    $.ajax({
        url: API_BASE_URL + '/user/buckets/save',
        type: 'POST',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        },
        data: JSON.stringify({ name, policy }),
        success: function(response) {
            if (response.code === 0) {
                $('#createBucketModal').modal('hide');
                loadBuckets();
                loadBucketsForSelect('bucket-select');
                loadBucketsForSelect('multipart-bucket-select');
                loadBucketsForSelect('files-bucket-select');
                loadBucketsForSelect('cors-bucket-select');
                loadBucketsForSelect('cors-bucket-id');
            } else {
                $('#create-bucket-error').text(response.msg).removeClass('d-none');
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            $('#create-bucket-error').text(error.msg || '创建失败').removeClass('d-none');
        }
    });
}

// 删除桶
function deleteBucket(bucketId) {
    if (confirm('确定要删除这个桶吗？')) {
        // 首先获取桶名称
        $.ajax({
            url: API_BASE_URL + '/user/buckets/info',
            type: 'GET',
            headers: {
                'Authorization': 'Bearer ' + token
            },
            data: { bucketId: bucketId },
            success: function(infoResponse) {
                if (infoResponse.code === 0) {
                    const bucketName = infoResponse.data.name;
                    // 调用删除桶的API
                    $.ajax({
                        url: API_BASE_URL + '/user/buckets/delete',
                        type: 'POST',
                        headers: {
                            'Authorization': 'Bearer ' + token
                        },
                        data: { bucketName: bucketName },
                        success: function(response) {
                            if (response.code === 0) {
                                loadBuckets();
                            } else {
                                alert(response.msg || '删除失败');
                            }
                        },
                        error: function(xhr) {
                            const error = JSON.parse(xhr.responseText);
                            alert(error.msg || '删除失败');
                        }
                    });
                } else {
                    alert(infoResponse.msg || '获取桶信息失败');
                }
            },
            error: function(xhr) {
                const error = JSON.parse(xhr.responseText);
                alert(error.msg || '获取桶信息失败');
            }
        });
    }
}