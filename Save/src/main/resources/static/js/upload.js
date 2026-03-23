// 简单上传
function simpleUpload() {
    const bucketId = $('#bucket-select').val();
    const file = $('#file-input')[0].files[0];
    
    if (!bucketId) {
        alert('请选择桶');
        return;
    }
    
    if (!file) {
        alert('请选择文件');
        return;
    }
    
    const formData = new FormData();
    formData.append('uploadFile', file);
    
    $('#simple-upload-progress').removeClass('d-none');
    $('#simple-upload-success').addClass('d-none');
    $('#simple-upload-error').addClass('d-none');
    
    $.ajax({
        url: API_BASE_URL + '/upload/' + bucketId,
        type: 'POST',
        headers: {
            'Authorization': 'Bearer ' + token
        },
        data: formData,
        processData: false,
        contentType: false,
        xhr: function() {
            const xhr = new XMLHttpRequest();
            xhr.upload.addEventListener('progress', function(e) {
                if (e.lengthComputable) {
                    const percent = Math.round((e.loaded / e.total) * 100);
                    $('#simple-upload-progress .progress-bar').width(percent + '%').attr('aria-valuenow', percent);
                }
            });
            return xhr;
        },
        success: function(response) {
            if (response.code === 0) {
                $('#simple-upload-progress').addClass('d-none');
                $('#simple-upload-success').text('上传成功').removeClass('d-none');
                $('#file-input').val('');
            } else {
                $('#simple-upload-progress').addClass('d-none');
                $('#simple-upload-error').text(response.msg).removeClass('d-none');
            }
        },
        error: function(xhr) {
            $('#simple-upload-progress').addClass('d-none');
            const error = JSON.parse(xhr.responseText);
            $('#simple-upload-error').text(error.msg || '上传失败').removeClass('d-none');
        }
    });
}

// 存储当前上传的XHR对象，用于终止上传
let currentXhr = null;
let currentUploadId = null;

// 分片上传
function multipartUpload() {
    const bucketSelect = $('#multipart-bucket-select');
    const bucketId = bucketSelect.val();
    const bucketName = bucketSelect.find('option:selected').text();
    const file = $('#multipart-file-input')[0].files[0];
    const partSize = parseInt($('#part-size').val()) * 1024 * 1024; // 转换为字节
    
    if (!bucketId) {
        alert('请选择桶');
        return;
    }
    
    if (!file) {
        alert('请选择文件');
        return;
    }
    
    const objectKey = file.name;
    const totalParts = Math.ceil(file.size / partSize);
    const contentType = file.type;
    
    $('#multipart-upload-progress').removeClass('d-none');
    $('#multipart-upload-status').removeClass('d-none').text('正在创建上传任务...');
    $('#multipart-upload-success').addClass('d-none');
    $('#multipart-upload-error').addClass('d-none');
    $('#multipart-upload-cancel').removeClass('d-none');
    
    // 创建上传任务
    currentXhr = $.ajax({
        url: API_BASE_URL + '/upload/',
        type: 'POST',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        },
        data: JSON.stringify({ 
            "bucket_name": bucketName,
            "object_key": objectKey,
            "total_parts": totalParts,
            "content_type": contentType
        }),
        success: function(response) {
            if (response.code === 0) {
                currentUploadId = response.uploadId;
                uploadParts(file, currentUploadId, partSize, totalParts, 1);
            } else {
                $('#multipart-upload-progress').addClass('d-none');
                $('#multipart-upload-status').addClass('d-none');
                $('#multipart-upload-error').text(response.msg).removeClass('d-none');
                $('#multipart-upload-cancel').addClass('d-none');
            }
        },
        error: function(xhr) {
            $('#multipart-upload-progress').addClass('d-none');
            $('#multipart-upload-status').addClass('d-none');
            const error = JSON.parse(xhr.responseText);
            $('#multipart-upload-error').text(error.msg || '创建上传任务失败').removeClass('d-none');
            $('#multipart-upload-cancel').addClass('d-none');
        }
    });
}

