// 加载文件列表
function loadFiles(bucketId) {
    if (!token || !bucketId) return;
    
    $('#file-list').html('<li class="file-item text-center"><i class="fa fa-spinner fa-spin"></i> 加载中...</li>');
    
    $.ajax({
        url: API_BASE_URL + `/objects?bucket_id=${bucketId}`,
        type: 'GET',
        headers: {
            'Authorization': 'Bearer ' + token
        },
        success: function(response) {
            if (response.code === 0) {
                const files = response.data || [];
                let html = '';
                
                if (files.length === 0) {
                    html = '<li class="file-item text-center text-muted">桶中暂无文件</li>';
                } else {
                    files.forEach(file => {
                        html += `
                            <li class="file-item">
                                <div>
                                    <i class="fa fa-file"></i> ${file.objectsKey}
                                    <span class="text-muted small">${formatFileSize(file.size)} • ${file.createdAt}</span>
                                </div>
                                <div class="file-actions">
                                    <a href="${API_BASE_URL}/download?filePath=${encodeURIComponent(file.objectsKey)}&bucketsId=${bucketId}" class="btn btn-sm btn-outline-primary" target="_blank"><i class="fa fa-download"></i></a>
                                    <button class="btn btn-sm btn-outline-danger" onclick="deleteFile(${file.id})"><i class="fa fa-trash"></i></button>
                                </div>
                            </li>
                        `;
                    });
                }
                
                $('#file-list').html(html);
            }
        },
        error: function(xhr) {
            const error = JSON.parse(xhr.responseText);
            $('#file-list').html(`<li class="file-item text-center text-danger">${error.msg || '加载失败'}</li>`);
        }
    });
}

// 删除文件
function deleteFile(fileId) {
    if (confirm('确定要删除这个文件吗？')) {
        $.ajax({
            url: API_BASE_URL + '/objects/delete',
            type: 'POST',
            headers: {
                'Authorization': 'Bearer ' + token,
                'Content-Type': 'application/json'
            },
            data: JSON.stringify([fileId]),
            success: function(response) {
                if (response.code === 0) {
                    loadFiles($('#files-bucket-select').val());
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