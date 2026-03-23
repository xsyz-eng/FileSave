package com.xsyz.modules.generator.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.modules.generator.entity.ObjectsEntity;

import java.util.List;
import java.util.Map;

/**
 * 
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
public interface ObjectsService extends IService<ObjectsEntity> {

    PageUtils queryPage(Map<String, Object> params);

    ObjectsEntity saveObjectByUploadId(String uploadId);

    List<ObjectsEntity> getByBucketId(Long bucketId);
}

