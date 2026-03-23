package com.xsyz.modules.generator.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.modules.generator.entity.BucketsEntity;

import java.util.Map;

/**
 * 
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2026-03-11 08:25:44
 */
public interface BucketsService extends IService<BucketsEntity> {

    PageUtils queryPage(Map<String, Object> params);

    BucketsEntity getByName(String serverName);

    Boolean removeByName(String serverName);
}

