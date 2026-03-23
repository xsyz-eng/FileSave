package com.xsyz.modules.generator.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.Query;

import com.xsyz.modules.generator.dao.BucketsDao;
import com.xsyz.modules.generator.entity.BucketsEntity;
import com.xsyz.modules.generator.service.BucketsService;


@Service("bucketsService")
public class BucketsServiceImpl extends ServiceImpl<BucketsDao, BucketsEntity> implements BucketsService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<BucketsEntity> page = this.page(
                new Query<BucketsEntity>().getPage(params),
                new QueryWrapper<BucketsEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public BucketsEntity getByName(String serverName) {

        QueryWrapper<BucketsEntity> name = new QueryWrapper<BucketsEntity>().eq("name", serverName);

        return this.getOne(name);
    }

    @Override
    public Boolean removeByName(String serverName) {
        return this.remove(new QueryWrapper<BucketsEntity>().eq("name", serverName));
    }

}