// 终止上传
function cancelUpload() {
    if (confirm('确定要终止上传吗？')) {
        // 取消当前的AJAX请求
        if (currentXhr) {
            currentXhr.abort();
        }
        
        // 如果已经获得了uploadId，调用后端的终止上传接口
        if (currentUploadId) {
            $.ajax({
                url: API_BASE_URL + `/upload/${currentUploadId}/cancel`,
                type: 'POST',
                headers: {
                    'Authorization': 'Bearer ' + token
                },
                success: function(response) {
                    console.log('上传终止成功');
                },
                error: function(xhr) {
                    console.error('上传终止失败:', xhr.responseText);
                }
            });
        }
        
        // 重置状态
        currentXhr = null;
        currentUploadId = null;
        
        // 隐藏进度条和状态信息
        $('#multipart-upload-progress').addClass('d-none');
        $('#multipart-upload-status').addClass('d-none');
        $('#multipart-upload-error').text('上传已终止').removeClass('d-none');
        $('#multipart-upload-cancel').addClass('d-none');
        $('#multipart-file-input').val('');
    }
}

// 上传分片
function uploadParts(file, uploadId, partSize, totalParts, partNumber) {
    if (partNumber > totalParts) {
        // 所有分片上传完成，完成上传
        completeUpload(uploadId);
        return;
    }
    
    $('#multipart-upload-status').text(`正在上传分片 ${partNumber}/${totalParts}...`);
    
    const start = (partNumber - 1) * partSize;
    const end = Math.min(start + partSize, file.size);
    const chunk = file.slice(start, end);
    
    const formData = new FormData();
    formData.append('uploadFile', chunk);
    
    currentXhr = $.ajax({
        url: API_BASE_URL + `/upload/${uploadId}/parts/${partNumber}`,
        type: 'POST',
        headers: {
            'Authorization': 'Bearer ' + token
        },
        data: formData,
        processData: false,
        contentType: false,
        success: function(response) {
            if (response.code === 0) {
                const progress = Math.round((partNumber / totalParts) * 100);
                $('#multipart-upload-progress .progress-bar').width(progress + '%').attr('aria-valuenow', progress);
                uploadParts(file, uploadId, partSize, totalParts, partNumber + 1);
            } else {
                $('#multipart-upload-progress').addClass('d-none');
                $('#multipart-upload-status').addClass('d-none');
                $('#multipart-upload-error').text(response.msg).removeClass('d-none');
                $('#multipart-upload-cancel').addClass('d-none');
                // 重置状态
                currentXhr = null;
                currentUploadId = null;
            }
        },
        error: function(xhr) {
            // 避免在终止上传时显示错误信息
            if (xhr.statusText !== 'abort') {
                $('#multipart-upload-progress').addClass('d-none');
                $('#multipart-upload-status').addClass('d-none');
                const error = JSON.parse(xhr.responseText);
                $('#multipart-upload-error').text(error.msg || '上传分片失败').removeClass('d-none');
            }
            $('#multipart-upload-cancel').addClass('d-none');
            // 重置状态
            currentXhr = null;
            currentUploadId = null;
        }
    });
}

// 完成上传
function completeUpload(uploadId) {
    $('#multipart-upload-status').text('正在合并分片...');
    
    currentXhr = $.ajax({
        url: API_BASE_URL + `/upload/${uploadId}/complete`,
        type: 'POST',
        headers: {
            'Authorization': 'Bearer ' + token
        },
        success: function(response) {
            if (response.code === 0) {
                $('#multipart-upload-progress').addClass('d-none');
                $('#multipart-upload-status').addClass('d-none');
                $('#multipart-upload-success').text('上传成功').removeClass('d-none');
                $('#multipart-upload-cancel').addClass('d-none');
                $('#multipart-file-input').val('');
            } else {
                $('#multipart-upload-progress').addClass('d-none');
                $('#multipart-upload-status').addClass('d-none');
                $('#multipart-upload-error').text(response.msg).removeClass('d-none');
                $('#multipart-upload-cancel').addClass('d-none');
            }
            // 重置状态
            currentXhr = null;
            currentUploadId = null;
        },
        error: function(xhr) {
            // 避免在终止上传时显示错误信息
            if (xhr.statusText !== 'abort') {
                $('#multipart-upload-progress').addClass('d-none');
                $('#multipart-upload-status').addClass('d-none');
                const error = JSON.parse(xhr.responseText);
                $('#multipart-upload-error').text(error.msg || '合并分片失败').removeClass('d-none');
            }
            $('#multipart-upload-cancel').addClass('d-none');
            // 重置状态
            currentXhr = null;
            currentUploadId = null;
        }
    });
}