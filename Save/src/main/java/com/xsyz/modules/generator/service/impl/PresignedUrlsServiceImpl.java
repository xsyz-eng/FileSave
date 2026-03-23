package com.xsyz.modules.generator.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.Query;

import com.xsyz.modules.generator.dao.PresignedUrlsDao;
import com.xsyz.modules.generator.entity.PresignedUrlsEntity;
import com.xsyz.modules.generator.service.PresignedUrlsService;


@Service("presignedUrlsService")
public class PresignedUrlsServiceImpl extends ServiceImpl<PresignedUrlsDao, PresignedUrlsEntity> implements PresignedUrlsService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<PresignedUrlsEntity> page = this.page(
                new Query<PresignedUrlsEntity>().getPage(params),
                new QueryWrapper<PresignedUrlsEntity>()
        );

        return new PageUtils(page);
    }

}