package com.xsyz.modules.generator.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.modules.generator.entity.CorsConfigsEntity;

import java.util.List;
import java.util.Map;

/**
 * 
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
public interface CorsConfigsService extends IService<CorsConfigsEntity> {

    PageUtils queryPage(Map<String, Object> params);

    List<CorsConfigsEntity> getByBucketId(Long bucketId);

    void deleteByBucketId(Long bucketId);

    List<CorsConfigsEntity> getbyBucketName(String bucketName);
}

