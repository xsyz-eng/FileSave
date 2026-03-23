package com.xsyz.modules.generator.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.modules.generator.entity.MultipartUploadsEntity;
import com.xsyz.modules.generator.vo.UploadIdVo;

import java.util.Map;

/**
 * 
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
public interface MultipartUploadsService extends IService<MultipartUploadsEntity> {

    PageUtils queryPage(Map<String, Object> params);

    String uploadId(UploadIdVo uploadIdVo, Long id);

    void changeStatus(String uploadId, MultipartUploadsEntity.Status status);

    MultipartUploadsEntity getByUploadId(String uploadId);

    Boolean checkStatus(String uploadId, MultipartUploadsEntity.Status... status);
}

