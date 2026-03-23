package com.xsyz.modules.generator.service.impl;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xsyz.common.utils.PageUtils;
import com.xsyz.common.utils.Query;

import com.xsyz.modules.generator.dao.CorsConfigsDao;
import com.xsyz.modules.generator.entity.CorsConfigsEntity;
import com.xsyz.modules.generator.service.CorsConfigsService;


@Service("corsConfigsService")
public class CorsConfigsServiceImpl extends ServiceImpl<CorsConfigsDao, CorsConfigsEntity> implements CorsConfigsService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<CorsConfigsEntity> page = this.page(
                new Query<CorsConfigsEntity>().getPage(params),
                new QueryWrapper<CorsConfigsEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public List<CorsConfigsEntity> getByBucketId(Long bucketId) {
        QueryWrapper<CorsConfigsEntity> wrapper = new QueryWrapper<CorsConfigsEntity>().eq("bucket_id", bucketId);
        return this.list(wrapper);
    }

    @Override
    public void deleteByBucketId(Long bucketId) {
        QueryWrapper<CorsConfigsEntity> wrapper = new QueryWrapper<CorsConfigsEntity>().eq("bucket_id", bucketId);
        this.remove(wrapper);
    }

    @Override
    public List<CorsConfigsEntity> getbyBucketName(String bucketName) {

        QueryWrapper<CorsConfigsEntity> wrapper = new QueryWrapper<CorsConfigsEntity>().eq("bucket_name", bucketName);
        List<CorsConfigsEntity> list = this.list(wrapper);

        return list;
    }

}